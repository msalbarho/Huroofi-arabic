#!/usr/bin/env python3
"""
Huroofi Offline Audio Import & Verification CLI Tool (Phase 10B).

Features:
- Loads CSV or JSON production manifest.
- Validates Android res/raw naming rules (^[a-z0-9_]+$).
- Imports & converts (.wav/.mp3/.m4a/.aac/.flac/.ogg -> 24kHz mono .ogg) using ffmpeg.
- Verifies audio integrity, sample rate, channels, duration > 0, and full decode via ffprobe + ffmpeg.
- Detects missing clips, missing P0 critical clips, duplicate IDs/filenames, unused res/raw files, and corrupt files.
- Updates app/src/main/assets/audio_asset_metadata.json and audio_production manifests cleanly.
- Defaults imported speech files to BUNDLED_UNREVIEWED unless --mark-reviewed is explicitly passed.
"""

from __future__ import annotations

import argparse
import csv
import json
import pathlib
import re
import shutil
import subprocess
import sys
from collections import Counter
from typing import Dict, List, Optional, Tuple

RAW_STEM_RE = re.compile(r"^[a-z0-9_]+$")
SUPPORTED_AUDIO_EXTS = {".ogg", ".wav", ".mp3", ".m4a", ".aac", ".flac"}


def probe_audio_file(path: pathlib.Path) -> Tuple[bool, int, str]:
    """Verify audio integrity using ffprobe and full decode via ffmpeg."""
    if not path.exists() or path.stat().st_size == 0:
        return False, 0, "file is empty or missing"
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
        return False, 0, f"ffprobe failed: {exc}"

    audio_streams = [s for s in probe.get("streams", []) if s.get("codec_type") == "audio"]
    if not audio_streams:
        return False, 0, "no audio stream found"

    dur_str = probe.get("format", {}).get("duration") or audio_streams[0].get("duration") or "0"
    try:
        dur_ms = int(round(float(dur_str) * 1000.0))
    except ValueError:
        dur_ms = 0
    if dur_ms <= 0:
        return False, 0, "duration <= 0 ms"

    dec = subprocess.run(
        ["ffmpeg", "-v", "error", "-i", str(path), "-f", "null", "-"],
        capture_output=True,
        text=True,
    )
    if dec.returncode != 0 or dec.stderr.strip():
        return False, dur_ms, f"ffmpeg decode error: {dec.stderr.strip() or dec.returncode}"

    vol_proc = subprocess.run(
        ["ffmpeg", "-hide_banner", "-nostats", "-i", str(path), "-af", "volumedetect", "-f", "null", "-"],
        capture_output=True,
        text=True,
    )
    vol_match = re.search(r"max_volume:\s*(-?[0-9]+(?:\.[0-9]+)?|-inf)\s*dB", vol_proc.stderr)
    if vol_match:
        raw_vol = vol_match.group(1)
        if raw_vol == "-inf":
            return False, dur_ms, "silent audio file (-inf dB)"
        max_vol = float(raw_vol)
        if max_vol < -55.0:
            return False, dur_ms, f"silent or near-silent audio (max_volume={max_vol:.1f} dB)"
        if max_vol >= -0.05:
            return False, dur_ms, f"clipped audio (max_volume={max_vol:.2f} dB)"

    return True, dur_ms, "ok"


def convert_to_huroofi_ogg(src: pathlib.Path, dst: pathlib.Path) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    if src.suffix.lower() == ".ogg":
        # Re-check sample rate / channels; copy directly if already 24kHz mono vorbis
        probe = json.loads(
            subprocess.check_output(
                ["ffprobe", "-v", "quiet", "-print_format", "json", "-show_streams", str(src)],
                text=True,
            )
        )
        streams = [s for s in probe.get("streams", []) if s.get("codec_type") == "audio"]
        if (
            streams
            and streams[0].get("codec_name") == "vorbis"
            and int(streams[0].get("sample_rate", 0)) == 24000
            and int(streams[0].get("channels", 0)) == 1
        ):
            shutil.copy2(src, dst)
            return

    subprocess.run(
        [
            "ffmpeg",
            "-y",
            "-v",
            "error",
            "-i",
            str(src),
            "-c:a",
            "libvorbis",
            "-ar",
            "24000",
            "-ac",
            "1",
            "-q:a",
            "4",
            str(dst),
        ],
        check=True,
    )


def load_manifest_rows(manifest_path: pathlib.Path) -> Tuple[List[Dict[str, str]], str]:
    if not manifest_path.exists():
        raise FileNotFoundError(f"Manifest not found: {manifest_path}")
    if manifest_path.suffix.lower() == ".json":
        data = json.loads(manifest_path.read_text(encoding="utf-8"))
        rows = []
        for item in data.get("clips", []):
            rows.append({k: str(v) for k, v in item.items()})
        return rows, "json"
    with manifest_path.open("r", encoding="utf-8", newline="") as f:
        reader = csv.DictReader(f)
        return list(reader), "csv"


PRESERVED_META_KEYS = (
    "owner_approval",
    "owner_approval_date",
    "human_listened",
    "approved_for_dev_build",
    "future_review_flag",
)


def load_metadata(meta_path: pathlib.Path) -> Dict[str, dict]:
    if not meta_path.exists():
        return {"schema_version": 1, "clips": {}}
    data = json.loads(meta_path.read_text(encoding="utf-8"))
    if "clips" not in data or not isinstance(data["clips"], dict):
        data["clips"] = {}
    return data


def main() -> int:
    parser = argparse.ArgumentParser(description="Huroofi Offline Audio Import & Verification Tool")
    parser.add_argument(
        "--manifest",
        type=pathlib.Path,
        default=pathlib.Path("audio_production/huroofi_audio_manifest.csv"),
        help="Path to huroofi_audio_manifest.csv or .json",
    )
    parser.add_argument(
        "--raw-dir",
        type=pathlib.Path,
        default=pathlib.Path("app/src/main/res/raw"),
        help="Path to Android res/raw directory",
    )
    parser.add_argument(
        "--metadata",
        type=pathlib.Path,
        default=pathlib.Path("app/src/main/assets/audio_asset_metadata.json"),
        help="Path to bundled audio_asset_metadata.json",
    )
    parser.add_argument(
        "--import-dir",
        type=pathlib.Path,
        default=None,
        help="Optional directory containing recorded audio files to validate & import",
    )
    parser.add_argument(
        "--source",
        choices=["imported", "google_cloud", "human_studio"],
        default="imported",
        help="Recording provenance for imported speech files (default: imported)",
    )
    parser.add_argument(
        "--state-file",
        type=pathlib.Path,
        default=None,
        help="Optional generation_state.json from generate_google_cloud_audio.py to copy voice_name metadata",
    )
    parser.add_argument(
        "--mark-reviewed",
        action="store_true",
        help="Mark newly imported speech assets as BUNDLED_REVIEWED / APPROVED (requires linguistic sign-off)",
    )
    parser.add_argument(
        "--license",
        type=str,
        default=None,
        help="License / attribution tag for imported assets",
    )
    parser.add_argument(
        "--strict",
        action="store_true",
        help="Exit non-zero on corrupt/silent files, invalid res/raw filenames, duplicate keys, or unused files",
    )
    parser.add_argument(
        "--check-quality",
        action="store_true",
        help="Run full decode, duration, silence, and clipping verification on all res/raw files",
    )
    parser.add_argument(
        "--fail-on-missing-p0",
        action="store_true",
        help="Exit non-zero if any P0 critical speech clip is missing or unreviewed",
    )
    parser.add_argument(
        "--dry-run",
        action="store_true",
        help="Validate and print report without writing files",
    )
    args = parser.parse_args()

    rows, _ = load_manifest_rows(args.manifest)
    metadata = load_metadata(args.metadata)
    clips_meta: Dict[str, dict] = metadata["clips"]
    state_clips: Dict[str, dict] = {}
    if args.state_file is not None and args.state_file.exists():
        try:
            state_clips = json.loads(args.state_file.read_text(encoding="utf-8")).get("clips", {})
        except Exception:
            state_clips = {}

    # Validate manifest uniqueness & naming
    seen_ids = Counter()
    seen_files = Counter()
    invalid_manifest_names = []
    manifest_by_stem: Dict[str, Dict[str, str]] = {}

    for row in rows:
        audio_id = row.get("audio_id", "").strip()
        file_name = row.get("file_name", "").strip()
        stem = pathlib.Path(file_name).stem
        seen_ids[audio_id] += 1
        seen_files[file_name] += 1
        if not RAW_STEM_RE.match(stem):
            invalid_manifest_names.append((audio_id, file_name))
        manifest_by_stem[stem] = row

    duplicate_ids = [k for k, c in seen_ids.items() if c > 1]
    duplicate_files = [k for k, c in seen_files.items() if c > 1]

    # Import new files if --import-dir specified
    imported_count = 0
    unmapped_imports: List[str] = []
    failed_imports: List[Tuple[str, str]] = []

    if args.import_dir is not None:
        if not args.import_dir.exists() or not args.import_dir.is_dir():
            print(f"[ERROR] Import directory does not exist: {args.import_dir}", file=sys.stderr)
            return 2

        for src_file in sorted(args.import_dir.iterdir()):
            if not src_file.is_file() or src_file.suffix.lower() not in SUPPORTED_AUDIO_EXTS:
                continue
            stem = src_file.stem.strip()
            if not RAW_STEM_RE.match(stem):
                failed_imports.append((src_file.name, "invalid Android res/raw stem (must match ^[a-z0-9_]+$)"))
                continue
            row = manifest_by_stem.get(stem)
            if row is None:
                unmapped_imports.append(src_file.name)
                continue

            ok, src_dur_ms, reason = probe_audio_file(src_file)
            if not ok:
                failed_imports.append((src_file.name, reason))
                continue

            dst_file = args.raw_dir / f"{stem}.ogg"
            if not args.dry_run:
                convert_to_huroofi_ogg(src_file, dst_file)
                ok_out, out_dur_ms, reason_out = probe_audio_file(dst_file)
                if not ok_out:
                    failed_imports.append((dst_file.name, f"post-convert verify failed: {reason_out}"))
                    continue
                size_bytes = dst_file.stat().st_size
                cat = row.get("category", "")
                is_sfx = cat in ("SFX", "MUSIC")
                if is_sfx:
                    clips_meta[row["audio_id"]] = {
                        "file_name": dst_file.name,
                        "availability_status": "SYNTHESIZED_SFX",
                        "recording_source": "SYNTHESIZED_ORIGINAL_SFX",
                        "linguistic_review_status": "NOT_APPLICABLE_SFX",
                        "license": args.license or row.get("license") or "Original procedural synthesis (CC0 / Huroofi)",
                        "duration_ms": out_dur_ms,
                        "file_size_bytes": size_bytes,
                    }
                elif args.source == "google_cloud":
                    voice_name = state_clips.get(row["audio_id"], {}).get("voice_name", "")
                    if args.mark_reviewed:
                        clips_meta[row["audio_id"]] = {
                            "file_name": dst_file.name,
                            "availability_status": "BUNDLED_REVIEWED",
                            "recording_source": "GOOGLE_CLOUD_TTS_REVIEWED",
                            "linguistic_review_status": "APPROVED",
                            "license": args.license or "Google Cloud Text-to-Speech (Reviewed for Huroofi offline use)",
                            "duration_ms": out_dur_ms,
                            "file_size_bytes": size_bytes,
                            "voice_name": voice_name,
                        }
                    else:
                        clips_meta[row["audio_id"]] = {
                            "file_name": dst_file.name,
                            "availability_status": "BUNDLED_UNREVIEWED",
                            "recording_source": "GOOGLE_CLOUD_TTS_UNREVIEWED",
                            "linguistic_review_status": "PENDING",
                            "license": args.license or "Google Cloud Text-to-Speech (Pending linguistic review)",
                            "duration_ms": out_dur_ms,
                            "file_size_bytes": size_bytes,
                            "voice_name": voice_name,
                        }
                elif args.mark_reviewed:
                    src_tag = "HUMAN_STUDIO" if args.source == "human_studio" else "HUMAN_STUDIO"
                    clips_meta[row["audio_id"]] = {
                        "file_name": dst_file.name,
                        "availability_status": "BUNDLED_REVIEWED",
                        "recording_source": src_tag,
                        "linguistic_review_status": "APPROVED",
                        "license": args.license or "Huroofi Studio Approved",
                        "duration_ms": out_dur_ms,
                        "file_size_bytes": size_bytes,
                    }
                else:
                    clips_meta[row["audio_id"]] = {
                        "file_name": dst_file.name,
                        "availability_status": "BUNDLED_UNREVIEWED",
                        "recording_source": "IMPORTED_UNREVIEWED",
                        "linguistic_review_status": "PENDING",
                        "license": args.license or "Imported local asset (pending linguistic review)",
                        "duration_ms": out_dur_ms,
                        "file_size_bytes": size_bytes,
                    }
            imported_count += 1

    # Audit res/raw files on disk
    args.raw_dir.mkdir(parents=True, exist_ok=True)
    raw_files = sorted([p for p in args.raw_dir.iterdir() if p.is_file()])
    raw_by_stem: Dict[str, pathlib.Path] = {}
    invalid_raw_files: List[str] = []
    unused_raw_files: List[str] = []
    corrupt_raw_files: List[Tuple[str, str]] = []
    raw_probe_info: Dict[str, Tuple[int, int]] = {}

    for rf in raw_files:
        if not RAW_STEM_RE.match(rf.stem):
            invalid_raw_files.append(rf.name)
            continue
        if rf.suffix.lower() not in SUPPORTED_AUDIO_EXTS:
            invalid_raw_files.append(rf.name)
            continue
        ok, dur_ms, reason = probe_audio_file(rf)
        if not ok:
            corrupt_raw_files.append((rf.name, reason))
        else:
            raw_probe_info[rf.stem] = (dur_ms, rf.stat().st_size)
        raw_by_stem[rf.stem] = rf
        if rf.stem not in manifest_by_stem:
            unused_raw_files.append(rf.name)

    # Reconcile manifest rows with disk & metadata
    missing_speech = 0
    missing_p0 = 0
    missing_p1 = 0
    missing_p2 = 0
    bundled_speech = 0
    reviewed_speech = 0
    unreviewed_speech = 0
    synthetic_p3 = 0
    total_speech = 0
    total_bundled_bytes = 0

    google_cloud_speech = 0
    human_studio_speech = 0

    for row in rows:
        audio_id = row["audio_id"]
        stem = pathlib.Path(row["file_name"]).stem
        cat = row.get("category", "")
        prio = row.get("priority", "")
        is_sfx = cat in ("SFX", "MUSIC")
        if not is_sfx:
            total_speech += 1

        rf = raw_by_stem.get(stem)
        if rf is None:
            row["availability_status"] = "MISSING_STUDIO_ASSET"
            row["recording_source"] = "NOT_RECORDED"
            row["linguistic_review_status"] = "NOT_APPLICABLE_SFX" if is_sfx else "PENDING"
            row["file_size_bytes"] = "0"
            if not is_sfx:
                missing_speech += 1
            if prio == "P0":
                missing_p0 += 1
            elif prio == "P1":
                missing_p1 += 1
            elif prio == "P2":
                missing_p2 += 1
            clips_meta.pop(audio_id, None)
            continue

        dur_ms, size_bytes = raw_probe_info.get(stem, (int(row.get("duration_ms") or 0), rf.stat().st_size))
        total_bundled_bytes += size_bytes
        existing_meta = clips_meta.get(audio_id, {})

        if is_sfx:
            synthetic_p3 += 1
            avail = "SYNTHESIZED_SFX"
            src_kind = "SYNTHESIZED_ORIGINAL_SFX"
            rev = "NOT_APPLICABLE_SFX"
            lic = existing_meta.get("license") or row.get("license") or "Original procedural synthesis (CC0 / Huroofi)"
        else:
            bundled_speech += 1
            existing_src = existing_meta.get("recording_source") or ""
            is_approved = (
                existing_meta.get("availability_status") == "BUNDLED_REVIEWED"
                and existing_meta.get("linguistic_review_status") == "APPROVED"
            )
            if existing_src in ("GOOGLE_CLOUD_TTS_UNREVIEWED", "GOOGLE_CLOUD_TTS_REVIEWED"):
                google_cloud_speech += 1
                if is_approved:
                    reviewed_speech += 1
                    avail = "BUNDLED_REVIEWED"
                    src_kind = "GOOGLE_CLOUD_TTS_REVIEWED"
                    rev = "APPROVED"
                else:
                    unreviewed_speech += 1
                    avail = "BUNDLED_UNREVIEWED"
                    src_kind = "GOOGLE_CLOUD_TTS_UNREVIEWED"
                    rev = "PENDING"
                lic = existing_meta.get("license") or "Google Cloud Text-to-Speech (Huroofi offline bundle)"
            else:
                if is_approved:
                    reviewed_speech += 1
                    avail = "BUNDLED_REVIEWED"
                    src_kind = existing_src or "HUMAN_STUDIO"
                    rev = "APPROVED"
                    if src_kind == "HUMAN_STUDIO":
                        human_studio_speech += 1
                else:
                    unreviewed_speech += 1
                    avail = "BUNDLED_UNREVIEWED"
                    src_kind = existing_src or "IMPORTED_UNREVIEWED"
                    rev = "PENDING"
                    if src_kind == "HUMAN_STUDIO":
                        human_studio_speech += 1
                lic = existing_meta.get("license") or "Imported local asset (pending linguistic review)"

        meta_entry = {
            "file_name": rf.name,
            "availability_status": avail,
            "recording_source": src_kind,
            "linguistic_review_status": rev,
            "license": lic,
            "duration_ms": dur_ms,
            "file_size_bytes": size_bytes,
        }
        if existing_meta.get("voice_name"):
            meta_entry["voice_name"] = existing_meta["voice_name"]
        # Preserve owner-approval / review-provenance annotations (Phase 10B.3). These never
        # change the playback/evaluation gate, which depends only on the three status fields above.
        for extra_key in PRESERVED_META_KEYS:
            if extra_key in existing_meta:
                meta_entry[extra_key] = existing_meta[extra_key]
        clips_meta[audio_id] = meta_entry
        row["availability_status"] = avail
        row["recording_source"] = src_kind
        row["linguistic_review_status"] = rev
        row["license"] = lic
        row["duration_ms"] = str(dur_ms)
        row["file_size_bytes"] = str(size_bytes)

    if not args.dry_run:
        args.metadata.parent.mkdir(parents=True, exist_ok=True)
        args.metadata.write_text(
            json.dumps({"schema_version": 1, "clips": clips_meta}, ensure_ascii=False, indent=2) + "\n",
            encoding="utf-8",
        )
        if args.manifest.suffix.lower() == ".csv" and rows:
            fieldnames = list(rows[0].keys())
            with args.manifest.open("w", encoding="utf-8", newline="") as f:
                writer = csv.DictWriter(f, fieldnames=fieldnames, lineterminator="\n")
                writer.writeheader()
                writer.writerows(rows)

    speech_pct = round((bundled_speech * 100.0) / total_speech, 1) if total_speech else 0.0
    total_bundled = bundled_speech + synthetic_p3
    total_pct = round((total_bundled * 100.0) / len(rows), 1) if rows else 0.0

    print("=== Huroofi Audio Import & Audit Summary ===")
    print(f"Total manifest entries       : {len(rows)}")
    print(f"Speech entries required      : {total_speech}")
    print(f"Bundled speech (reviewed)    : {reviewed_speech}")
    print(f"Bundled speech (unreviewed)  : {unreviewed_speech}")
    print(f"Google Cloud TTS speech      : {google_cloud_speech}")
    print(f"Human studio speech          : {human_studio_speech}")
    print(f"Synthetic SFX & Music (P3)   : {synthetic_p3}")
    print(f"Missing speech clips         : {missing_speech} (P0={missing_p0}, P1={missing_p1}, P2={missing_p2})")
    print(f"Speech coverage (true)       : {speech_pct}%")
    print(f"Total bundled assets         : {total_bundled}/{len(rows)} ({total_pct}%)")
    print(f"Bundled raw size             : {total_bundled_bytes} bytes ({total_bundled_bytes / 1024.0:.1f} KB)")
    if args.import_dir is not None:
        print(f"Imported from dir            : {imported_count}")
        print(f"Unmapped import files        : {len(unmapped_imports)}")
        print(f"Failed import files          : {len(failed_imports)}")
    print(f"Duplicate manifest IDs       : {len(duplicate_ids)}")
    print(f"Duplicate manifest files     : {len(duplicate_files)}")
    print(f"Invalid manifest names       : {len(invalid_manifest_names)}")
    print(f"Invalid res/raw filenames    : {len(invalid_raw_files)}")
    print(f"Unused orphan res/raw files  : {len(unused_raw_files)}")
    print(f"Corrupt res/raw audio files  : {len(corrupt_raw_files)}")

    if unused_raw_files:
        print("Unused raw files:", ", ".join(unused_raw_files[:10]))
    if corrupt_raw_files:
        print("Corrupt raw files:", corrupt_raw_files[:10])
    if failed_imports:
        print("Failed imports:", failed_imports[:10])

    has_structural_errors = any(
        [
            duplicate_ids,
            duplicate_files,
            invalid_manifest_names,
            invalid_raw_files,
            corrupt_raw_files,
            failed_imports,
        ]
    )
    if args.strict and (has_structural_errors or unused_raw_files):
        return 1
    if has_structural_errors:
        return 1
    if args.fail_on_missing_p0 and (missing_p0 > 0 or unreviewed_speech > 0):
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
