# WRMS AI models

## CLIP

- Model: `openai/clip-vit-base-patch32`
- Library: `transformers`, Apache-2.0
- Weight/model license: verify and update before any real model is enabled.
- Dataset: evaluate on WRMS-approved local datasets only; dataset license must be recorded before use.

## YOLOv8n

- Model: Ultralytics `YOLOv8n`
- Package/license: AGPL-3.0
- Import boundary: only `pipelines/`
- Weight license: verify and update before any real model is enabled.
- Dataset: no real dataset is bundled in this story; dataset name and license must be recorded before training.

## Story 0.15 mock

The mock pipeline has no model, dataset or external inference dependency.
