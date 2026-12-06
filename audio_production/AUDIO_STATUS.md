# Huroofi audio status (Phase 10B.3, 2026-12-06)

- Bundled audio in `app/src/main/res/raw/`: **1293** Ogg Vorbis files
  = **1269** speech clips (Google Cloud Text-to-Speech, voice `ar-XA-Chirp3-HD-Sulafat`)
  + **24** original procedural SFX / ambient music.
- Speech format: Ogg Vorbis, 24 kHz mono, ~56 kbps, loudness-normalised to about -18 LUFS
  (true peak <= -1 dBTP), leading silence 100–500 ms, trailing silence < 800 ms.
- Total bundled audio size: ~26.1 MB (26,066,261 bytes). Works fully offline (no INTERNET permission).
- Recording source stays Google Cloud TTS. No clip is labelled as a human studio recording.

## Approval / review status (project owner decision, 2026-12-06)
- Sulafat approved as the main teaching voice; all 1269 recordings approved for the current development build.
- `OWNER_APPROVED_LISTENED` (10 clips): actually listened to and approved by the owner →
  metadata `BUNDLED_REVIEWED` / `GOOGLE_CLOUD_TTS_REVIEWED` / `APPROVED`.
- `OWNER_APPROVED_BULK` (1259 clips): approved by owner decision **without individual listening** →
  metadata stays `BUNDLED_UNREVIEWED` / `GOOGLE_CLOUD_TTS_UNREVIEWED` / `PENDING`.
  Consequence: bulk approval alone never unlocks pronunciation-sensitive scoring
  (`ArabicReadingEngine.canScoreListeningExercise(..., requireReviewedSpeech = true)`), e.g. harakat
  listen-match, madd hear-and-compare, confusable-pair drills. Those still need a real human review.
- Lists: `owner_review_approvals.json`, `linguistic_review_list.csv` (301 P0/flagged clips),
  `human_review_needed.json`.

## Future listening list (ASR differences, NOT treated as errors)
`story_word_114` (سَقَتْ), `story_word_186` (غَنَّى), `story_word_195` (الدُّبُّ), `story_word_253` (بَنَيَا),
`vocab_w_brother` (أَخٌ), `vocab_w_count` (يَعُدُّ), `vocab_w_gray` (رَمَادِيٌّ), `vocab_w_uncle_p` (عَمٌّ).
Flagged as `future_review_flag = ASR_MISMATCH_NEEDS_EAR` in metadata. Kept, not deleted.

## Technical notes resolved
- Start truncation: re-scanned all 1269 current files: every clip has >= 100 ms lead before speech onset
  and the first 10 ms are below -45 dB (no file starts or ends mid-sound). The earlier "possible
  truncated start" flags were gradual sibilant onsets (from about -60 dB) and were padded to 150 ms.
- Stale "long leading silence ~1000 ms" flags in `linguistic_review_list.csv` were from before
  trimming; `auto_flags` now reflect the current files (old values kept in `auto_flags_before_10B2`).
- 4 clips keep an intentional internal pause of 1.2–1.6 s ('...' syllable pauses / sentence break).

## Usage / cost
- Google Cloud TTS characters consumed (ledger, all runs incl. pilot, retries, diagnostics):
  **35,916** Chirp 3 HD chars (free tier 1,000,000 chars/month) → expected cost 0.
- Generation tool: `tools/generate_google_cloud_audio.py`; import tool: `tools/audio_import_tool.py`.
  Not committed: `audio_production/generated/` (duplicate of res/raw) and `audio_production/pilot/` (voice samples).
