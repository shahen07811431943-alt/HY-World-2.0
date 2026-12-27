# HY-World-GPT: Model Replacement Map

Status: architecture audit and migration plan. No original model has been removed or replaced yet.

## Migration invariant

Each original pipeline stage keeps its input contract, output contract, ordering, and downstream hand-off. A GPT adapter may replace a model call only when it can produce the required output schema and pass stage-specific validation. GPT is an orchestrator/reasoning service, not a drop-in set of neural-network weights.

## Initial stage inventory

| Original component | Existing responsibility | Proposed GPT role | Required non-GPT capability / validation |
|---|---|---|---|
| HY-Pano 2.0 / HunyuanImage-3 | Panorama image generation | Interpret scene brief, prepare prompts, inspect outputs, coordinate generation | A real image-generation engine must produce panorama pixels; validate dimensions, projection, seams, visual continuity |
| HY-Pano Qwen backend | Image-edit-based panorama workflow | Plan edits and validate requested changes | Image-edit engine remains necessary unless a compatible image-generation API is integrated |
| WorldNav / Qwen3-VL-8B | Visual understanding and trajectory planning | GPT vision agent can analyze observations and propose structured waypoints/actions | Preserve exact trajectory schema; validate coordinate frame, collision/safety constraints, deterministic parsing |
| WorldStereo 2.0 | Video/world expansion and stereo-conditioned generation | GPT can plan/critique scene expansion and reason over sampled frames | Stereo/depth/video generation engine remains necessary; validate temporal consistency, depth and camera geometry |
| SAM3 | Segmentation | GPT can describe/choose segmentation tasks and inspect masks | Segmentation engine or equivalent tool must generate pixel masks; validate mask dimensions/classes |
| MoGe and related geometry tools | Depth/geometry estimation | GPT can reason about geometry results and request corrections | Numerical depth/geometry estimator remains necessary; validate scale, camera calibration and coordinate conventions |
| ZIM / GD utilities | Supporting visual/geometry processing | GPT can coordinate and interpret outputs | Keep compatible processing implementation until an equivalent is proven |
| WorldMirror 2.0 | World reconstruction / 3D Gaussian Splatting pipeline | GPT can supervise reconstruction, diagnose failures and select parameters | Reconstruction and optimization engine must generate valid 3D data; validate camera poses, splat schema, coverage and render quality |
| Gaussian-splatting trainer | Train/compose world representation | GPT can configure and monitor runs | Keep numerical trainer/renderer; validate output files and rendered views |

## Adapter contract

Every proposed replacement adapter must:
1. Accept the same arguments and data types as the original call site.
2. Return the exact structure expected by downstream code.
3. Keep image, video, depth, camera-pose and 3D binary data in their native formats; do not ask a text model to fabricate these payloads.
4. Validate all model responses against a strict schema before passing them downstream.
5. Support timeouts, retries with limits, error propagation, request IDs and logging with secrets redacted.
6. Be configurable so the original backend remains available as a fallback during evaluation.
7. Be tested against fixed fixtures and compared with the original stage's outputs.

## Acceptance criteria

A stage is not considered replaced merely because the code runs or the API returns text. It must pass contract tests, geometry/image/video validation, and representative end-to-end tests. Exact parity is not assumed; report measured quality and known differences.

## API security and operations

- Read API credentials only from environment variables or a secret manager.
- Never commit API keys, tokens, or personal credentials.
- ChatGPT subscriptions and API usage are separate; API billing and account setup require an authorized account holder.
- GPT calls are cloud requests and require network access; local model weights are not created by this integration.
