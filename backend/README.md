# HY World GPT Backend
FastAPI service scaffold for the Android client.

## Run locally
```bash
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload
```

## Endpoints
- `GET /health`
- `POST /api/v1/worlds` — creates a queued task record.
- `GET /api/v1/worlds/{task_id}` — reads task status.

## Important
This is an API contract scaffold only. It stores tasks in process memory and does not yet call GPT, a queue, GPU workers, or HY-World pipelines. Add durable storage and a job queue before deployment. Keep provider credentials in server-side secret management, never in Android or Git.
