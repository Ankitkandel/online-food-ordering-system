
import streamlit as st
import pandas as pd
import numpy as np

from sklearn.metrics.pairwise import cosine_similarity

# =====================================
# APPLICATION CONFIGURATION
# =====================================

st.set_page_config(
    page_title="Food Recommendation System",
    page_icon="🍽️",
    layout="wide"
)

st.title("🍽️ Intelligent Food Ordering System")
st.write(
    "Personalized food recommendations powered "
    "by Machine Learning."
)

# =====================================
# LOAD DATA
# =====================================

@st.cache_data
def load_data():

    transactions = pd.read_csv(
        "data/transactions.csv"
    )

    menu = pd.read_csv(
        "data/menu.csv"
    )

    transactions.columns = (
        transactions.columns.str.strip()
    )

    menu.columns = menu.columns.str.strip()

    return transactions, menu


transactions, menu = load_data()

# =====================================
# MACHINE LEARNING MODEL
# =====================================

@st.cache_resource
def train_recommendation_model(data):

    # Customer-item interaction matrix
    user_item_matrix = data.pivot_table(
        index="customer_id",
        columns="item_id",
        values="quantity",
        aggfunc="sum",
        fill_value=0
    )

    # Calculate item-item cosine similarity
    item_similarity = cosine_similarity(
        user_item_matrix.T
    )

    similarity_df = pd.DataFrame(
        item_similarity,
        index=user_item_matrix.columns,
        columns=user_item_matrix.columns
    )

    return user_item_matrix, similarity_df


user_item_matrix, similarity_df = (
    train_recommendation_model(transactions)
)

# =====================================
# RECOMMENDATION FUNCTION
# =====================================

def recommend_food(customer_id, top_n=5):

    if customer_id not in user_item_matrix.index:
        return pd.DataFrame()

    # Customer's previous purchase history
    purchase_history = user_item_matrix.loc[
        customer_id
    ]

    # Calculate recommendation scores
    scores = similarity_df.dot(purchase_history)

    # Exclude already purchased menu items
    purchased_items = purchase_history[
        purchase_history > 0
    ].index

    scores = scores.drop(
        purchased_items,
        errors="ignore"
    )

    # Rank recommendations
    recommendations = scores.sort_values(
        ascending=False
    ).head(top_n)

    results = pd.DataFrame({
        "item_id": recommendations.index,
        "recommendation_score": recommendations.values
    })

    results = results.merge(
        menu,
        on="item_id",
        how="inner"
    )

    return results


# =====================================
# CUSTOMER SELECTION
# =====================================

st.sidebar.header("Customer Account")

customers = sorted(
    user_item_matrix.index.astype(str).tolist()
)

customer_id = st.sidebar.selectbox(
    "Select customer",
    customers
)

number_of_recommendations = st.sidebar.slider(
    "Number of recommendations",
    min_value=1,
    max_value=10,
    value=5
)

# =====================================
# CUSTOMER PURCHASE HISTORY
# =====================================

st.subheader("Your Previous Purchases")

history = user_item_matrix.loc[customer_id]

history = history[history > 0]

history_df = history.rename(
    "Quantity Purchased"
).reset_index()

history_df = history_df.merge(
    menu,
    on="item_id",
    how="left"
)

st.dataframe(
    history_df[
        ["item_name", "category", "Quantity Purchased"]
    ],
    use_container_width=True
)

# =====================================
# PERSONALIZED RECOMMENDATIONS
# =====================================

st.divider()

st.subheader("⭐ Recommended For You")

recommendations = recommend_food(
    customer_id,
    number_of_recommendations
)

if recommendations.empty:

    st.info(
        "No personalized recommendations available."
    )

else:

    columns = st.columns(3)

    for index, (_, item) in enumerate(
        recommendations.iterrows()
    ):

        with columns[index % 3]:

            st.markdown(
                f"### {item['item_name']}"
            )

            st.write(
                f"Category: {item['category']}"
            )

            st.write(
                f"Price: KSh {item['price']}"
            )

            st.caption(
                "Recommended using your purchase history"
            )

            st.progress(
                float(
                    item["recommendation_score"]
                    / max(
                        recommendations[
                            "recommendation_score"
                        ].max(),
                        1
                    )
                )
            )

st.divider()

st.caption(
    "Recommendation engine: Item-Based Collaborative "
    "Filtering using Cosine Similarity."
)
