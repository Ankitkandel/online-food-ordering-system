# TasteWise – Intelligent Food Recommendation System

An ML-powered food recommendation application that analyses customer purchase history to identify food items they may be interested in purchasing. Built with Python, Streamlit, Pandas and Scikit-learn.

## 1. Project Overview

TasteWise is a personalised food recommendation system developed to improve the food discovery and ordering experience through machine learning.

The application analyses historical customer transactions and identifies relationships between food items purchased by different customers. Using these purchasing patterns, it recommends menu items that customers have not previously purchased.

The system uses **Item-Based Collaborative Filtering with Cosine Similarity** to calculate similarities between menu items and generate personalised recommendations.

## 2. Key Features

- **Personalised Recommendations:** Suggests food items based on customers' previous purchasing behaviour.
- **Purchase History:** Displays recorded food purchases for individual customer profiles.
- **Machine Learning:** Uses item-to-item similarity to rank potential recommendations.
- **Menu Exploration:** Allows users to browse available menu items and filter by category.
- **Recommendation Scores:** Displays relative recommendation scores to help interpret the ranking.
- **Popular Item Fallback:** Displays popular menu items when personalised recommendations are unavailable.
- **Responsive Interface:** Streamlit interface with styling designed for desktop, tablet and mobile screens.

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Python | Application development and ML implementation |
| Streamlit | Interactive web application |
| Pandas | Data manipulation and preprocessing |
| NumPy | Numerical operations |
| Scikit-learn | Cosine similarity calculations |
| Pickle | Saving and loading the trained similarity model |
| Git and GitHub | Version control and source code management |
| Streamlit Community Cloud | Application hosting |

## 4. Machine Learning Approach

### Item-Based Collaborative Filtering

The recommendation engine uses Item-Based Collaborative Filtering to identify relationships between food items using historical customer purchases.

The model follows these steps:

1. Load customer transaction records.
2. Construct a customer-item interaction matrix.
3. Aggregate the quantities of food items purchased by each customer.
4. Apply logarithmic transformation to reduce the influence of very frequent purchases.
5. Calculate cosine similarity between food items.
6. Store the resulting item similarity matrix.
7. Generate recommendation scores based on each customer's purchase history.
8. Exclude previously purchased items and rank the remaining recommendations.

### Cosine Similarity

Cosine similarity measures the similarity between two item interaction vectors.

The calculation is:

\[
\operatorname{Similarity}(A,B)=
\frac{A\cdot B}{\|A\|\|B\|}
\]

A higher similarity indicates that the items have more similar purchasing patterns across customers.

### Model Training

The training script is `train_model.py`.

Run the following command to generate the trained model:

```bash
python train_model.py
```

The generated model is saved as:

```text
models/item_similarity.pkl
```

The Streamlit application loads this model to generate recommendations.

## 5. Project Structure

```text
Food_Recommendation_System/
│
├── app.py
├── train_model.py
├── requirements.txt
├── README.md
│
├── data/
│   ├── transactions.csv
│   └── menu.csv
│
└── models/
    └── item_similarity.pkl
```

### File Descriptions

| File | Description |
|---|---|
| `app.py` | Main Streamlit application and recommendation interface |
| `train_model.py` | Builds the customer-item matrix and trains the item similarity model |
| `requirements.txt` | Contains Python dependencies |
| `transactions.csv` | Contains historical customer purchase records |
| `menu.csv` | Contains food item details and prices |
| `item_similarity.pkl` | Saved item-to-item similarity model |

## 6. Dataset Description

The system uses two datasets.

### A. Transactions Dataset

File: `data/transactions.csv`

The dataset contains historical customer purchasing information.

| Column | Description |
|---|---|
| `transaction_id` | Unique transaction identifier |
| `customer_id` | Customer identifier |
| `item_id` | Food item identifier |
| `quantity` | Number of units purchased |
| `purchase_date` | Date of purchase |

### B. Menu Dataset

File: `data/menu.csv`

Contains information about available food items.

| Column | Description |
|---|---|
| `item_id` | Unique food item identifier |
| `item_name` | Name of the food item |
| `category` | Food category |
| `price` | Menu price |
| `dietary_type` | Dietary classification |
| `portion_size` | Portion description |
| `currency` | Price currency |

**Dataset note:** The initial demonstration datasets are synthetically generated. They provide sample purchase patterns for developing and demonstrating the recommendation engine. They should not be interpreted as genuine customer purchasing records.

## 7. Installation and Setup

### Prerequisites

- Python 3.10 or later
- pip
- Git
- Visual Studio Code or another Python development environment

### Step 1: Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

Navigate to the project directory:

```bash
cd Food_Recommendation_System
```

### Step 2: Create a Virtual Environment

```bash
python -m venv venv
```

Activate it on Windows PowerShell:

```powershell
.\venv\Scripts\Activate.ps1
```

### Step 3: Install Dependencies

```bash
python -m pip install -r requirements.txt
```

### Step 4: Generate the Trained Model

```bash
python train_model.py
```

Confirm that the following file has been generated:

```text
models/item_similarity.pkl
```

### Step 5: Run the Application

```bash
streamlit run app.py
```

The application will be accessible through the local Streamlit address displayed in the terminal, normally:

```text
http://localhost:8501
```

## 8. Requirements

The `requirements.txt` file contains:

```text
streamlit
pandas
numpy
scikit-learn
```

Install the dependencies using:

```bash
pip install -r requirements.txt
```

## 9. Application Workflow

The application operates through the following workflow:

```text
Historical Customer Transactions
             |
             v
      Data Preprocessing
             |
             v
   Customer-Item Interaction Matrix
             |
             v
     Item Similarity Calculation
             |
             v
      Trained Similarity Model
             |
             v
       Customer Selection
             |
             v
      Purchase History Analysis
             |
             v
   Personalised Food Recommendations
             |
             v
       Streamlit Dashboard
```

## 10. Deployment on Streamlit Community Cloud

The application can be deployed using Streamlit Community Cloud.

Deployment steps:

1. Upload the project files to a GitHub repository.
2. Ensure that `app.py`, `requirements.txt`, the datasets and trained model are included.
3. Visit [Streamlit Community Cloud](https://share.streamlit.io/).
4. Sign in using your GitHub account.
5. Select **Create app**.
6. Select the GitHub repository and branch.
7. Set the main application file to `app.py`.
8. Deploy the application.

Once deployment is complete, Streamlit will provide a public application URL.

**Deployment consideration:** The demonstration application loads its datasets and model from files included in the repository. For a production system with real customer transactions, use persistent database storage and a secure mechanism for updating the recommendation model.

## 11. Limitations

The current implementation has several limitations:

- Recommendations depend on the availability and quality of historical purchase records.
- New customers have limited or no personalised purchase history.
- Synthetic demonstration data cannot establish real-world customer preferences.
- The system currently focuses on item-based collaborative filtering.
- The application does not yet implement customer authentication, live order processing or payment integration.
- Recommendation quality needs to be evaluated using genuine purchase data.

## 12. Future Improvements

Potential improvements include:

- Integrating a persistent database such as PostgreSQL or Supabase.
- Introducing customer registration and authentication.
- Implementing real-time ordering and order tracking.
- Adding secure payment integration.
- Incorporating content-based recommendation techniques.
- Introducing hybrid recommendation models.
- Evaluating the model using Precision@K, Recall@K and NDCG@K.
- Adding recommendation personalisation based on purchase recency.
- Developing an administrator dashboard for menu and order management.

## 13. Evaluation

The recommendation engine can be evaluated using historical customer transactions and held-out purchases.

Suggested evaluation metrics include:

| Metric | Purpose |
|---|---|
| Precision@K | Measures how many recommended items are relevant |
| Recall@K | Measures how many relevant items are successfully recommended |
| NDCG@K | Evaluates the quality of recommendation ranking |
| Catalog Coverage | Measures the proportion of menu items recommended |

These metrics should be calculated using a suitable training and testing split before making claims about recommendation performance.

## 14. Author and Project Information

**Project:** TasteWise – Intelligent Food Recommendation System

**Category:** Machine Learning / Recommender Systems

**Framework:** Python and Streamlit

**Algorithm:** Item-Based Collaborative Filtering

**Similarity Measure:** Cosine Similarity

**Deployment Platform:** Streamlit Community Cloud

---

*Developed as a machine learning application demonstrating personalised food recommendations using customer purchase history.*
