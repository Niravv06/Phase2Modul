import os
from fastapi import FastAPI

app = FastAPI(title="FinPilot ML Service", version="0.1.0")


@app.get("/health")
def health():
    return {"status": "ok", "service": "finpilot-ml"}


if __name__ == "__main__":
    import uvicorn

    uvicorn.run("app.main:app", host="0.0.0.0", port=int(os.getenv("ML_PORT", "8000")))
