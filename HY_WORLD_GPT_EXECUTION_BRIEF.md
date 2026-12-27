# HY-World-GPT: End-to-End Implementation Brief

**Target branch:** `hy-world-gpt/android-app`  
**Protected branch:** `main` (do not modify or merge without explicit approval)  
**Purpose:** Turn the existing Android shell + FastAPI stub into a real remote-control client for the original HY-World 2.0 generation and reconstruction pipelines. Preserve the upstream project and its model implementations.

## Non-negotiable acceptance rule

Do not report "world generated" unless a real run has executed neural inference and produced verifiable output artifacts. A successful import, compile, health check, mocked task, or workflow exit code is not a generated world. Never replace an unavailable model with a placeholder image, synthetic status, or fake progress.

## Architecture

- **Android (Kotlin/Compose):** thin client for prompt/image/video upload, task creation, live stage status, result listing, preview, and download/share. No model weights or GPU inference in the APK.
- **API (FastAPI):** authenticated task API, upload validation, durable metadata, artifact access, cancellation, health/readiness, and WebSocket or SSE progress.
- **Coordinator:** optional GPT planner that converts a request into a validated job specification and selects a supported workflow. It must not pretend to perform image/video/3D inference. If no GPT key is configured, deterministic pipeline planning must still work.
- **Queue + worker:** durable queue and separate GPU worker process. Never execute long model jobs inside an HTTP request. Use a database for task state and filesystem/object storage for large artifacts.
- **HY-World adapters:** call the original HY-Pano, WorldNav, WorldStereo, WorldMirror, and 3DGS code using their real documented APIs/CLIs. Keep upstream model code and weights untouched.
- **Viewer:** provide an interactive browser-based 3DGS preview or a supported downloadable artifact. Do not label a video-only preview as a navigable 3D world.

## Phase 0 — repository and hardware audit

1. Read the current upstream README, `hyworld2/panogen/README.md`, `hyworld2/worldgen/README.md`, `DOCUMENTATION.md`, submodule configuration, and all relevant CLI argument parsers.
2. Produce a verified compatibility matrix: Python, CUDA, PyTorch, GPU VRAM, GPU count, system RAM, disk, model IDs, gated model access, and required environment variables.
3. Separate CPU-only CI checks from GPU inference. Standard GitHub-hosted Ubuntu runners must not be assumed to have NVIDIA GPUs.
4. Do not download multi-gigabyte/billion-parameter checkpoints during ordinary CI. Use an explicit opt-in GPU integration workflow and cache checkpoints on the GPU host.

## Phase 1 — backend foundation

Implement under `backend/`:
- Settings from environment variables; never commit tokens or expose them to Android.
- Persistent task store (SQLite for local/dev, PostgreSQL-ready abstraction for deployment).
- Durable worker queue (Redis-backed queue or a clearly documented equivalent).
- Task lifecycle: `queued -> planning -> running -> validating -> completed|failed|cancelled`.
- Stage records with timestamps, progress messages, logs, and artifact manifests.
- Endpoints: health, readiness, create task, get task, list tasks, cancel task, upload input, list/download artifacts, and live progress.
- Upload limits, MIME/content validation, generated filenames, per-task isolation, cleanup policy, and authentication.
- Idempotency and recovery after API/worker restart. Never keep authoritative task state only in a Python dictionary.
- Tests for all endpoints, queue behavior, failure/retry, path traversal, oversized files, and restart recovery.

## Phase 2 — real HY-World execution adapters

Implement a worker adapter layer that preserves original entry points and CLI contracts. Use the original repository's own scripts, not invented replacement model code.

### A. Text or image to a world
1. Text prompt: invoke the documented HY-Pano-2 pipeline to create a 360-degree panorama. Image prompt: validate and route through the documented image-conditioned panorama path if supported by the actual installed HY-Pano API. If unsupported, state the limitation rather than silently treating an ordinary image as a panorama.
2. Verify `panorama.png` exists, is readable, and has expected dimensions before proceeding.
3. Create/validate the scene metadata required by WorldNav. Follow the original examples and code; do not invent a metadata schema.
4. Run the documented WorldNav trajectory planning stage (`traj_generate.py`) with configured VLM endpoint and supported flags.
5. Run trajectory rendering (`traj_render.py`) with a GPU count supported by the host.
6. Run WorldStereo 2.0 expansion (`video_gen.py`) with a model variant selected from the original supported choices.
7. Run GS data preparation (`gen_gs_data.py`).
8. Run 3D Gaussian Splatting training/export (`world_gs_trainer.py`) with a profile matched to actual GPU memory and GPU count. Start with a small smoke profile only if the original implementation supports it; do not invent flags.
9. Validate final output: non-empty 3DGS checkpoint/PLY/SPZ and/or mesh as actually produced, expected metadata, readable files, and a preview. Record every command, exit code, duration, and artifact.

The original worldgen README currently documents five stages and a multi-GPU setup (CUDA 12.8, Python 3.11+, >=4 GPUs recommended, vLLM VLM service). Its exact commands and flags must be treated as authoritative and rechecked against the current source before execution. The published example uses `traj_generate.py`, `traj_render.py`, `video_gen.py`, `gen_gs_data.py`, and `python -m world_gs_trainer default`.

### B. Multi-view images/video to 3D
- Use the original `WorldMirrorPipeline` API or CLI from `hyworld2.worldrecon.pipeline`.
- Validate image/video inputs and preserve source files.
- Save the original output formats (point cloud, depth, camera data, Gaussian attributes/PLY as available).
- Distinguish reconstruction from text-to-world generation in API and UI.

### C. Failure behavior
- Fail fast on missing GPU, unsupported CUDA, unavailable weights, inaccessible gated models, missing VLM service, missing submodules, or insufficient disk.
- Return a precise failed stage and actionable error; do not mark the task completed.
- Preserve intermediate files for debugging and allow safe retry/resume only where the upstream stage supports it.

## Phase 3 — GPT coordinator

- Define a strict JSON job schema (input type, prompt, workflow, quality profile, seed, optional constraints).
- GPT may interpret the request, ask for missing required inputs, select only registered workflows, and explain progress/errors.
- Validate all model-generated plans against a server-side allowlist. Never execute arbitrary shell commands, paths, URLs, or code emitted by the model.
- Keep model/provider keys server-side. Add request budgets, timeouts, redaction, and audit logs.
- Provide a deterministic non-GPT fallback so the app remains usable without an LLM key.
- GPT is the coordinator, not a substitute for HY-Pano, WorldNav, WorldStereo, WorldMirror, or 3DGS.

## Phase 4 — Android application

- Complete Arabic RTL Compose UI: prompt, input type, image/video picker, quality profile, create/cancel, task history, stage timeline, logs/errors, and result gallery.
- Use HTTPS only; configure API base URL per build/deployment. No embedded secrets.
- Upload large files with progress and retry/resume where supported.
- Use polling with backoff or SSE/WebSocket for progress; handle process death and restore task state.
- Add a real 3D preview route. If the upstream viewer is served by the backend, use a secured WebView/browser surface with explicit session handling; otherwise provide downloadable PLY/SPZ/mesh and clear viewer compatibility notes.
- Keep Android memory/CPU use low; do not load model weights or train on the phone.

## Phase 5 — deployment and CI

- Keep normal GitHub Actions workflows limited to lint, unit tests, Python syntax, API tests, Android build, and artifact packaging.
- Add a separate manually triggered GPU integration workflow that targets a configured self-hosted GPU runner (labels must be documented). It must refuse to start if CUDA/GPU/VRAM checks fail.
- Use a fixed, small, legally redistributable test input and user-configured model cache. Do not commit model weights or sample user data.
- Upload a run manifest and generated preview/artifacts only when the real pipeline succeeded. Do not upload secrets or full private logs.
- Add deployment documentation for a persistent GPU host, reverse proxy/TLS, worker service, storage, backup, and monitoring.
- Add a clear teardown/retention policy for uploaded media and generated worlds.

## Phase 6 — end-to-end acceptance

A release candidate is accepted only after all of these pass:
1. Android debug APK builds successfully and installs on Android 15.
2. API, queue, and worker survive restart without losing task records.
3. Upload from Android reaches the backend and is safely stored.
4. A real GPU worker runs a real supported HY-World inference path with downloaded official weights.
5. Logs show the actual upstream model stages and nonzero inference durations.
6. The final 3D asset exists, is non-empty, parses successfully, and can be previewed or downloaded.
7. A failed/missing-GPU run is reported as failed, never completed.
8. A second task can run without corrupting or overwriting the first task's outputs.
9. All existing upstream files and model code remain present; no destructive edits to original pipelines.
10. The run manifest includes commit SHA, environment versions, GPU model/VRAM, model IDs, stage exit codes, artifact hashes, and final artifact paths (never credentials).

## Required deliverables

- Working backend API + durable queue + worker.
- Actual HY-World adapter implementations, with tests.
- Android APK + source.
- Deployment and GPU-runner setup documentation.
- Automated CPU CI and opt-in GPU E2E workflow.
- A real, reproducible sample world-generation run manifest and preview before claiming full completion.

## Execution instructions for the coding agent

Work directly on `hy-world-gpt/android-app`. Inspect before editing. Implement in small commits in the order above. Do not touch `main`. Do not delete, stub out, or replace original HY-World model code. Run all feasible tests after each phase. If no compatible GPU runner or model access is configured, finish the code and CPU tests, clearly mark GPU inference as **BLOCKED / NOT EXECUTED**, and list the exact external prerequisite; never fabricate a successful world-generation result.
