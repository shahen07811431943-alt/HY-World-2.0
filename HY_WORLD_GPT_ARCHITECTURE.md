# HY-World-GPT Architecture Plan

## Goal

Evolve this fork into HY-World-GPT while preserving the upstream HY-World-2.0 pipeline contracts. GPT agents are assigned per stage; they do not become interchangeable neural-network checkpoints.

## Proposed control plane

- **Coordinator agent:** receives the world-generation request, tracks stage state, routes tasks and validates hand-offs.
- **Stage agents:** separate role prompts and tool permissions for panorama planning, navigation/trajectory reasoning, video/world expansion review, and reconstruction supervision.
- **Tool/model adapters:** invoke image-generation, segmentation, depth, stereo/video, reconstruction, Gaussian-splatting and rendering tools where actual numerical or pixel outputs are required.
- **Contract validators:** enforce the original data formats and schemas at every stage.
- **Backend registry:** selects GPT agent, original model, or compatible external tool per stage; allows rollback.

## Data plane

1. User request and source media.
2. Coordinator creates a typed job plan.
3. Stage agent receives only the inputs needed for its stage.
4. Agent returns structured instructions or parameters.
5. A suitable specialized engine/tool performs pixel, depth, video or 3D computation.
6. Validators check outputs before they enter the next original pipeline stage.
7. Coordinator records status, artifacts and diagnostics.

## Migration sequence

1. Inventory every model invocation, input/output contract, dependency and checkpoint source.
2. Add configuration and adapter interfaces without deleting original implementations.
3. Pilot the lowest-risk reasoning/planning integration (WorldNav) behind a feature flag.
4. Add fixture-based contract tests and compare against the original backend.
5. Integrate additional stage agents only where the required output can be produced and validated.
6. Keep specialized engines for outputs GPT cannot directly generate.
7. Run full pipeline tests and document quality, latency, resource use and API cost before changing defaults.

## Non-goals / constraints

- No claim of 100% parity before measured testing.
- No replacing image/video/depth/3D tensor generation with plain text.
- No secrets in source control.
- No changes to Tencent-Hunyuan upstream repository.
- This branch is documentation-only at this stage; runtime behavior is unchanged.
