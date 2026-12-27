from datetime import datetime, timezone
from enum import Enum
from typing import Optional
from uuid import uuid4

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field

app = FastAPI(title="HY World GPT API", version="0.1.0")

class TaskStatus(str, Enum):
    queued = "queued"
    planning = "planning"
    running = "running"
    completed = "completed"
    failed = "failed"

class CreateWorldRequest(BaseModel):
    prompt: str = Field(min_length=3, max_length=8000)
    output_quality: str = Field(default="preview", pattern="^(preview|high)$")

class Stage(BaseModel):
    key: str
    title: str
    status: str = "pending"

class WorldTask(BaseModel):
    task_id: str
    prompt: str
    status: TaskStatus
    created_at: datetime
    stages: list[Stage]
    result_url: Optional[str] = None
    message: str

TASKS: dict[str, WorldTask] = {}
PIPELINE = [
    ("panorama", "توليد المشهد البانورامي"),
    ("trajectory", "تخطيط حركة الكاميرا"),
    ("expansion", "توسيع العالم"),
    ("reconstruction", "إعادة البناء ثلاثي الأبعاد"),
]

@app.get("/health")
def health():
    return {"status": "ok", "service": "hy-world-gpt-api"}

@app.post("/api/v1/worlds", response_model=WorldTask, status_code=202)
def create_world(request: CreateWorldRequest):
    task_id = str(uuid4())
    task = WorldTask(task_id=task_id, prompt=request.prompt, status=TaskStatus.queued,
        created_at=datetime.now(timezone.utc),
        stages=[Stage(key=key, title=title) for key, title in PIPELINE],
        message="تم استلام الطلب. لم يتم تشغيل محركات التوليد بعد.")
    TASKS[task_id] = task
    return task

@app.get("/api/v1/worlds/{task_id}", response_model=WorldTask)
def get_world(task_id: str):
    task = TASKS.get(task_id)
    if task is None:
        raise HTTPException(status_code=404, detail="World task not found")
    return task
