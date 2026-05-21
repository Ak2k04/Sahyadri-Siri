import os, json
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from typing import Optional
import google.generativeai as genai
from dotenv import load_dotenv

load_dotenv()
genai.configure(api_key=os.environ.get("GEMINI_API_KEY", ""))

app = FastAPI(title="Sahyadri Siri Scoring API")

SYSTEM_PROMPT = """You are an expert water quality analyst for the Western Ghats river system in India.
You receive citizen observations of streams and springs and compute a Water Health Score.

SCORING RULES:
- Score range: 0 (severely polluted) to 100 (pristine)
- Recency weight: reports from last 2 hours count 3x, last 6 hours count 2x, older count 1x
- Clarity weight: 40% of score. Clarity 5=100pts, 4=80pts, 3=60pts, 2=30pts, 1=0pts
- Flow weight: 20% of score. HIGH=100pts, MEDIUM=70pts, LOW=40pts
- Smell weight: 30% of score. NONE=100pts, MILD=40pts, STRONG=0pts
- Visible pollution: if ANY report has visiblePollution=true, cap the maximum score at 45
- STRONG smell in ANY report in last 3 hours: CRITICAL FLAG, cap score at 30
- Minimum 2 reports needed for full confidence. 1 report = low confidence
- If score drops more than 25 points vs previous_score, set alert_triggered=true

OUTPUT: Respond ONLY with valid JSON, no markdown, no extra text:
{
  "score": integer 0-100,
  "confidence": float 0.0-1.0,
  "status": "CLEAN" or "WARNING" or "POLLUTED",
  "alert_triggered": boolean,
  "alert_reason": string or null,
  "summary": one plain English sentence for a villager,
  "kannada_summary": same sentence in Kannada script
}"""

class ReportItem(BaseModel):
    clarity: int
    flow: str
    smell: str
    visiblePollution: bool
    pollutionNote: str = ""
    ageMinutes: int

class ScoreRequest(BaseModel):
    stream_id: str
    stream_name: str
    previous_score: Optional[float] = None
    reports: list[ReportItem]

class ScoreResponse(BaseModel):
    stream_id: str
    score: int
    confidence: float
    status: str
    alert_triggered: bool
    alert_reason: Optional[str]
    summary: str
    kannada_summary: str

@app.get("/health")
def health():
    return {"status": "ok", "service": "sahyadri-siri-scorer"}

@app.post("/score", response_model=ScoreResponse)
async def compute_score(request: ScoreRequest):
    if not request.reports:
        raise HTTPException(status_code=400, detail="At least one report required")

    reports_json = json.dumps([r.model_dump() for r in request.reports], indent=2)
    user_message = f"""
stream_name: {request.stream_name}
previous_score: {request.previous_score}
reports: {reports_json}
"""

    model = genai.GenerativeModel(
        model_name="gemini-2.5-flash",
        system_instruction=SYSTEM_PROMPT,
        generation_config=genai.GenerationConfig(
            temperature=0.1,
            response_mime_type="application/json"
        )
    )

    try:
        response = model.generate_content(user_message)
        result = json.loads(response.text)
        return ScoreResponse(
            stream_id=request.stream_id,
            score=int(result["score"]),
            confidence=float(result["confidence"]),
            status=result["status"],
            alert_triggered=bool(result["alert_triggered"]),
            alert_reason=result.get("alert_reason"),
            summary=result["summary"],
            kannada_summary=result["kannada_summary"]
        )
    except (json.JSONDecodeError, KeyError) as e:
        raise HTTPException(status_code=500, detail=f"Gemini response parse error: {str(e)}")

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8081)
