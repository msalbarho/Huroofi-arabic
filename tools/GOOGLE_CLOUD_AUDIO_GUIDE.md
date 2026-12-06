# Huroofi – Google Cloud TTS Offline Audio Production Guide (Windows & Cross-Platform)

Use this workflow on your local computer (Windows PowerShell / Command Prompt, macOS, or Linux) to generate Arabic educational speech clips with Google Cloud Text-to-Speech completely within the **$0.00 monthly free tier**, listen to the pilot batch first, and bundle verified `.ogg` files into `app/src/main/res/raw/` so the Android app works **100% offline**.

> **Security & Play Policy Rules:**
> - **NEVER** place API keys, Service Account JSON files, or Google Cloud SDK inside the Android repo, `app/src/`, `.env.example`, `AndroidManifest.xml`, or GitHub.
> - Authenticate **only** in your local workstation terminal via `GOOGLE_CLOUD_TTS_API_KEY` (restricted strictly to Cloud Text-to-Speech API) or Application Default Credentials (ADC).

---

## 1. Prerequisites on Windows
1. Install **Python 3.10+** (`python --version`).
2. Install **FFmpeg** (`ffmpeg -version` and `ffprobe -version` must work in PowerShell; e.g. `winget install Gyan.FFmpeg`).
3. Install **Google Cloud CLI (`gcloud`)** (`winget install Google.CloudSDK`).
4. Install Python dependencies from inside the project root:
```powershell
pip install -r tools\requirements.txt
```

---

## 2. Google Cloud Project Setup & Secure Authentication
1. Create or select a Google Cloud Project in [Google Cloud Console](https://console.cloud.google.com/).
2. Link a Billing Account (required by Google Cloud to activate APIs, while our script enforces a strict **$0.00** character ceiling far inside the free tier).
3. Enable **Cloud Text-to-Speech API** (`texttospeech.googleapis.com`):
```powershell
gcloud services enable texttospeech.googleapis.com --project YOUR_PROJECT_ID
```
4. **Option A – API Key (Quickest for Local Workstation)**:
   - In Google Cloud Console -> *APIs & Services -> Credentials*, create an API key and **restrict API access** strictly to **Cloud Text-to-Speech API**.
   - Set it only in your current PowerShell session (never saved to repo files):
```powershell
$env:GOOGLE_CLOUD_TTS_API_KEY="YOUR_RESTRICTED_KEY"
```
5. **Option B – Application Default Credentials (ADC, Recommended)**:
```powershell
gcloud auth application-default login
gcloud auth application-default set-quota-project Huroofi-Arabic
```
   *(Or create a dedicated Service Account with only `Service Usage Consumer` / minimal TTS access, download its JSON key OUTSIDE the project folder, and set `$env:GOOGLE_APPLICATION_CREDENTIALS="C:\keys\huroofi-tts-sa.json"` in PowerShell.)*

---

## 3. Step 1 – List Available Arabic (`ar-XA`) Voices & Check Dry-Run Budget
List live available voices directly from `texttospeech.googleapis.com`:
```powershell
python tools\generate_google_cloud_audio.py --list-voices
```

Run an offline `--dry-run` character audit before making any request ($0.00 cost):
```powershell
python tools\generate_google_cloud_audio.py --priority ALL --dry-run
```
Expected speech inventory from `audio_production/huroofi_audio_manifest.csv`:
- **P0 (236 clips)**: 4,443 chars
- **P1 (1,002 clips)**: 21,515 chars
- **P2 (31 clips)**: 2,220 chars
- **Total speech (1,269 clips)**: `27,924` formatted chars / `28,178` raw chars (~2.8% of Chirp 3 HD 1,000,000/mo free tier, well within the script's hard `100,000`-char `0 NOK` safety cap).

---

## 4. Step 2 – Generate the 29-Clip Educational Pilot First & Listen
Dry-run the 4 recommended `ar-XA` Chirp 3 HD voices (`Aoede`, `Leda`, `Sulafat`, `Achird`) first (543 chars per voice = 2,172 chars total):
```powershell
python tools\generate_google_cloud_audio.py --pilot-chirp3-voices --dry-run
```
Generate all 4 Chirp 3 HD pilot subfolders (`audio_production/pilot/chirp3_aoede/`, `chirp3_leda/`, `chirp3_sulafat/`, `chirp3_achird/`) for listening comparison:
```powershell
python tools\generate_google_cloud_audio.py --pilot-chirp3-voices
```
*(Or compare Chirp 3 HD vs WaveNet via `--pilot-compare`.)*
Listen carefully to every contrast pair (`سَ/صَ`, `تَ/طَ`, `دَ/ضَ`, `حَ/هَ`, `عَ/أَ`, `قَ/كَ`, `ثَ/ذَ/ظَ`, `بَ/بَا`, `بُ/بُو`, `بِ/بِي`) before proceeding!

---

## 5. Step 3 – Full Production Generation (P0 -> P1 -> P2)
Once you approve the selected voice (e.g. `ar-XA-Chirp3-HD-Aoede`), generate cleanly in priority order (already-valid `.ogg` files are automatically skipped, and interrupted runs resume seamlessly):
```powershell
python tools\generate_google_cloud_audio.py --priority P0 --voice ar-XA-Chirp3-HD-Aoede
python tools\generate_google_cloud_audio.py --priority P1 --voice ar-XA-Chirp3-HD-Aoede
python tools\generate_google_cloud_audio.py --priority P2 --voice ar-XA-Chirp3-HD-Aoede --character-voices
```

---

## 6. Step 4 – Import Into Android App & Verify Strictly Offline
Import generated `.ogg` clips into `app/src/main/res/raw/` cleanly as `GOOGLE_CLOUD_TTS_UNREVIEWED` (leaving linguistic approval honest until reviewed):
```powershell
python tools\audio_import_tool.py --import-dir audio_production\generated --source google_cloud --state-file audio_production\generation_state.json
```
Verify zero corrupt, zero silent, zero orphan, and zero duplicate files:
```powershell
python tools\audio_import_tool.py --strict --check-quality
```
After human linguistic listening verification of P0/contrast clips, mark reviewed clips as `BUNDLED_REVIEWED` (`GOOGLE_CLOUD_TTS_REVIEWED`) via `--mark-reviewed`, keeping `human_studio_clips` strictly separate from Google Cloud TTS!
