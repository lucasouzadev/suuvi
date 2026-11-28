# Rework ledger

One row per defect class that came back after a fix. A second occurrence means root cause + one owner module + a guard, not another patch.

| Defect class | Occurrences | Owner module after fix | Guard | State |
|---|---|---|---|---|
| 3D viewer blank on first show (model loaded but not drawn) | R1.3 (2026-11-27), R2.1 (2026-11-28) | `ViewerView.load` (iOS) / `ViewerModel` via `produceState` (Android): model rebuilt off the main thread when image or smoothing changes; Canvas draws only from that model | CI screenshots `viewercutout`/`viewerphoto`; device check (cause INFERRED, not reproduced in simulator) | Fixed in code, device check pending |
| Salvar peça wider than the screen (faces row overflow) | R1.4 (2026-11-27, hero card shrunk), R2.3+R2.7 (2026-11-28) | `FacesStrip` (iOS+Android): always 4 equal slots, per-face actions in a menu from `FaceRules.actions`; no buttons under thumbnails | `fixtures/faces.json` "actions" on both platforms; CI screenshot `createdphoto` | Fixed in code, device check pending |
