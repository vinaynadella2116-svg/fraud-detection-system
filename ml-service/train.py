import numpy as np
import pandas as pd
from sklearn.ensemble import RandomForestClassifier
from sklearn.model_selection import train_test_split
from sklearn.preprocessing import StandardScaler
from sklearn.pipeline import Pipeline
from sklearn.metrics import roc_auc_score, classification_report
import joblib
import json
from pathlib import Path

RANDOM_STATE = 42
MODEL_DIR = Path("models")
MODEL_DIR.mkdir(exist_ok=True)

FEATURES = [
    "amount", "hour_of_day", "day_of_week",
    "txn_count_1h", "txn_count_24h",
    "is_international", "is_new_device",
    "distance_from_home_km", "merchant_risk_score", "card_age_days"
]

def generate_dataset(n=50000):
    rng = np.random.default_rng(RANDOM_STATE)
    fraud = rng.random(n) < 0.03

    df = pd.DataFrame({
        "amount": np.where(fraud,
            rng.lognormal(7, 1.5, n),
            rng.lognormal(4, 1.2, n)),
        "hour_of_day": np.where(fraud,
            rng.integers(0, 6, n),
            rng.integers(8, 22, n)),
        "day_of_week": rng.integers(0, 7, n),
        "txn_count_1h": np.where(fraud,
            rng.poisson(8, n),
            rng.poisson(2, n)),
        "txn_count_24h": np.where(fraud,
            rng.poisson(20, n),
            rng.poisson(5, n)),
        "is_international": np.where(fraud,
            rng.random(n) < 0.75,
            rng.random(n) < 0.1).astype(int),
        "is_new_device": np.where(fraud,
            rng.random(n) < 0.8,
            rng.random(n) < 0.05).astype(int),
        "distance_from_home_km": np.where(fraud,
            rng.exponential(500, n),
            rng.exponential(20, n)),
        "merchant_risk_score": np.where(fraud,
            rng.beta(5, 2, n),
            rng.beta(2, 8, n)),
        "card_age_days": np.where(fraud,
            rng.integers(1, 30, n),
            rng.integers(30, 3650, n)),
        "is_fraud": fraud.astype(int)
    })
    return df

def train():
    print("Generating dataset...")
    df = generate_dataset()
    X, y = df[FEATURES], df["is_fraud"]

    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.2, stratify=y, random_state=RANDOM_STATE)

    pipeline = Pipeline([
        ("scaler", StandardScaler()),
        ("clf", RandomForestClassifier(
            n_estimators=100,
            max_depth=10,
            class_weight="balanced",
            n_jobs=-1,
            random_state=RANDOM_STATE
        ))
    ])

    print("Training model...")
    pipeline.fit(X_train, y_train)

    y_prob = pipeline.predict_proba(X_test)[:, 1]
    y_pred = pipeline.predict(X_test)
    auc = roc_auc_score(y_test, y_prob)
    print(f"ROC-AUC: {auc:.4f}")
    print(classification_report(y_test, y_pred))

    joblib.dump(pipeline, MODEL_DIR / "fraud_model.pkl")
    joblib.dump(FEATURES, MODEL_DIR / "features.pkl")

    metrics = {
        "roc_auc": round(auc, 4),
        "n_samples": len(df),
        "fraud_rate": round(df["is_fraud"].mean(), 4)
    }
    (MODEL_DIR / "metrics.json").write_text(json.dumps(metrics, indent=2))
    print("Model saved to models/fraud_model.pkl")

if __name__ == "__main__":
    train()
