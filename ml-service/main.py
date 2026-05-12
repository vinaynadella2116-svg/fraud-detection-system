from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from contextlib import asynccontextmanager
from typing import Optional
import joblib
import numpy as np
import logging
from pathlib import Path

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

MODEL_PATH = Path("models/fraud_model.pkl")
FEATURES_PATH = Path("models/features.pkl")

model = None
feature_names = None

@asynccontextmanager
async def lifespan(app: FastAPI):
    global model, feature_names
    if not MODEL_PATH.exists():
        raise RuntimeError("Model not found. Run: python3 train.py")
    model = joblib.load(MODEL_PATH)
    feature_names = joblib.load(FEATURES_PATH)
    logger.info("Fraud detection model loaded successfully")
    yield

app = FastAPI(
    title="Fraud Detection ML Service",
    version="1.0.0",
    lifespan=lifespan
)

class PredictionRequest(BaseModel):
    amount: float = Field(..., gt=0)
    hour_of_day: int = Field(..., ge=0, le=23)
    day_of_week: int = Field(..., ge=0, le=6)
    txn_count_1h: int = Field(default=1, ge=0)
    txn_count_24h: int = Field(default=1, ge=0)
    is_international: int = Field(default=0, ge=0, le=1)
    is_new_device: int = Field(default=0, ge=0, le=1)
    distance_from_home_km: float = Field(default=10.0, ge=0)
    merchant_risk_score: float = Field(default=0.3, ge=0.0, le=1.0)
    card_age_days: int = Field(default=365, ge=0)

class PredictionResponse(BaseModel):
    fraud_probability: float
    is_fraud_predicted: bool
    confidence: str
    model_version: str = "1.0.0"

@app.post("/predict", response_model=PredictionResponse)
async def predict(request: PredictionRequest):
    if model is None:
        raise HTTPException(status_code=503, detail="Model not loaded")

    features = np.array([[getattr(request, f) for f in feature_names]])
    prob = float(model.predict_proba(features)[0, 1])
    is_fraud = prob >= 0.5
    confidence = (
        "HIGH" if abs(prob - 0.5) > 0.3 else
        "MEDIUM" if abs(prob - 0.5) > 0.15 else "LOW"
    )

    logger.info(f"Prediction: prob={prob:.4f} fraud={is_fraud}")
    return PredictionResponse(
        fraud_probability=round(prob, 6),
        is_fraud_predicted=is_fraud,
        confidence=confidence
    )

@app.get("/health")
async def health():
    return {"status": "UP", "model_loaded": model is not None}

@app.get("/model/metrics")
async def metrics():
    metrics_path = Path("models/metrics.json")
    if not metrics_path.exists():
        raise HTTPException(status_code=404, detail="Metrics not found")
    import json
    return json.loads(metrics_path.read_text())
