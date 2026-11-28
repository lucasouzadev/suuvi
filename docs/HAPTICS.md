# Haptics map

Single entry point per platform: `Haptics.play(_:)` (iOS, `Design/Haptics.swift`) and
`Haptics.play(Haptic)` / `hapticAction` (Android, `design/Haptics.kt`).

| Kind | iOS | Android | Used on |
|---|---|---|---|
| tap | impact light | TextHandleMove | icon buttons, back, close, header icons, shelf/folder rows, chips, piece/photo cards, info |
| select | selection changed | SegmentTick | SegmentedPill, profile segment, daily Toggle/Switch, face reorder/replace |
| confirm | notification success | Confirm | Create, save/CTA, add piece, add photo/face |
| destructive | notification warning | Reject | delete confirm, remove face/photo, delete menu item |

Rule: new interactive controls must go through this map. Physical-only verification.
