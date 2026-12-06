#!/usr/bin/env python3
"""
Huroofi Offline Audio Production Tool using Google Cloud Text-to-Speech (Phase 10B.1).

IMPORTANT:
- Runs strictly OFFLINE relative to the Android app build (dev/production machine only).
- NEVER embeds API keys, Service Account JSON files, or Google Cloud SDK into the Android app.
- Authenticates via GOOGLE_CLOUD_TTS_API_KEY env var (REST X-Goog-Api-Key header, never printed/stored)
  or Application Default Credentials (GOOGLE_APPLICATION_CREDENTIALS / `gcloud auth application-default login`).
- Enforces strict $0.00 / 100,000-char global cap with persistent local usage accounting.
- Converts TTS output to 24 kHz mono OGG Vorbis (~48-64 kbps), checks silence/clipping/decode,
  supports safe resume, and flags phonetic contrasts for human linguistic review before P0 approval.
"""

from __future__ import annotations

import argparse
import base64
import csv
import json
import os
import pathlib
import re
import subprocess
import sys
import tempfile
import time
import urllib.error
import urllib.request
from types import SimpleNamespace
from typing import Dict, List, Optional, Tuple

RAW_STEM_RE = re.compile(r"^[a-z0-9_]+$")

# Official Google Cloud Text-to-Speech monthly free tiers & per-1M overage USD pricing
FREE_TIER_CHARS_PER_MONTH = {
    "chirp3_hd": 1_000_000,   # $30.00 / 1M after free tier
    "wavenet": 4_000_000,     # $4.00 / 1M after free tier
    "standard": 4_000_000,    # $4.00 / 1M after free tier
}
PRICE_PER_MILLION_USD = {
    "chirp3_hd": 30.0,
    "wavenet": 4.0,
    "standard": 4.0,
}

# Strict global safety cap requested for Phase 10B.1 (includes pilot, retries, and full batch)
DEFAULT_GLOBAL_MAX_CHARS = 100_000
DEFAULT_SAFE_MAX_CHARS = {
    "chirp3_hd": 100_000,
    "wavenet": 100_000,
    "standard": 100_000,
}

# Recommended ar-XA voices (verified against official Google Cloud TTS ar-XA voice list)
DEFAULT_CHIRP3_FEMALE_PRIMARY = "ar-XA-Chirp3-HD-Aoede"
DEFAULT_CHIRP3_FEMALE_ALT = "ar-XA-Chirp3-HD-Leda"
DEFAULT_CHIRP3_FEMALE_WARM = "ar-XA-Chirp3-HD-Sulafat"
DEFAULT_CHIRP3_MALE = "ar-XA-Chirp3-HD-Achird"
DEFAULT_WAVENET_FEMALE = "ar-XA-Wavenet-A"
DEFAULT_WAVENET_MALE = "ar-XA-Wavenet-B"

PILOT_CHIRP3_VOICES: List[str] = [
    DEFAULT_CHIRP3_FEMALE_PRIMARY,
    DEFAULT_CHIRP3_FEMALE_ALT,
    DEFAULT_CHIRP3_FEMALE_WARM,
    DEFAULT_CHIRP3_MALE,
]

PILOT_CLIP_IDS: List[str] = [
    # Letter names
    "letter_alif_name",
    "letter_baa_name",
    # Short harakat on Baa
    "letter_baa_fatha",
    "letter_baa_damma",
    "letter_baa_kasra",
    # Confusable minimal pairs (critical Arabic articulation)
    "letter_seen_fatha",
    "letter_saad_fatha",
    "letter_taa_fatha",
    "letter_taa_heavy_fatha",
    "letter_daal_fatha",
    "letter_daad_fatha",
    "letter_haa_fatha",
    "letter_haa_light_fatha",
    "letter_ayn_fatha",
    "letter_alif_fatha",
    "letter_qaaf_fatha",
    "letter_kaaf_fatha",
    "letter_thaa_fatha",
    "letter_dhaal_fatha",
    "letter_dhaa_heavy_fatha",
    # Long vowels (Madd vs short)
    "madd_alif_baa",
    "madd_waw_baa",
    "madd_yaa_baa",
    # Sukun, Shaddah, Tanween
    "letter_baa_sukun_example",
    "shaddah_baa",
    "tanween_fath",
    # Word, graded sentence, and story paragraph
    "letter_alif_word_1",
    "reading_s_001",
    "story_1_page_1",
]

HUMAN_REVIEW_PRIORITY_CATEGORIES = {
    "LETTER_ISOLATED",
    "LETTER_HARAKAT",
    "LETTER_SUKUN_EXAMPLE",
    "SHADDAH",
    "TANWEEN",
    "MADD",
    "SYLLABLE",
}


def detect_model_family(voice_name: str) -> str:
    lower = voice_name.lower()
    if "chirp3-hd" in lower or "chirp" in lower:
        return "chirp3_hd"
    if "wavenet" in lower:
        return "wavenet"
    return "standard"


def voice_language_code(voice_name: str) -> str:
    parts = voice_name.split("-")
    if len(parts) >= 2:
        return f"{parts[0]}-{parts[1]}"
    return "ar-XA"


def estimate_cost_usd(chars: int, model_family: str, already_used_in_ledger: int = 0) -> float:
    free_limit = FREE_TIER_CHARS_PER_MONTH.get(model_family, 1_000_000)
    rate = PRICE_PER_MILLION_USD.get(model_family, 30.0)
    billable_after = max(0, (already_used_in_ledger + chars) - free_limit) - max(0, already_used_in_ledger - free_limit)
    return round((billable_after / 1_000_000.0) * rate, 4)


def prepare_tts_payload(row: Dict[str, str], voice_name: str, use_ssml: bool) -> Tuple[str, bool, int]:
    """
    Prepare text or SSML input preserving full Arabic tashkeel without distortion.
    Returns: (payload_text, is_ssml, billable_char_count).
    Note: Chirp 3 HD receives plain vocalized Arabic text + AudioConfig.speaking_rate;
    SSML is only emitted when explicitly requested for WaveNet/Standard models.
    """
    raw_text = row.get("arabic_script_tashkeel", "").strip()
    model_family = detect_model_family(voice_name)
    speed_code = row.get("reading_speed", "MODERATE_CLEAR")

    if use_ssml and model_family in ("wavenet", "standard"):
        rate = "86%" if speed_code == "SLOW_CHILD" else ("94%" if speed_code == "MODERATE_CLEAR" else "100%")
        escaped = (
            raw_text.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("...", '<break time="320ms"/>')
            .replace("—", '<break time="240ms"/>')
        )
        ssml = f'<speak><prosody rate="{rate}">{escaped}</prosody></speak>'
        return ssml, True, len(ssml)

    # Chirp 3 HD & plain-text mode: keep diacritics intact and normalize wide separator spaces
    clean_plain = raw_text.replace("...", "، ").replace("—", "، ")
    return clean_plain, False, len(clean_plain)


def select_voice_for_row(
    row: Dict[str, str],
    primary_voice: str,
    use_character_voices: bool,
    zaid_voice: str,
    sarah_voice: str,
    robo_voice: str,
) -> str:
    if not use_character_voices:
        return primary_voice
    voice_type = row.get("voice_type", "")
    if voice_type == "CHARACTER_ZAID":
        return zaid_voice
    if voice_type == "CHARACTER_SARAH":
        return sarah_voice
    if voice_type == "CHARACTER_ROBO":
        return robo_voice
    return primary_voice


def probe_audio_quality(path: pathlib.Path) -> Tuple[bool, int, Optional[float], str]:
    """
    Verify decoded audio integrity, duration > 0, non-silence, and zero clipping via ffprobe + ffmpeg.
    Returns (ok, duration_ms, max_volume_db, message).
    """
    if not path.exists() or path.stat().st_size == 0:
        return False, 0, None, "file is empty or missing"
    try:
        probe_raw = subprocess.check_output(
            [
                "ffprobe",
                "-v",
                "quiet",
                "-print_format",
                "json",
                "-show_streams",
                "-show_format",
                str(path),
            ],
            text=True,
            stderr=subprocess.STDOUT,
        )
        probe = json.loads(probe_raw)
    except Exception as exc:
        return False, 0, None, f"ffprobe failed: {exc}"

    audio_streams = [s for s in probe.get("streams", []) if s.get("codec_type") == "audio"]
    if not audio_streams:
        return False, 0, None, "no audio stream"

    dur_str = probe.get("format", {}).get("duration") or audio_streams[0].get("duration") or "0"
    try:
        dur_ms = int(round(float(dur_str) * 1000.0))
    except ValueError:
        dur_ms = 0
    if dur_ms <= 0:
        return False, 0, None, "duration <= 0 ms"

    dec = subprocess.run(
        ["ffmpeg", "-v", "error", "-i", str(path), "-af", "volumedetect", "-f", "null", "-"],
        capture_output=True,
        text=True,
    )
    if dec.returncode != 0:
        return False, dur_ms, None, f"ffmpeg decode error: {dec.stderr.strip() or dec.returncode}"

    # volumedetect outputs on stderr even with -v error when filter logs info, fallback to -v info if absent
    vol_out = subprocess.run(
        ["ffmpeg", "-hide_banner", "-nostats", "-i", str(path), "-af", "volumedetect", "-f", "null", "-"],
        capture_output=True,
        text=True,
    )
    max_vol = None
    m = re.search(r"max_volume:\s*(-?[0-9]+(?:\.[0-9]+)?|-inf)\s*dB", vol_out.stderr)
    if m:
        raw_val = m.group(1)
        if raw_val == "-inf":
            return False, dur_ms, -120.0, "silent audio stream (-inf dB)"
        max_vol = float(raw_val)
        if max_vol < -55.0:
            return False, dur_ms, max_vol, f"silent or near-silent audio (max_volume={max_vol:.1f} dB)"
        if max_vol >= -0.05:
            return False, dur_ms, max_vol, f"clipped audio detected (max_volume={max_vol:.2f} dB)"

    return True, dur_ms, max_vol, "ok"



LOUDNORM_TARGET_I = -18.0
LOUDNORM_TARGET_TP = -1.5
LOUDNORM_TARGET_LRA = 11
TTS_SOURCE_VOLUME_GAIN_DB = -6.0    # requested from Google so the 16-bit source keeps headroom
RAW_CLIP_FULL_SCALE = 32767          # |sample| >= this (or == -32768) counts as a full-scale sample
RAW_CLIP_MAX_RUN = 3                 # >= 3 consecutive full-scale samples = true source clipping
RAW_CLIP_FLAG_TOTAL = 10             # > 10 isolated full-scale touches: keep, but flag for listening review


def analyze_raw_source_clipping(path: pathlib.Path) -> Dict[str, object]:
    """Inspect the UNPROCESSED LINEAR16 TTS WAV for genuine clipping before any gain or limiting."""
    import array
    import math
    import wave

    with wave.open(str(path), "rb") as w:
        if w.getsampwidth() != 2:
            return {"ok": False, "reason": f"unexpected sample width {w.getsampwidth()}"}
        frames = w.readframes(w.getnframes())
    samples = array.array("h")
    samples.frombytes(frames)
    if sys.byteorder != "little":
        samples.byteswap()
    peak = 0
    full_scale = 0
    run = 0
    max_run = 0
    for s in samples:
        a = -s if s < 0 else s
        if a > peak:
            peak = a
        if s >= RAW_CLIP_FULL_SCALE or s <= -RAW_CLIP_FULL_SCALE:
            full_scale += 1
            run += 1
            if run > max_run:
                max_run = run
        else:
            run = 0
    peak_dbfs = -120.0 if peak == 0 else round(20.0 * math.log10(peak / 32768.0), 2)
    clipped = max_run >= RAW_CLIP_MAX_RUN
    return {
        "ok": not clipped,
        "flag_many_full_scale_touches": (not clipped) and full_scale > RAW_CLIP_FLAG_TOTAL,
        "raw_peak_dbfs": peak_dbfs,
        "raw_full_scale_samples": full_scale,
        "raw_max_consecutive_full_scale": max_run,
        "reason": (
            f"true source clipping (full_scale_samples={full_scale}, max_consecutive={max_run})" if clipped else "ok"
        ),
    }


def apply_peak_headroom(src: pathlib.Path, headroom_db: float = 3.0) -> None:
    """Lower TTS peaks by ~3 dB and cap at -1 dBFS so the QC clipping check stays meaningful."""
    tmp = src.with_suffix(src.suffix + ".headroom.wav")
    subprocess.run(
        [
            "ffmpeg",
            "-y",
            "-v",
            "error",
            "-i",
            str(src),
            "-af",
            f"volume=-{headroom_db}dB,alimiter=limit=0.89:attack=1:release=50:level=disabled",
            "-c:a",
            "pcm_s16le",
            "-ar",
            "24000",
            "-ac",
            "1",
            str(tmp),
        ],
        check=True,
    )
    tmp.replace(src)


def convert_wav_to_huroofi_ogg(src_wav: pathlib.Path, dst_ogg: pathlib.Path) -> None:
    """
    Convert LINEAR16 WAV from Google Cloud TTS to 24 kHz mono OGG Vorbis 56 kbps.
    Loudness is made uniform with a measured two-pass (linear) EBU R128 normalisation to
    LOUDNORM_TARGET_I LUFS / LOUDNORM_TARGET_TP dBTP, followed by a -1 dBFS safety limiter with
    auto-level disabled (it never pushes peaks back up to 0 dBFS), highpass and a 30 ms tail pad.
    """
    dst_ogg.parent.mkdir(parents=True, exist_ok=True)
    target = f"I={LOUDNORM_TARGET_I}:TP={LOUDNORM_TARGET_TP}:LRA={LOUDNORM_TARGET_LRA}"
    measure = subprocess.run(
        [
            "ffmpeg", "-hide_banner", "-nostats", "-i", str(src_wav),
            "-af", f"highpass=f=60,loudnorm={target}:print_format=json",
            "-f", "null", "-",
        ],
        capture_output=True,
        text=True,
        check=True,
    )
    m = re.search(r"\{[^{}]*\"input_i\"[^{}]*\}", measure.stderr, re.S)
    norm = f"loudnorm={target}"
    if m:
        st = json.loads(m.group(0))
        if st.get("input_i") not in (None, "-inf") and st.get("input_tp") not in (None, "-inf"):
            norm = (
                f"loudnorm={target}:measured_I={st['input_i']}:measured_TP={st['input_tp']}"
                f":measured_LRA={st['input_lra']}:measured_thresh={st['input_thresh']}"
                f":offset={st['target_offset']}:linear=true"
            )
    af_chain = f"highpass=f=60,{norm},alimiter=limit=0.89:attack=1:release=50:level=disabled,apad=pad_dur=0.03"
    subprocess.run(
        [
            "ffmpeg", "-y", "-v", "error", "-i", str(src_wav),
            "-af", af_chain,
            "-c:a", "libvorbis", "-ar", "24000", "-ac", "1", "-b:a", "56k",
            str(dst_ogg),
        ],
        check=True,
    )


def load_manifest_rows(manifest_path: pathlib.Path) -> List[Dict[str, str]]:
    if not manifest_path.exists():
        raise FileNotFoundError(f"Manifest not found: {manifest_path}")
    if manifest_path.suffix.lower() == ".json":
        data = json.loads(manifest_path.read_text(encoding="utf-8"))
        return [{k: str(v) for k, v in item.items()} for item in data.get("clips", [])]
    with manifest_path.open("r", encoding="utf-8", newline="") as f:
        return list(csv.DictReader(f))


def load_json_dict(path: pathlib.Path, default: dict) -> dict:
    if not path.exists():
        return json.loads(json.dumps(default))
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except Exception:
        return json.loads(json.dumps(default))


def save_json_dict(path: pathlib.Path, data: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


class _RestTtsNamespace:
    class AudioEncoding:
        LINEAR16 = "LINEAR16"

    @staticmethod
    def SynthesisInput(**kwargs):
        return {k: v for k, v in kwargs.items() if v is not None}

    @staticmethod
    def VoiceSelectionParams(**kwargs):
        return {
            "languageCode": kwargs.get("language_code", "ar-XA"),
            "name": kwargs.get("name", ""),
        }

    @staticmethod
    def AudioConfig(**kwargs):
        cfg = {
            "audioEncoding": kwargs.get("audio_encoding", "LINEAR16"),
            "sampleRateHertz": kwargs.get("sample_rate_hertz", 24000),
        }
        if "speaking_rate" in kwargs:
            cfg["speakingRate"] = kwargs["speaking_rate"]
        if "volume_gain_db" in kwargs:
            cfg["volumeGainDb"] = kwargs["volume_gain_db"]
        return cfg


class RestApiKeyTtsClient:
    """Google Cloud TTS v1 REST client authenticating with X-Goog-Api-Key without printing/storing the key."""

    def __init__(self, api_key: str):
        if not api_key or not api_key.strip():
            raise ValueError("GOOGLE_CLOUD_TTS_API_KEY is empty")
        self._api_key = api_key.strip()

    def list_ar_voices(self) -> List[dict]:
        req = urllib.request.Request(
            "https://texttospeech.googleapis.com/v1/voices?languageCode=ar-XA",
            headers={"X-Goog-Api-Key": self._api_key},
            method="GET",
        )
        try:
            with urllib.request.urlopen(req, timeout=15) as resp:
                data = json.loads(resp.read().decode("utf-8"))
                return data.get("voices", [])
        except urllib.error.HTTPError as e:
            body = e.read().decode("utf-8", errors="ignore")[:400]
            raise RuntimeError(f"HTTP {e.code} {e.reason}: {body}") from e

    def synthesize_speech(self, **kwargs):
        body_obj = {
            "input": kwargs["input"],
            "voice": kwargs["voice"],
            "audioConfig": kwargs["audio_config"],
        }
        payload = json.dumps(body_obj, ensure_ascii=False).encode("utf-8")
        req = urllib.request.Request(
            "https://texttospeech.googleapis.com/v1/text:synthesize",
            data=payload,
            headers={
                "Content-Type": "application/json; charset=utf-8",
                "X-Goog-Api-Key": self._api_key,
            },
            method="POST",
        )
        try:
            with urllib.request.urlopen(req, timeout=30) as resp:
                data = json.loads(resp.read().decode("utf-8"))
                raw_audio = base64.b64decode(data["audioContent"])
                return SimpleNamespace(audio_content=raw_audio)
        except urllib.error.HTTPError as e:
            err_body = e.read().decode("utf-8", errors="ignore")[:400]
            raise RuntimeError(f"HTTP {e.code} {e.reason}: {err_body}") from e


def resolve_api_key_from_env() -> Optional[str]:
    key = os.environ.get("GOOGLE_CLOUD_TTS_API_KEY")
    if key and key.strip():
        return key.strip()
    return None


def list_live_ar_voices(auth_mode: str = "auto") -> int:
    api_key = resolve_api_key_from_env() if auth_mode in ("auto", "api_key") else None
    if api_key:
        try:
            voices = sorted(RestApiKeyTtsClient(api_key).list_ar_voices(), key=lambda v: v.get("name", ""))
        except Exception as exc:
            print(f"[ERROR] REST /v1/voices failed using GOOGLE_CLOUD_TTS_API_KEY: {exc}", file=sys.stderr)
            return 3
        print(f"Found {len(voices)} ar-XA voices via Google Cloud TTS REST (API key):")
        for v in voices:
            name = v.get("name", "")
            gender = v.get("ssmlGender", "UNKNOWN")
            hz = v.get("naturalSampleRateHertz", 0)
            family = detect_model_family(name)
            print(f"  - {name:32s} | family={family:9s} | gender={gender:7s} | hz={hz}")
        return 0

    if auth_mode == "api_key":
        print("[ERROR] GOOGLE_CLOUD_TTS_API_KEY is not set in environment.", file=sys.stderr)
        return 3

    try:
        from google.cloud import texttospeech
    except ImportError:
        print(
            "[ERROR] Neither GOOGLE_CLOUD_TTS_API_KEY nor google-cloud-texttospeech ADC SDK is available.",
            file=sys.stderr,
        )
        return 2

    try:
        client = texttospeech.TextToSpeechClient()
        resp = client.list_voices(language_code="ar-XA")
    except Exception as exc:
        print(f"[ERROR] Could not query Google Cloud Text-to-Speech voices via ADC: {exc}", file=sys.stderr)
        return 3

    voices = sorted(resp.voices, key=lambda v: v.name)
    print(f"Found {len(voices)} ar-XA voices from Google Cloud TTS (ADC):")
    for v in voices:
        gender = texttospeech.SsmlVoiceGender(v.ssml_gender).name
        family = detect_model_family(v.name)
        print(f"  - {v.name:32s} | family={family:9s} | gender={gender:7s} | hz={v.natural_sample_rate_hertz}")
    return 0


def filter_target_rows(
    rows: List[Dict[str, str]],
    priority_filter: str,
    pilot_mode: bool,
    only_ids: Optional[List[str]],
) -> List[Dict[str, str]]:
    speech_rows = [r for r in rows if r.get("category") not in ("SFX", "MUSIC")]
    if only_ids:
        wanted = set(only_ids)
        return [r for r in speech_rows if r["audio_id"] in wanted]
    if pilot_mode:
        by_id = {r["audio_id"]: r for r in speech_rows}
        selected = [by_id[cid] for cid in PILOT_CLIP_IDS if cid in by_id]
        return selected
    if priority_filter and priority_filter != "ALL":
        return [r for r in speech_rows if r.get("priority") == priority_filter]
    return speech_rows


def build_tts_client(auth_mode: str = "auto"):
    api_key = resolve_api_key_from_env() if auth_mode in ("auto", "api_key") else None
    if api_key:
        return RestApiKeyTtsClient(api_key), _RestTtsNamespace
    if auth_mode == "api_key":
        raise RuntimeError("GOOGLE_CLOUD_TTS_API_KEY is not set in environment.")
    from google.cloud import texttospeech
    return texttospeech.TextToSpeechClient(), texttospeech


def synthesize_batch(
    target_rows: List[Dict[str, str]],
    output_dir: pathlib.Path,
    voice_name: str,
    use_character_voices: bool,
    zaid_voice: str,
    sarah_voice: str,
    robo_voice: str,
    use_ssml: bool,
    force: bool,
    dry_run: bool,
    max_chars_cap: Optional[int],
    allow_paid_exceed: bool,
    max_retries: int,
    ledger_path: pathlib.Path,
    state_path: pathlib.Path,
    review_list_path: pathlib.Path,
    tts_client_factory=build_tts_client,
) -> int:
    output_dir.mkdir(parents=True, exist_ok=True)
    ledger = load_json_dict(
        ledger_path,
        {
            "schema_version": 1,
            "consumed_chars_by_family": {"chirp3_hd": 0, "wavenet": 0, "standard": 0},
            "requests_made": 0,
            "retries_made": 0,
            "failures": 0,
        },
    )
    state = load_json_dict(state_path, {"schema_version": 1, "clips": {}})
    review_items = load_json_dict(review_list_path, {"schema_version": 1, "clips_requiring_human_review": {}})

    consumed_by_family: Dict[str, int] = ledger.setdefault("consumed_chars_by_family", {})
    for fam in ("chirp3_hd", "wavenet", "standard"):
        consumed_by_family.setdefault(fam, 0)

    to_generate: List[Tuple[Dict[str, str], str, str, bool, int, pathlib.Path]] = []
    skipped_valid = 0
    invalid_ids = []
    planned_by_family: Dict[str, int] = {"chirp3_hd": 0, "wavenet": 0, "standard": 0}

    for row in target_rows:
        audio_id = row["audio_id"].strip()
        stem = pathlib.Path(row["file_name"]).stem
        if not RAW_STEM_RE.match(stem):
            invalid_ids.append(audio_id)
            continue
        dst_ogg = output_dir / f"{stem}.ogg"
        if not force and dst_ogg.exists():
            ok, dur_ms, max_vol, _ = probe_audio_quality(dst_ogg)
            if ok:
                skipped_valid += 1
                continue

        chosen_voice = select_voice_for_row(
            row=row,
            primary_voice=voice_name,
            use_character_voices=use_character_voices,
            zaid_voice=zaid_voice,
            sarah_voice=sarah_voice,
            robo_voice=robo_voice,
        )
        payload, is_ssml, char_count = prepare_tts_payload(row, chosen_voice, use_ssml=use_ssml)
        fam = detect_model_family(chosen_voice)
        planned_by_family[fam] = planned_by_family.get(fam, 0) + char_count
        to_generate.append((row, chosen_voice, payload, is_ssml, char_count, dst_ogg))

    if invalid_ids:
        print(f"[ERROR] Invalid Android raw filename stems in manifest: {invalid_ids[:10]}", file=sys.stderr)
        return 2

    total_planned_chars = sum(planned_by_family.values())
    total_used_all = sum(int(v) for v in consumed_by_family.values())
    global_cap = max_chars_cap if max_chars_cap is not None else DEFAULT_GLOBAL_MAX_CHARS
    print("=== Huroofi Google Cloud TTS Production Plan ===")
    print(f"Target rows selected  : {len(target_rows)}")
    print(f"Skipped (valid cache) : {skipped_valid}")
    print(f"Clips to synthesize   : {len(to_generate)}")
    print(f"Total planned chars   : {total_planned_chars} (global ledger={total_used_all}, global_cap={global_cap})")

    if not allow_paid_exceed and (total_used_all + total_planned_chars > global_cap):
        print(
            f"[BUDGET BLOCK] Combined chars ({total_used_all} + {total_planned_chars}) exceeds global cap {global_cap}. Refusing to send API calls.",
            file=sys.stderr,
        )
        return 4

    for fam, planned in planned_by_family.items():
        if planned == 0:
            continue
        used = int(consumed_by_family.get(fam, 0))
        cap = min(global_cap, DEFAULT_SAFE_MAX_CHARS[fam]) if max_chars_cap is None else max_chars_cap
        free_tier = FREE_TIER_CHARS_PER_MONTH[fam]
        worst_case = total_used_all + planned * (1 + max(0, max_retries))
        est_usd = estimate_cost_usd(planned, fam, used)
        print(
            f"  Model {fam:9s}: planned={planned}, ledger_used={used}, "
            f"safe_cap={cap}, free_tier={free_tier}/mo, est_cost=${est_usd:.4f} (0 NOK)"
        )
        if not allow_paid_exceed and (used + planned > free_tier or total_used_all + planned > cap):
            print(
                f"[BUDGET BLOCK] Planned {planned} chars + used {used} exceeds cap {cap} / free tier {free_tier} for {fam}. Refusing to send API calls.",
                file=sys.stderr,
            )
            return 4
        if not allow_paid_exceed and worst_case > cap:
            print(
                f"[BUDGET BLOCK] Worst-case retry budget ({worst_case} chars) exceeds global safety cap ({cap}).",
                file=sys.stderr,
            )
            return 4

    if dry_run:
        print("[DRY RUN] Zero Google Cloud TTS API requests sent.")
        return 0

    if not to_generate:
        print("All selected clips already exist and pass audio quality checks.")
        return 0

    try:
        client, tts_mod = tts_client_factory()
    except ImportError:
        print("[ERROR] google-cloud-texttospeech is not installed and GOOGLE_CLOUD_TTS_API_KEY is not set.", file=sys.stderr)
        return 2
    except Exception as exc:
        print(f"[ERROR] Failed initializing Google Cloud TTS client (check GOOGLE_CLOUD_TTS_API_KEY / ADC): {exc}", file=sys.stderr)
        return 3

    generated_ok = 0
    for idx, (row, chosen_voice, payload, is_ssml, char_count, dst_ogg) in enumerate(to_generate, start=1):
        audio_id = row["audio_id"]
        fam = detect_model_family(chosen_voice)
        cap = min(global_cap, DEFAULT_SAFE_MAX_CHARS[fam]) if max_chars_cap is None else max_chars_cap
        used_now = int(consumed_by_family.get(fam, 0))
        used_all_now = sum(int(v) for v in consumed_by_family.values())
        if not allow_paid_exceed and (used_all_now + char_count > cap or used_now + char_count > FREE_TIER_CHARS_PER_MONTH[fam]):
            print(f"[BUDGET STOP] Stopping at clip {idx}/{len(to_generate)} ({audio_id}) before exceeding cap.", file=sys.stderr)
            save_json_dict(ledger_path, ledger)
            save_json_dict(state_path, state)
            return 4

        speed_code = row.get("reading_speed", "MODERATE_CLEAR")
        speaking_rate = 0.84 if speed_code == "SLOW_CHILD" else (0.92 if speed_code == "MODERATE_CLEAR" else 1.0)
        synth_input = tts_mod.SynthesisInput(ssml=payload) if is_ssml else tts_mod.SynthesisInput(text=payload)
        voice_params = tts_mod.VoiceSelectionParams(
            language_code=voice_language_code(chosen_voice),
            name=chosen_voice,
        )
        audio_cfg_kwargs = {
            "audio_encoding": tts_mod.AudioEncoding.LINEAR16,
            "sample_rate_hertz": 24000,
            "volume_gain_db": TTS_SOURCE_VOLUME_GAIN_DB,
        }
        # Only set speaking_rate if not already controlled inside SSML
        if not is_ssml:
            audio_cfg_kwargs["speaking_rate"] = speaking_rate
        audio_config = tts_mod.AudioConfig(**audio_cfg_kwargs)

        response = None
        last_err: Optional[Exception] = None
        for attempt in range(max_retries + 1):
            # Recheck remaining global & per-family budget right before each attempt (including retries)
            used_before_call = int(consumed_by_family.get(fam, 0))
            used_all_before_call = sum(int(v) for v in consumed_by_family.values())
            if not allow_paid_exceed and (
                used_all_before_call + char_count > global_cap
                or used_before_call + char_count > cap
                or used_before_call + char_count > FREE_TIER_CHARS_PER_MONTH[fam]
            ):
                print(f"[BUDGET STOP] Retry budget guard triggered on {audio_id}.", file=sys.stderr)
                save_json_dict(ledger_path, ledger)
                save_json_dict(state_path, state)
                return 4

            consumed_by_family[fam] = used_before_call + char_count
            ledger["requests_made"] = int(ledger.get("requests_made", 0)) + 1
            if attempt > 0:
                ledger["retries_made"] = int(ledger.get("retries_made", 0)) + 1

            try:
                response = client.synthesize_speech(
                    input=synth_input,
                    voice=voice_params,
                    audio_config=audio_config,
                )
                break
            except Exception as exc:
                last_err = exc
                err_str = str(exc)
                # Immediate abort on auth/permission/billing/invalid argument errors (do NOT waste retries)
                if any(tok in err_str for tok in ("401", "403", "PERMISSION_DENIED", "UNAUTHENTICATED", "INVALID_ARGUMENT", "Billing")):
                    ledger["failures"] = int(ledger.get("failures", 0)) + 1
                    save_json_dict(ledger_path, ledger)
                    save_json_dict(state_path, state)
                    print(f"[API FATAL] {audio_id}: {exc}", file=sys.stderr)
                    return 3
                if attempt < max_retries:
                    time.sleep(1.5 * (attempt + 1))

        if response is None:
            ledger["failures"] = int(ledger.get("failures", 0)) + 1
            state["clips"][audio_id] = {
                "status": "FAILED",
                "error": str(last_err),
                "voice_name": chosen_voice,
                "chars_billed": char_count,
            }
            save_json_dict(ledger_path, ledger)
            save_json_dict(state_path, state)
            print(f"[FAILED] {audio_id} after {max_retries + 1} attempts: {last_err}", file=sys.stderr)
            continue

        with tempfile.TemporaryDirectory() as tmpdir:
            wav_path = pathlib.Path(tmpdir) / f"{audio_id}.wav"
            wav_path.write_bytes(response.audio_content)
            raw_clip = analyze_raw_source_clipping(wav_path)
            if not raw_clip["ok"]:
                state["clips"][audio_id] = {
                    "status": "FAILED_RAW_SOURCE_CLIPPING",
                    "error": raw_clip["reason"],
                    "voice_name": chosen_voice,
                    "chars_billed": char_count,
                    "raw_source": raw_clip,
                }
                review_items["clips_requiring_human_review"][audio_id] = {
                    "category": row.get("category"),
                    "arabic_script_tashkeel": row.get("arabic_script_tashkeel"),
                    "reason": f"Raw TTS source clipping: {raw_clip['reason']}",
                }
                save_json_dict(ledger_path, ledger)
                save_json_dict(state_path, state)
                save_json_dict(review_list_path, review_items)
                print(f"[RAW CLIPPING REJECT] {audio_id}: {raw_clip['reason']}", file=sys.stderr)
                continue
            apply_peak_headroom(wav_path)
            raw_ok, raw_dur, raw_vol, raw_msg = probe_audio_quality(wav_path)
            if not raw_ok:
                state["clips"][audio_id] = {
                    "status": "FAILED_QUALITY_RAW",
                    "error": raw_msg,
                    "voice_name": chosen_voice,
                    "chars_billed": char_count,
                }
                review_items["clips_requiring_human_review"][audio_id] = {
                    "category": row.get("category"),
                    "arabic_script_tashkeel": row.get("arabic_script_tashkeel"),
                    "reason": f"Raw TTS failed quality gate: {raw_msg}",
                }
                save_json_dict(ledger_path, ledger)
                save_json_dict(state_path, state)
                save_json_dict(review_list_path, review_items)
                print(f"[QUALITY REJECT] {audio_id}: {raw_msg}", file=sys.stderr)
                continue

            convert_wav_to_huroofi_ogg(wav_path, dst_ogg)

        ok_out, out_dur_ms, out_vol, out_msg = probe_audio_quality(dst_ogg)
        if not ok_out:
            dst_ogg.unlink(missing_ok=True)
            state["clips"][audio_id] = {
                "status": "FAILED_QUALITY_OGG",
                "error": out_msg,
                "voice_name": chosen_voice,
                "chars_billed": char_count,
            }
            save_json_dict(ledger_path, ledger)
            save_json_dict(state_path, state)
            print(f"[OGG QUALITY REJECT] {audio_id}: {out_msg}", file=sys.stderr)
            continue

        needs_review = row.get("category") in HUMAN_REVIEW_PRIORITY_CATEGORIES or out_dur_ms < 220
        if needs_review:
            review_items["clips_requiring_human_review"][audio_id] = {
                "category": row.get("category"),
                "priority": row.get("priority"),
                "arabic_script_tashkeel": row.get("arabic_script_tashkeel"),
                "voice_name": chosen_voice,
                "duration_ms": out_dur_ms,
                "reason": "Phonetic contrast / short duration requires linguistic listening sign-off before scoring.",
            }

        state["clips"][audio_id] = {
            "status": "GENERATED_OK",
            "file_name": dst_ogg.name,
            "recording_source": "GOOGLE_CLOUD_TTS_UNREVIEWED",
            "voice_name": chosen_voice,
            "chars_billed": char_count,
            "duration_ms": out_dur_ms,
            "max_volume_db": out_vol,
            "raw_source": raw_clip,
        }
        generated_ok += 1
        if idx % 20 == 0 or idx == len(to_generate):
            save_json_dict(ledger_path, ledger)
            save_json_dict(state_path, state)
            save_json_dict(review_list_path, review_items)
            print(f"[{idx}/{len(to_generate)}] {audio_id} -> {dst_ogg.name} ({out_dur_ms} ms, {out_vol} dB)")

    save_json_dict(ledger_path, ledger)
    save_json_dict(state_path, state)
    save_json_dict(review_list_path, review_items)
    print(f"Done: generated={generated_ok}, skipped_existing={skipped_valid}, ledger_total={ledger['consumed_chars_by_family']}")
    return 0


def parse_args(argv: Optional[List[str]] = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Huroofi Google Cloud TTS Offline Audio Generator")
    parser.add_argument("--manifest", type=pathlib.Path, default=pathlib.Path("audio_production/huroofi_audio_manifest.csv"))
    parser.add_argument("--output-dir", type=pathlib.Path, default=pathlib.Path("audio_production/generated"))
    parser.add_argument("--pilot-dir", type=pathlib.Path, default=pathlib.Path("audio_production/pilot"))
    parser.add_argument("--ledger", type=pathlib.Path, default=pathlib.Path("audio_production/google_tts_usage_ledger.json"))
    parser.add_argument("--state-file", type=pathlib.Path, default=pathlib.Path("audio_production/generation_state.json"))
    parser.add_argument("--review-list", type=pathlib.Path, default=pathlib.Path("audio_production/human_review_needed.json"))

    parser.add_argument("--list-voices", action="store_true", help="List available ar-XA voices live from Google Cloud TTS")
    parser.add_argument("--auth", choices=["auto", "api_key", "adc"], default="auto", help="Auth mode: auto (GOOGLE_CLOUD_TTS_API_KEY or ADC), api_key, or adc")
    parser.add_argument("--dry-run", action="store_true", help="Count characters & estimate free-tier impact without calling API")
    parser.add_argument("--pilot", action="store_true", help="Generate the 29-clip Arabic phonetic pilot batch")
    parser.add_argument("--pilot-compare", action="store_true", help="Generate pilot batch using both Chirp 3 HD and WaveNet into subfolders for side-by-side listening")
    parser.add_argument("--pilot-chirp3-voices", action="store_true", help="Generate the 29-clip pilot across Aoede, Leda, Sulafat, and Achird for voice selection")
    parser.add_argument("--priority", choices=["P0", "P1", "P2", "ALL"], default="P0", help="Target priority tier (default P0)")
    parser.add_argument("--audio-id", action="append", default=None, help="Specific audio_id(s) to generate")

    parser.add_argument("--voice", type=str, default=DEFAULT_CHIRP3_FEMALE_PRIMARY, help="Primary Google Cloud TTS voice name")
    parser.add_argument("--compare-wavenet-voice", type=str, default=DEFAULT_WAVENET_FEMALE, help="WaveNet voice used for --pilot-compare")
    parser.add_argument("--character-voices", action="store_true", help="Use distinct voices for Zaid, Sarah, and Robo")
    parser.add_argument("--zaid-voice", type=str, default=DEFAULT_CHIRP3_MALE)
    parser.add_argument("--sarah-voice", type=str, default=DEFAULT_CHIRP3_FEMALE_ALT)
    parser.add_argument("--robo-voice", type=str, default=DEFAULT_WAVENET_MALE)
    parser.add_argument("--use-ssml", action="store_true", help="Enable SSML breaks/prosody (applied for WaveNet/Standard models only)")

    parser.add_argument("--max-chars", type=int, default=None, help="Strict global character ceiling (defaults to 100000 chars / $0 free tier)")
    parser.add_argument("--allow-paid-exceed", action="store_true", help="Override $0.00 / 0 NOK free-tier safeguard (disabled by default)")
    parser.add_argument("--max-retries", type=int, default=2, help="Bounded API retries per clip (counted inside budget)")
    parser.add_argument("--force", action="store_true", help="Regenerate even if valid .ogg exists in output directory")
    return parser.parse_args(argv)


def main(argv: Optional[List[str]] = None) -> int:
    args = parse_args(argv)
    if args.list_voices:
        return list_live_ar_voices(auth_mode=args.auth)

    rows = load_manifest_rows(args.manifest)
    client_factory = lambda: build_tts_client(auth_mode=args.auth)

    if args.pilot_chirp3_voices:
        pilot_rows = filter_target_rows(rows, "ALL", pilot_mode=True, only_ids=args.audio_id)
        per_voice_chars = sum(prepare_tts_payload(r, PILOT_CHIRP3_VOICES[0], use_ssml=False)[2] for r in pilot_rows)
        combined_chars = per_voice_chars * len(PILOT_CHIRP3_VOICES)
        effective_cap = args.max_chars if args.max_chars is not None else DEFAULT_GLOBAL_MAX_CHARS
        print(
            f"[PILOT 4-VOICE PLAN] voices={len(PILOT_CHIRP3_VOICES)}, clips_per_voice={len(pilot_rows)}, "
            f"chars_per_voice={per_voice_chars}, combined_chars={combined_chars}, global_cap={effective_cap}"
        )
        for v_name in PILOT_CHIRP3_VOICES:
            slug = v_name.split("-")[-1].lower()
            rc = synthesize_batch(
                target_rows=pilot_rows,
                output_dir=args.pilot_dir / f"chirp3_{slug}",
                voice_name=v_name,
                use_character_voices=False,
                zaid_voice=args.zaid_voice,
                sarah_voice=args.sarah_voice,
                robo_voice=args.robo_voice,
                use_ssml=False,
                force=args.force,
                dry_run=args.dry_run,
                max_chars_cap=args.max_chars,
                allow_paid_exceed=args.allow_paid_exceed,
                max_retries=args.max_retries,
                ledger_path=args.ledger,
                state_path=args.pilot_dir / f"chirp3_{slug}_state.json",
                review_list_path=args.review_list,
                tts_client_factory=client_factory,
            )
            if rc != 0:
                return rc
        return 0

    if args.pilot_compare:
        pilot_rows = filter_target_rows(rows, "ALL", pilot_mode=True, only_ids=args.audio_id)
        rc1 = synthesize_batch(
            target_rows=pilot_rows,
            output_dir=args.pilot_dir / "chirp3_hd",
            voice_name=args.voice,
            use_character_voices=False,
            zaid_voice=args.zaid_voice,
            sarah_voice=args.sarah_voice,
            robo_voice=args.robo_voice,
            use_ssml=False,
            force=args.force,
            dry_run=args.dry_run,
            max_chars_cap=args.max_chars,
            allow_paid_exceed=args.allow_paid_exceed,
            max_retries=args.max_retries,
            ledger_path=args.ledger,
            state_path=args.pilot_dir / "chirp3_hd_state.json",
            review_list_path=args.review_list,
            tts_client_factory=client_factory,
        )
        if rc1 != 0:
            return rc1
        return synthesize_batch(
            target_rows=pilot_rows,
            output_dir=args.pilot_dir / "wavenet",
            voice_name=args.compare_wavenet_voice,
            use_character_voices=False,
            zaid_voice=args.zaid_voice,
            sarah_voice=args.sarah_voice,
            robo_voice=args.robo_voice,
            use_ssml=True,
            force=args.force,
            dry_run=args.dry_run,
            max_chars_cap=args.max_chars,
            allow_paid_exceed=args.allow_paid_exceed,
            max_retries=args.max_retries,
            ledger_path=args.ledger,
            state_path=args.pilot_dir / "wavenet_state.json",
            review_list_path=args.review_list,
            tts_client_factory=client_factory,
        )

    target_rows = filter_target_rows(
        rows=rows,
        priority_filter=args.priority,
        pilot_mode=args.pilot,
        only_ids=args.audio_id,
    )
    out_dir = (args.pilot_dir / "single_voice") if args.pilot else args.output_dir
    return synthesize_batch(
        target_rows=target_rows,
        output_dir=out_dir,
        voice_name=args.voice,
        use_character_voices=args.character_voices,
        zaid_voice=args.zaid_voice,
        sarah_voice=args.sarah_voice,
        robo_voice=args.robo_voice,
        use_ssml=args.use_ssml,
        force=args.force,
        dry_run=args.dry_run,
        max_chars_cap=args.max_chars,
        allow_paid_exceed=args.allow_paid_exceed,
        max_retries=args.max_retries,
        ledger_path=args.ledger,
        state_path=args.state_file,
        review_list_path=args.review_list,
        tts_client_factory=client_factory,
    )


if __name__ == "__main__":
    raise SystemExit(main())
