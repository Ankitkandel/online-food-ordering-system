
import streamlit as st
import pandas as pd
import numpy as np
import pickle

from pathlib import Path

# ==========================================================
# 1. PAGE CONFIGURATION
# ==========================================================

st.set_page_config(
    page_title="TasteWise | Premium Food Experience",
    page_icon="🍽️",
    layout="wide",
    initial_sidebar_state="expanded"
)

BASE_DIR = Path(__file__).resolve().parent

TRANSACTIONS_PATH = BASE_DIR / "data" / "transactions.csv"
MENU_PATH = BASE_DIR / "data" / "menu.csv"
MODEL_PATH = BASE_DIR / "models" / "item_similarity.pkl"


# ==========================================================
# 2. PROFESSIONAL VISUAL THEME
# ==========================================================

st.markdown("""
<style>

/* Main background */
.stApp {
    background: #F5F7F5;
    color: #202B25;
    font-family: Arial, sans-serif;
}

.block-container {
    max-width: 1320px;
    padding-top: 2rem;
    padding-bottom: 3rem;
}

/* Sidebar */
section[data-testid="stSidebar"] {
    background: #FFFFFF;
    border-right: 1px solid #E7ECE8;
}

section[data-testid="stSidebar"] .block-container {
    padding-top: 2rem;
}

/* Typography */
h1, h2, h3 {
    color: #193B2B !important;
    letter-spacing: -0.5px;
}

p, label {
    color: #59665E;
}

/* Main headings */
.main-heading {
    font-size: 29px;
    font-weight: 750;
    color: #193B2B;
    margin-bottom: 4px;
}

.sub-heading {
    color: #78847B;
    font-size: 14px;
    margin-bottom: 22px;
}

/* Hero section */
.hero-panel {
    background: linear-gradient(115deg, #153C2B, #276B48);
    border-radius: 18px;
    padding: 34px;
    color: white;
    margin-bottom: 28px;
}

.hero-panel h1 {
    color: white !important;
    font-size: 36px;
    margin: 0;
}

.hero-panel p {
    color: #E3EFE7;
    font-size: 15px;
    margin-top: 10px;
}

/* Metric cards */
div[data-testid="stMetric"] {
    background: #FFFFFF;
    border: 1px solid #E8EEE9;
    border-radius: 14px;
    padding: 18px;
    box-shadow: 0 3px 12px rgba(20, 50, 30, 0.03);
}

div[data-testid="stMetricLabel"] {
    color: #758078;
}

div[data-testid="stMetricValue"] {
    color: #193B2B;
    font-weight: 750;
}

/* Content cards */
div[data-testid="stVerticalBlockBorderWrapper"] {
    background: #FFFFFF;
    border-radius: 15px;
    border-color: #E6ECE7;
}

/* Buttons */
.stButton button {
    background: #246B47;
    color: white;
    border: none;
    border-radius: 9px;
    font-weight: 600;
    min-height: 42px;
}

.stButton button:hover {
    background: #174B31;
    color: white;
    border: none;
}

/* Select boxes */
div[data-baseweb="select"] > div {
    border-radius: 9px;
    border-color: #DDE5DF;
}

/* Data tables */
div[data-testid="stDataFrame"] {
    border: 1px solid #E5EBE6;
    border-radius: 12px;
    overflow: hidden;
}

/* Dividers */
hr {
    border-color: #E5EBE6;
}

/* Mobile layout */
@media (max-width: 768px) {

    .block-container {
        padding-left: 1rem;
        padding-right: 1rem;
        padding-top: 1rem;
    }

    .hero-panel {
        padding: 23px 18px;
        border-radius: 13px;
    }

    .hero-panel h1 {
        font-size: 27px;
    }

    .main-heading {
        font-size: 23px;
    }

    div[data-testid="stHorizontalBlock"] {
        flex-wrap: wrap;
        gap: 12px;
    }

    div[data-testid="stHorizontalBlock"] > div {
        flex: 1 1 100% !important;
        min-width: 100% !important;
    }

    div[data-testid="stMetric"] {
        padding: 13px;
    }
}

</style>
""", unsafe_allow_html=True)


# ==========================================================
# 3. LOAD DATA
# ==========================================================

@st.cache_data
def load_data():

    transactions = pd.read_csv(TRANSACTIONS_PATH)
    menu = pd.read_csv(MENU_PATH)

    transactions.columns = transactions.columns.str.strip()
    menu.columns = menu.columns.str.strip()

    required_transactions = {
        "customer_id", "item_id", "quantity"
    }

    required_menu = {
        "item_id", "item_name", "category", "price"
    }

    if not required_transactions.issubset(transactions.columns):
        raise ValueError("Missing columns in transactions.csv")

    if not required_menu.issubset(menu.columns):
        raise ValueError("Missing columns in menu.csv")

    transactions["customer_id"] = (
        transactions["customer_id"].astype(str)
    )

    transactions["item_id"] = (
        transactions["item_id"].astype(str)
    )

    menu["item_id"] = menu["item_id"].astype(str)

    transactions["quantity"] = pd.to_numeric(
        transactions["quantity"], errors="coerce"
    ).fillna(0)

    menu["price"] = pd.to_numeric(
        menu["price"], errors="coerce"
    ).fillna(0)

    return transactions, menu


@st.cache_resource
def load_model():

    if not MODEL_PATH.exists():
        raise FileNotFoundError(
            "Trained model not found. Run train_model.py first."
        )

    with open(MODEL_PATH, "rb") as file:
        return pickle.load(file)


try:
    transactions, menu = load_data()
    similarity_df = load_model()

except Exception as error:
    st.error(f"Unable to load application data: {error}")
    st.stop()


# ==========================================================
# 4. CUSTOMER-ITEM MATRIX
# ==========================================================

@st.cache_data
def build_user_item_matrix(data):

    matrix = data.pivot_table(
        index="customer_id",
        columns="item_id",
        values="quantity",
        aggfunc="sum",
        fill_value=0
    )

    return np.log1p(matrix)


user_item_matrix = build_user_item_matrix(transactions)

common_items = user_item_matrix.columns.intersection(
    similarity_df.index
)

if len(common_items) == 0:
    st.error(
        "The trained model and transaction data do not match. "
        "Please retrain the model."
    )
    st.stop()


# ==========================================================
# 5. RECOMMENDATION ENGINE
# ==========================================================

def recommend_food(customer_id, top_n=5):

    if customer_id not in user_item_matrix.index:
        return pd.DataFrame()

    history = user_item_matrix.loc[customer_id]

    history = history[history > 0]

    history = history[
        history.index.isin(common_items)
    ]

    if history.empty:
        return pd.DataFrame()

    scores = similarity_df.loc[
        common_items, common_items
    ].dot(
        history.reindex(common_items, fill_value=0)
    )

    scores = scores.drop(
        history.index,
        errors="ignore"
    )

    scores = scores.sort_values(ascending=False)

    results = scores.head(top_n).rename(
        "recommendation_score"
    ).reset_index()

    results.columns = [
        "item_id",
        "recommendation_score"
    ]

    return results.merge(
        menu,
        on="item_id",
        how="inner"
    )


# ==========================================================
# 6. POPULAR FOOD FALLBACK
# ==========================================================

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
        ].index

        popular = popular[
            ~popular["item_id"].isin(purchased)
        ]

    return popular.head(top_n)


# ==========================================================
# 7. FOOD CATEGORY ICONS
# ==========================================================

def category_icon(category):

    icons = {
        "Pizza": "🍕",
        "Burgers": "🍔",
        "Drinks": "🥤",
        "Sides": "🥗",
        "Rice Meals": "🍛",
        "Chicken": "🍗",
        "Desserts": "🍰",
        "Vegetarian": "🥦",
        "Pasta": "🍝"
    }

    return icons.get(category, "🍽️")


# ==========================================================
# 8. SIDEBAR NAVIGATION
# ==========================================================

with st.sidebar:

    st.markdown("## 🍽️ TasteWise")

    st.caption("Your personalised food experience")

    st.divider()

    page = st.radio(
        "NAVIGATION",
        [
            "Overview",
            "Recommendations",
            "Food Menu",
            "Purchase History"
        ],
        label_visibility="visible"
    )

    st.divider()

    st.markdown("### Customer Profile")

    customers = sorted(
        user_item_matrix.index.astype(str).tolist()
    )

    customer_id = st.selectbox(
        "Customer account",
        customers
    )

    st.caption("Select a customer profile to personalise the dashboard.")

    st.divider()

    st.caption("TasteWise | Machine Learning Food Discovery")


# ==========================================================
# 9. CUSTOMER DATA
# ==========================================================

history = user_item_matrix.loc[customer_id]

history = history[history > 0]

customer_transactions = transactions[
    transactions["customer_id"] == customer_id
]

total_items = len(history)

total_quantity = int(
    customer_transactions["quantity"].sum()
)

customer_spending = customer_transactions.merge(
    menu[["item_id", "price"]],
    on="item_id",
    how="left"
)

total_spending = (
    customer_spending["quantity"] *
    customer_spending["price"]
).sum()


# ==========================================================
# 10. HERO SECTION
# ==========================================================

st.markdown("""
<div class="hero-panel">

    <h1>Discover Your Next Favourite Meal.</h1>

    <p>
        A smarter way to explore food.
        TasteWise uses your purchase history to discover
        menu items that match your interests.
    </p>

</div>
""", unsafe_allow_html=True)


# ==========================================================
# 11. OVERVIEW PAGE
# ==========================================================

if page == "Overview":

    st.markdown(
        '<div class="main-heading">Your Dashboard</div>',
        unsafe_allow_html=True
    )

    st.markdown(
        '<div class="sub-heading">'
        'An overview of your food discovery and purchase activity.'
        '</div>',
        unsafe_allow_html=True
    )

    m1, m2, m3 = st.columns(3)

    m1.metric(
        "Food Items Purchased",
        f"{total_items}"
    )

    m2.metric(
        "Total Units Ordered",
        f"{total_quantity}"
    )

    m3.metric(
        "Total Purchase Value",
        f"KSh {total_spending:,.0f}"
    )

    st.divider()

    st.subheader("⭐ Picked For You")

    st.caption(
        "Discover other menu items based on your purchase patterns."
    )

    recommendations = recommend_food(customer_id, 3)

    if recommendations.empty:

        recommendations = popular_food(3, customer_id)

        st.info(
            "Showing popular menu selections while personalised "
            "recommendations are unavailable."
        )

    if recommendations.empty:

        st.warning("No recommendations are currently available.")

    else:

        cols = st.columns(3)

        for index, (_, item) in enumerate(
            recommendations.iterrows()
        ):

            with cols[index]:

                with st.container(border=True):

                    st.markdown(
                        f"### {category_icon(item['category'])} "
                        f"{item['item_name']}"
                    )

                    st.caption(item["category"])

                    st.markdown(
                        f"**KSh {item['price']:,.0f}**"
                    )

                    st.caption(
                        "Personalised suggestion"
                        if "recommendation_score" in item.index
                        else "Popular menu selection"
                    )

    st.divider()

    st.subheader("Your Recent Food Purchases")

    if customer_transactions.empty:

        st.info("No purchase history is available.")

    else:

        recent = customer_transactions.merge(
            menu[["item_id", "item_name", "category"]],
            on="item_id",
            how="left"
        )

        st.dataframe(
            recent[
                ["item_name", "category", "quantity"]
            ].rename(
                columns={
                    "item_name": "Food Item",
                    "category": "Category",
                    "quantity": "Quantity"
                }
            ).head(5),
            use_container_width=True,
            hide_index=True
        )


# ==========================================================
# 12. RECOMMENDATIONS PAGE
# ==========================================================

elif page == "Recommendations":

    st.markdown(
        '<div class="main-heading">Recommended For You</div>',
        unsafe_allow_html=True
    )

    st.markdown(
        '<div class="sub-heading">'
        'Food discoveries generated from your previous purchases.'
        '</div>',
        unsafe_allow_html=True
    )

    number = st.slider(
        "Number of recommendations",
        min_value=1,
        max_value=10,
        value=6
    )

    recommendations = recommend_food(
        customer_id,
        number
    )

    if recommendations.empty:

        recommendations = popular_food(
            number,
            customer_id
        )

        st.info(
            "Personalised recommendations are unavailable. "
            "These popular items are shown instead."
        )

    if recommendations.empty:

        st.warning("No food items are available.")

    else:

        cols = st.columns(3)

        for index, (_, item) in enumerate(
            recommendations.iterrows()
        ):

            with cols[index % 3]:

                with st.container(border=True):

                    st.markdown(
                        f"### {category_icon(item['category'])}"
                    )

                    st.markdown(
                        f"#### {item['item_name']}"
                    )

                    st.caption(item["category"])

                    st.markdown(
                        f"## KSh {item['price']:,.0f}"
                    )

                    st.divider()

                    if "recommendation_score" in item.index:

                        max_score = max(
                            recommendations[
                                "recommendation_score"
                            ].max(),
                            0.000001
                        )

                        relative_score = np.clip(
                            item["recommendation_score"] /
                            max_score,
                            0,
                            1
                        )

                        st.caption("Relative recommendation score")

                        st.progress(float(relative_score))

                    else:

                        st.caption("Popular menu selection")


# ==========================================================
# 13. FOOD MENU PAGE
# ==========================================================

elif page == "Food Menu":

    st.markdown(
        '<div class="main-heading">Explore Our Menu</div>',
        unsafe_allow_html=True
    )

    st.markdown(
        '<div class="sub-heading">'
        'Explore the available food and discover something delicious.'
        '</div>',
        unsafe_allow_html=True
    )

    categories = ["All Categories"] + sorted(
        menu["category"].dropna().unique().tolist()
    )

    selected_category = st.selectbox(
        "Choose a category",
        categories
    )

    filtered_menu = menu.copy()

    if selected_category != "All Categories":

        filtered_menu = filtered_menu[
            filtered_menu["category"] == selected_category
        ]

    cols = st.columns(3)

    for index, (_, item) in enumerate(
        filtered_menu.iterrows()
    ):

        with cols[index % 3]:

            with st.container(border=True):

                st.markdown(
                    f"### {category_icon(item['category'])}"
                )

                st.markdown(
                    f"#### {item['item_name']}"
                )

                st.caption(item["category"])

                st.markdown(
                    f"## KSh {item['price']:,.0f}"
                )


# ==========================================================
# 14. PURCHASE HISTORY PAGE
# ==========================================================

elif page == "Purchase History":

    st.markdown(
        '<div class="main-heading">Your Purchase History</div>',
        unsafe_allow_html=True
    )

    st.markdown(
        '<div class="sub-heading">'
        'Review your previous food purchases.'
        '</div>',
        unsafe_allow_html=True
    )

    if customer_transactions.empty:

        st.info("No purchases have been recorded.")

    else:

        history_display = customer_transactions.merge(
            menu,
            on="item_id",
            how="left"
        )

        history_display["Total Price"] = (
            history_display["quantity"] *
            history_display["price"]
        )

        columns_to_show = [
            "item_name",
            "category",
            "quantity",
            "price",
            "Total Price"
        ]

        if "purchase_date" in history_display.columns:
            columns_to_show.insert(0, "purchase_date")

        st.dataframe(
            history_display[columns_to_show].rename(
                columns={
                    "purchase_date": "Purchase Date",
                    "item_name": "Food Item",
                    "category": "Category",
                    "quantity": "Quantity",
                    "price": "Unit Price (KSh)",
                    "Total Price": "Total (KSh)"
                }
            ),
            use_container_width=True,
            hide_index=True
        )

        st.metric(
            "Total Purchase Value",
            f"KSh {total_spending:,.0f}"
        )


# ==========================================================
# 15. FOOTER
# ==========================================================

st.divider()

st.caption(
    "TasteWise | Personalised Food Discovery | "
    "Item-Based Collaborative Filtering"
)
