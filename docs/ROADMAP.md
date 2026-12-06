# Huroofi – Development Roadmap (future items)

This file records approved future work. Items listed here are **not implemented yet**.

## Approved future feature: report a pronunciation error (approved by project owner 2026-12-06)

Status: planned, not started. No code has been written for this feature.

Goal: let a parent report a wrong pronunciation in any bundled audio clip (letter, word,
sentence or story) so the developer can fix or re-record it.

Requirements:
- Report an error in the pronunciation of a letter, word, sentence or story clip.
- Automatically attach: the recording ID (`audio_id`), the clip's Arabic text (with tashkeel)
  and the app version (versionName / versionCode).
- Allow the parent to write a free-text note to the developer.
- The feature must sit behind the existing parental gate (never reachable by the child alone).
- Send the report through the device's external email app (e.g. `Intent.ACTION_SENDTO` with a
  `mailto:` URI). The app itself sends nothing.
- Do **not** add the `INTERNET` permission to Huroofi.
- Do **not** collect any personal data about children (no child name, age, profile data,
  recordings of the child, device identifiers or analytics in the report).

Related data already in the repo:
- `audio_production/linguistic_review_list.csv` and `app/src/main/assets/audio_asset_metadata.json`
  (`owner_approval`, `future_review_flag`) identify clips that still need careful listening,
  including 8 clips flagged by automatic speech recognition (`ASR_MISMATCH_NEEDS_EAR`).
