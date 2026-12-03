from fastapi import FastAPI
from pydantic import BaseModel, ConfigDict

from pipelines.mock_analysis import analyze


class StrictModel(BaseModel):
    model_config = ConfigDict(extra="forbid")


class Scope(StrictModel):
    wasteRecognition: bool
    hazardAndMedicalLabels: bool


class Thresholds(StrictModel):
    invalidImage: float
    duplicateImage: float
    wasteType: float
    hazard: float
    priority: float


class ImageInput(StrictModel):
    imageId: str
    signedUrl: str
    fingerprint: str
    fingerprintVersion: str


class Fingerprint(StrictModel):
    imageId: str
    fingerprint: str
    fingerprintVersion: str


class ComparisonGroup(StrictModel):
    groupId: str
    categoryId: str
    latitude: float
    longitude: float
    occurredAt: str
    fingerprints: list[Fingerprint]


class AnalyzeRequest(StrictModel):
    reportId: str
    categoryId: str
    areaCode: str
    occurredAt: str
    scope: Scope
    thresholds: Thresholds
    images: list[ImageInput]
    comparisonGroups: list[ComparisonGroup]


class FilterResult(StrictModel):
    invalid: bool
    reason: str | None


class ImageLabel(StrictModel):
    name: str
    confidence: float


class FingerprintResult(StrictModel):
    value: str
    version: str


class ImageResult(StrictModel):
    imageId: str
    filter: FilterResult
    labels: list[ImageLabel]
    fingerprint: FingerprintResult


class TargetGroup(StrictModel):
    groupId: str
    score: float


class ReportResult(StrictModel):
    suggestedPriority: str | None
    wasteTypes: list[str]
    targetGroups: list[TargetGroup]


class AnalyzeResponse(StrictModel):
    modelVersion: str
    processingTimeMs: int
    images: list[ImageResult]
    report: ReportResult


app = FastAPI(title="WRMS AI Module", version="0.0.1")


@app.get("/health")
def health():
    return {"status": "UP"}


@app.post("/v1/analyze", response_model=AnalyzeResponse)
def analyze_endpoint(request: AnalyzeRequest):
    return analyze(request)
