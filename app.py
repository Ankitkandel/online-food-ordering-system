
import streamlit as st
import pandas as pd
import numpy as np
import pickle

from pathlib import Path

# =========================================================
# 1. APPLICATION CONFIGURATION
# =========================================================

st.set_page_config(
    page_title="TasteWise | Food Recommendations",
    page_icon="🍽️",
    layout="wide",
    initial_sidebar_state="expanded"
)

# =========================================================
# 2. CUSTOM DESIGN AND RESPONSIVE CSS
# =========================================================

st.markdown("""
<style>

/* Main application */
.stApp {
    background-color: #F7F8FA;
    color: #202938;
}

.block-container {
    max-width: 1250px;
    padding-top: 2rem;
    padding-bottom: 3rem;
}

/* Typography */
h1, h2, h3 {
    color: #172033;
    font-weight: 700;
}

/* Hero section */
.hero {
    background: linear-gradient(120deg, #152C25, #246B4B);
    padding: 35px 32px;
    border-radius: 18px;
    color: white;
    margin-bottom: 25px;
}

.hero h1 {
    color: white;
    font-size: 35px;
    margin-bottom: 8px;
}

.hero p {
    color: #E0EEE5;
    font-size: 16px;
    margin-bottom: 0;
}

/* Section headings */
.section-heading {
    font-size: 23px;
    font-weight: 700;
    color: #172033;
    margin-top: 25px;
    margin-bottom: 15px;
}

/* Recommendation cards */
.food-card {
    background: white;
    border: 1px solid #E7EAEF;
    border-radius: 15px;
    padding: 20px;
    min-height: 190px;
    margin-bottom: 15px;
    box-shadow: 0 3px 12px rgba(0,0,0,0.035);
}

.food-card h3 {
    font-size: 19px;
    margin-top: 5px;
    margin-bottom: 10px;
}

.food-category {
    display: inline-block;
    background: #E9F5EE;
    color: #246B4B;
    padding: 5px 11px;
    border-radius: 20px;
    font-size: 12px;
    font-weight: 600;
}

.food-price {
    font-size: 20px;
    font-weight: 700;
    color: #246B4B;
    margin-top: 12px;
}

.food-description {
    color: #6B7280;
    font-size: 13px;
}

/* Metrics */
div[data-testid="stMetric"] {
    background: white;
    padding: 15px;
    border-radius: 12px;
    border: 1px solid #E7EAEF;
}

/* Sidebar */
section[data-testid="stSidebar"] {
    background-color: #FFFFFF;
    border-right: 1px solid #E7EAEF;
}

/* Buttons */
.stButton > button {
    border-radius: 9px;
    font-weight: 600;
}

/* Dataframes */
div[data-testid="stDataFrame"] {
    border-radius: 12px;
    overflow: hidden;
}

/* Mobile responsiveness */
@media only screen and (max-width: 768px) {

    .block-container {
        padding-left: 1rem;
        padding-right: 1rem;
        padding-top: 1rem;
    }

    .hero {
        padding: 24px 18px;
        border-radius: 13px;
    }

    .hero h1 {
        font-size: 26px;
    }

    .hero p {
        font-size: 14px;
    }

    .section-heading {
        font-size: 20px;
    }

    .food-card {
        padding: 16px;
        min-height: auto;
    }

    div[data-testid="stMetric"] {
        padding: 10px;
    }
}

</style>
""", unsafe_allow_html=True)


# =========================================================
# 3. PROJECT FILE LOCATIONS
# =========================================================

BASE_DIR = Path(__file__).resolve().parent

TRANSACTIONS_PATH = BASE_DIR / "data" / "transactions.csv"
MENU_PATH = BASE_DIR / "data" / "menu.csv"
MODEL_PATH = BASE_DIR / "models" / "item_similarity.pkl"


# =========================================================
# 4. LOAD DATA
# =========================================================

@st.cache_data
def load_data():

    transactions = pd.read_csv(TRANSACTIONS_PATH)
    menu = pd.read_csv(MENU_PATH)

    transactions.columns = transactions.columns.str.strip()
    menu.columns = menu.columns.str.strip()

    required_transaction_columns = {
        "customer_id", "item_id", "quantity"
    }

    required_menu_columns = {
        "item_id", "item_name", "category", "price"
    }

    if not required_transaction_columns.issubset(
        transactions.columns
    ):
        raise ValueError(
            "The transactions.csv file is missing required columns."
        )

    if not required_menu_columns.issubset(menu.columns):
        raise ValueError(
            "The menu.csv file is missing required columns."
        )

    # Standardise IDs to avoid matching problems
    transactions["customer_id"] = (
        transactions["customer_id"].astype(str)
    )

    transactions["item_id"] = (
        transactions["item_id"].astype(str)
    )

    menu["item_id"] = menu["item_id"].astype(str)

    transactions["quantity"] = pd.to_numeric(
        transactions["quantity"],
        errors="coerce"
    ).fillna(0)

    menu["price"] = pd.to_numeric(
        menu["price"],
        errors="coerce"
    ).fillna(0)

    return transactions, menu


# =========================================================
# 5. LOAD TRAINED MACHINE LEARNING MODEL
# =========================================================

@st.cache_resource
def load_recommendation_model():

    if not MODEL_PATH.exists():
        raise FileNotFoundError(
            "The trained model was not found. "
            "Please run train_model.py first."
        )

    with open(MODEL_PATH, "rb") as file:
        similarity_df = pickle.load(file)

    return similarity_df


try:

    transactions, menu = load_data()

    similarity_df = load_recommendation_model()

except Exception as error:

    st.error(f"Application loading error: {error}")
    st.stop()


# =========================================================
# 6. BUILD CUSTOMER-ITEM MATRIX
# =========================================================

@st.cache_data
def build_user_item_matrix(data):

    matrix = data.pivot_table(
        index="customer_id",
        columns="item_id",
        values="quantity",
        aggfunc="sum",
        fill_value=0
    )

    # Must match the preprocessing used in train_model.py
    matrix = np.log1p(matrix)

    return matrix


user_item_matrix = build_user_item_matrix(transactions)


# =========================================================
# 7. CHECK MODEL COMPATIBILITY
# =========================================================

common_items = (
    user_item_matrix.columns
    .intersection(similarity_df.index)
)

if len(common_items) == 0:

    st.error(
        "The trained model does not match the transaction dataset. "
        "Please retrain the model using train_model.py."
    )

    st.stop()


# =========================================================
# 8. RECOMMENDATION ENGINE
# =========================================================

def recommend_food(customer_id, top_n=5):

    if customer_id not in user_item_matrix.index:
        return pd.DataFrame()

    purchase_history = user_item_matrix.loc[customer_id]

    purchase_history = purchase_history[
        purchase_history > 0
    ]

    if purchase_history.empty:
        return pd.DataFrame()

    # Use items shared by the trained model and interaction matrix
    purchase_history = purchase_history[
        purchase_history.index.isin(common_items)
    ]

    if purchase_history.empty:
        return pd.DataFrame()

    # Calculate recommendation scores
    scores = similarity_df.loc[
        common_items, common_items
    ].dot(
        purchase_history.reindex(
            common_items,
            fill_value=0
        )
    )

    # Exclude previously purchased items
    purchased_items = purchase_history.index

    scores = scores.drop(
        purchased_items,
        errors="ignore"
    )

    # Sort by recommendation score
    scores = scores.sort_values(
        ascending=False
    )

    results = scores.head(top_n).rename(
        "recommendation_score"
    ).reset_index()

    results.columns = [
        "item_id",
        "recommendation_score"
    ]

    results = results.merge(
        menu,
        on="item_id",
        how="inner"
    )

    return results


# =========================================================
# 9. POPULAR FOOD FALLBACK
# =========================================================

def popular_food(top_n=5, customer_id=None):

    popular = (
        transactions.groupby("item_id")["quantity"]
        .sum()
        .sort_values(ascending=False)
        .reset_index()
    )

    popular = popular.merge(
        menu,
        on="item_id",
        how="inner"
    )

    if customer_id in user_item_matrix.index:

        purchased = user_item_matrix.loc[customer_id]

        purchased = purchased[
            purchased > 0
        ].index.tolist()

        popular = popular[
            ~popular["item_id"].isin(purchased)
        ]

    return popular.head(top_n)


# =========================================================
# 10. APPLICATION HEADER
# =========================================================

st.markdown("""
<div class="hero">

    <h1>🍽️ TasteWise</h1>

    <p>
        Discover food you'll love.
        Personalised recommendations powered by machine learning.
    </p>

</div>
""", unsafe_allow_html=True)


# =========================================================
# 11. CUSTOMER ACCOUNT SIDEBAR
# =========================================================

st.sidebar.markdown(
    "## 👤 Customer Account"
)

st.sidebar.caption(
    "Choose your customer profile to explore personalised food."
)

customers = sorted(
    user_item_matrix.index.astype(str).tolist()
)

customer_id = st.sidebar.selectbox(
    "Customer ID",
    customers
)

st.sidebar.divider()

st.sidebar.markdown(
    "### ⚙️ Recommendation Settings"
)

number_of_recommendations = st.sidebar.slider(
    "Number of food suggestions",
    min_value=1,
    max_value=10,
    value=5
)

st.sidebar.divider()

st.sidebar.markdown(
    """
    **About TasteWise**

    TasteWise analyses previous purchases
    to discover food items that may interest you.
    """
)


# =========================================================
# 12. CUSTOMER STATISTICS
# =========================================================

history = user_item_matrix.loc[customer_id]

history = history[history > 0]

total_items = len(history)

total_quantity = int(
    transactions[
        transactions["customer_id"] == customer_id
    ]["quantity"].sum()
)

total_customers = user_item_matrix.shape[0]

total_menu_items = menu["item_id"].nunique()


st.markdown(
    '<div class="section-heading">Your Food Dashboard</div>',
    unsafe_allow_html=True
)

col1, col2, col3 = st.columns(3)

with col1:
    st.metric(
        "Food items purchased",
        total_items
    )

with col2:
    st.metric(
        "Total units purchased",
        total_quantity
    )

with col3:
    st.metric(
        "Available menu items",
        total_menu_items
    )


# =========================================================
# 13. PURCHASE HISTORY
# =========================================================

st.markdown(
    '<div class="section-heading">🛍️ Your Purchase History</div>',
    unsafe_allow_html=True
)

if history.empty:

    st.info(
        "You do not have any recorded purchases yet."
    )

else:

    history_df = history.rename(
        "Quantity Purchased"
    ).reset_index()

    history_df = history_df.merge(
        menu,
        on="item_id",
        how="left"
    )

    history_df = history_df.sort_values(
        "Quantity Purchased",
        ascending=False
    )

    st.dataframe(
        history_df[
            [
                "item_name",
                "category",
                "Quantity Purchased",
                "price"
            ]
        ].rename(
            columns={
                "item_name": "Food Item",
                "category": "Category",
                "price": "Price (KSh)"
            }
        ),
        use_container_width=True,
        hide_index=True
    )


# =========================================================
# 14. PERSONAL FOOD RECOMMENDATIONS
# =========================================================

st.divider()

st.markdown(
    '<div class="section-heading">⭐ Recommended For You</div>',
    unsafe_allow_html=True
)

st.write(
    "Food suggestions based on patterns in your previous purchases."
)

recommendations = recommend_food(
    customer_id,
    number_of_recommendations
)

personalised = not recommendations.empty

if not personalised:

    recommendations = popular_food(
        number_of_recommendations,
        customer_id
    )

    st.info(
        "Personalised suggestions are not available for this "
        "selection. Here are some popular menu items instead."
    )

if recommendations.empty:

    st.warning(
        "There are currently no food recommendations available."
    )

else:

    # Display food recommendation cards
    columns = st.columns(3)

    for index, (_, item) in enumerate(
        recommendations.iterrows()
    ):

        with columns[index % 3]:

            with st.container(border=True):

                st.markdown(
                    f"""
                    <div class="food-card">

                        <span class="food-category">
                            {item['category']}
                        </span>

                        <h3>{item['item_name']}</h3>

                        <div class="food-price">
                            KSh {item['price']:,.0f}
                        </div>

                        <div class="food-description">
                            {"Recommended from your purchase history"
                            if personalised
                            else "Popular menu selection"}
                        </div>

                    </div>
                    """,
                    unsafe_allow_html=True
                )

                if personalised:

                    max_score = max(
                        recommendations[
                            "recommendation_score"
                        ].max(),
                        0.000001
                    )

                    score_percentage = float(
                        item["recommendation_score"]
                        / max_score
                    )

                    score_percentage = np.clip(
                        score_percentage,
                        0,
                        1
                    )

                    st.caption("Relative recommendation score")

                    st.progress(score_percentage)


# =========================================================
# 15. COMPLETE MENU
# =========================================================

st.divider()

st.markdown(
    '<div class="section-heading">🍴 Explore Our Menu</div>',
    unsafe_allow_html=True
)

st.write(
    "Browse the food items currently available in our menu."
)

categories = ["All Categories"] + sorted(
    menu["category"].dropna().unique().tolist()
)

selected_category = st.selectbox(
    "Filter by food category",
    categories
)

filtered_menu = menu.copy()

if selected_category != "All Categories":

    filtered_menu = filtered_menu[
        filtered_menu["category"] == selected_category
    ]

display_menu = filtered_menu[
    ["item_name", "category", "price"]
].rename(
    columns={
        "item_name": "Food Item",
        "category": "Category",
        "price": "Price (KSh)"
    }
)

st.dataframe(
    display_menu,
    use_container_width=True,
    hide_index=True
)


# =========================================================
# 16. FOOTER
# =========================================================

st.divider()

st.markdown(
    """
    <div style="text-align:center; padding:15px;">

        <strong style="color:#246B4B;">
            TasteWise Food Machine Leraning Recommendation System
        </strong>

        <p style="color:#7B8492; font-size:13px;">
            Powered by Item-Based Collaborative Filtering
            and Cosine Similarity.
        </p>

        <p style="color:#7B8492; font-size:12px;">
            Personalised food discovery through machine learning.
        </p>

    </div>
    """,
    unsafe_allow_html=True
)
