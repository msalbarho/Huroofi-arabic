# Huroofi Offline Audio Production & Import Guide

This guide explains how studio-recorded Arabic educational pronunciation assets are validated, imported, reviewed, and tracked inside **Huroofi (`com.aistudio.huroofi.kidapp`)** completely offline.

## 1. Source Manifests
The complete clip inventory exported from `AudioCatalog` lives in:
- `audio_production/huroofi_audio_manifest.csv`
- `audio_production/huroofi_audio_manifest.json`

Priority levels:
- **P0 (`CRITICAL`)**: 28 Arabic letter names, isolated sounds, Fatha, Damma, Kasra, Sukun syllables, Hamzah, Shaddah, Tanween, Madd, critical phonetic contrasts, and the 36 Reading Castle syllable lessons.
- **P1 (`HIGH`)**: Vocabulary words, 108 graded sentences, 16 reading comprehension prompts, 20 stories (titles, 88 pages, 51 comprehension prompts), unique story words, and screen instructions.
- **P2 (`INTERACTIVE`)**: Companion greetings (`companion_boy_zaid`, `companion_girl_sarah`, `companion_robot_robo`), tracing stage cues, game prompts, and Robo encouraging feedback.
- **P3 (`SFX & MUSIC`)**: 23 original procedural sound effects (`sfx_*.ogg`) and the seamless background loop (`music_calm_ambient.ogg`), already bundled in `app/src/main/res/raw/`.

## 2. File Format & Naming Rules
- Android `res/raw/` allows **lowercase ASCII letters, digits, and underscores only**: `^[a-z0-9_]+$`.
- File names must match the `file_name` column in `audio_production/huroofi_audio_manifest.csv` (for example, `letter_alif_name.ogg`, `story_1_page_1.ogg`).
- Recommended encoding: **24 kHz mono OGG Vorbis** (`-c:a libvorbis -ar 24000 -ac 1 -q:a 4`).
- `tools/audio_import_tool.py` also accepts `.wav`, `.mp3`, `.m4a`, `.aac`, and `.flac` from an input directory and converts them automatically via `ffmpeg`.

## 3. Importing New Studio Recordings

### Dry-Run Validation First
```bash
python3 tools/audio_import_tool.py \
  --import-dir /path/to/studio_recordings \
  --dry-run
```

### Standard Safe Import (Marks Speech as `BUNDLED_UNREVIEWED`)
By design, newly imported speech files default to `BUNDLED_UNREVIEWED` (`linguistic_review_status = PENDING`) until a linguistic reviewer signs off:
```bash
python3 tools/audio_import_tool.py \
  --import-dir /path/to/studio_recordings \
  --license "Huroofi Studio Recording"
```

### Promoting Reviewed Studio Recordings (`BUNDLED_REVIEWED`)
After Arabic phonetic/tashkeel verification is complete:
```bash
python3 tools/audio_import_tool.py \
  --import-dir /path/to/approved_recordings \
  --mark-reviewed \
  --license "Huroofi Studio Approved"
```

## 4. Auditing Bundled Assets & Enforcement
Verify integrity, unused files, duplicates, and true speech coverage at any time:
```bash
python3 tools/audio_import_tool.py --strict
```

Release gate requiring all P0 critical clips to be bundled and linguistically approved:
```bash
python3 tools/audio_import_tool.py --strict --fail-on-missing-p0
```

## 5. Playback Tier & Phonetic Safety Rules
At runtime, `EducationalAudioEngine` uses a strict 4-tier offline precedence chain:
1. `BUNDLED_REVIEWED` — Human-recorded and approved studio asset (`res/raw/*.ogg` + approved in `assets/audio_asset_metadata.json`).
2. `BUNDLED_UNREVIEWED` — Bundled file pending linguistic sign-off (never counted as approved/reviewed for critical P0 evaluation).
3. `LOCAL_OFFLINE_TTS` — Offline Android Arabic TTS fallback when studio speech files are missing (honestly reported; never permitted to grant listening scores/stars for sensitive phoneme-contrast or short-vs-long Madd/Harakat tests).
4. `UNAVAILABLE` — No bundled asset and no offline Arabic TTS; UI shows clear notice instead of silent/fake success.
