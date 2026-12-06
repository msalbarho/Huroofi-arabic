#!/usr/bin/env python3
"""Unit tests for Huroofi Google Cloud TTS offline generation & import tools (Phase 10B.1)."""

from __future__ import annotations

import io
import json
import pathlib
import subprocess
import sys
import tempfile
import unittest
import wave
import math
import struct
from types import SimpleNamespace

TOOLS_DIR = pathlib.Path(__file__).resolve().parent
REPO_ROOT = TOOLS_DIR.parent
sys.path.insert(0, str(TOOLS_DIR))

import generate_google_cloud_audio as gen
import audio_import_tool as imp


def make_sine_wav_bytes(freq_hz: float = 440.0, duration_sec: float = 0.35, sample_rate: int = 24000) -> bytes:
    buf = io.BytesIO()
    n_samples = int(duration_sec * sample_rate)
    with wave.open(buf, "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(sample_rate)
        frames = bytearray()
        for i in range(n_samples):
            val = int(0.35 * 32767.0 * math.sin(2.0 * math.pi * freq_hz * (i / sample_rate)))
            frames += struct.pack("<h", val)
        wf.writeframes(bytes(frames))
    return buf.getvalue()


class FakeTtsMod:
    class AudioEncoding:
        LINEAR16 = "LINEAR16"

    @staticmethod
    def SynthesisInput(**kwargs):
        return SimpleNamespace(**kwargs)

    @staticmethod
    def VoiceSelectionParams(**kwargs):
        return SimpleNamespace(**kwargs)

    @staticmethod
    def AudioConfig(**kwargs):
        return SimpleNamespace(**kwargs)


class AudioPipelineTestCase(unittest.TestCase):
    def test_manifest_counts_and_char_budget_math(self):
        manifest_path = REPO_ROOT / "audio_production" / "huroofi_audio_manifest.csv"
        rows = gen.load_manifest_rows(manifest_path)
        speech_rows = [r for r in rows if r["category"] not in ("SFX", "MUSIC")]
        self.assertEqual(1293, len(rows))
        self.assertEqual(1269, len(speech_rows))
        self.assertEqual(236, sum(1 for r in speech_rows if r["priority"] == "P0"))
        self.assertEqual(1002, sum(1 for r in speech_rows if r["priority"] == "P1"))
        self.assertEqual(31, sum(1 for r in speech_rows if r["priority"] == "P2"))

        pilot_rows = gen.filter_target_rows(rows, "ALL", pilot_mode=True, only_ids=None)
        self.assertGreaterEqual(len(pilot_rows), 20)
        self.assertEqual(0.0, gen.estimate_cost_usd(28_178, "chirp3_hd", 0))
        self.assertGreater(gen.estimate_cost_usd(100_000, "chirp3_hd", 1_000_000), 0.0)

    def test_budget_cap_blocks_before_calling_api_and_dry_run_makes_zero_calls(self):
        manifest_path = REPO_ROOT / "audio_production" / "huroofi_audio_manifest.csv"
        rows = gen.filter_target_rows(
            gen.load_manifest_rows(manifest_path), "ALL", pilot_mode=False, only_ids=["letter_alif_name", "letter_baa_name"]
        )
        call_counter = {"n": 0}

        class SpyClient:
            def synthesize_speech(self, **_kwargs):
                call_counter["n"] += 1
                return SimpleNamespace(audio_content=make_sine_wav_bytes())

        def spy_factory():
            return SpyClient(), FakeTtsMod

        with tempfile.TemporaryDirectory() as tmp:
            td = pathlib.Path(tmp)
            # Dry run -> 0 API calls
            rc_dry = gen.synthesize_batch(
                target_rows=rows,
                output_dir=td / "out",
                voice_name=gen.DEFAULT_CHIRP3_FEMALE_PRIMARY,
                use_character_voices=False,
                zaid_voice=gen.DEFAULT_CHIRP3_MALE,
                sarah_voice=gen.DEFAULT_CHIRP3_FEMALE_ALT,
                robo_voice=gen.DEFAULT_WAVENET_MALE,
                use_ssml=False,
                force=False,
                dry_run=True,
                max_chars_cap=1000,
                allow_paid_exceed=False,
                max_retries=1,
                ledger_path=td / "ledger.json",
                state_path=td / "state.json",
                review_list_path=td / "review.json",
                tts_client_factory=spy_factory,
            )
            self.assertEqual(0, rc_dry)
            self.assertEqual(0, call_counter["n"])

            # Budget cap too small -> exits with 4 and 0 API calls
            rc_block = gen.synthesize_batch(
                target_rows=rows,
                output_dir=td / "out",
                voice_name=gen.DEFAULT_CHIRP3_FEMALE_PRIMARY,
                use_character_voices=False,
                zaid_voice=gen.DEFAULT_CHIRP3_MALE,
                sarah_voice=gen.DEFAULT_CHIRP3_FEMALE_ALT,
                robo_voice=gen.DEFAULT_WAVENET_MALE,
                use_ssml=False,
                force=False,
                dry_run=False,
                max_chars_cap=5,
                allow_paid_exceed=False,
                max_retries=1,
                ledger_path=td / "ledger.json",
                state_path=td / "state.json",
                review_list_path=td / "review.json",
                tts_client_factory=spy_factory,
            )
            self.assertEqual(4, rc_block)
            self.assertEqual(0, call_counter["n"])

    def test_generate_resume_skips_valid_existing_and_counts_bounded_retries(self):
        manifest_path = REPO_ROOT / "audio_production" / "huroofi_audio_manifest.csv"
        rows = gen.filter_target_rows(
            gen.load_manifest_rows(manifest_path),
            "ALL",
            pilot_mode=False,
            only_ids=["letter_alif_name", "letter_baa_name"],
        )
        wav_bytes = make_sine_wav_bytes()
        calls = []

        class FlakyClient:
            def __init__(self, fail_baa_times: int = 0):
                self.fail_baa = fail_baa_times

            def synthesize_speech(self, **kwargs):
                txt = kwargs["input"].text
                calls.append(txt)
                if "بَاء" in txt and self.fail_baa > 0:
                    self.fail_baa -= 1
                    raise RuntimeError("503 transient unavailable")
                return SimpleNamespace(audio_content=wav_bytes)

        with tempfile.TemporaryDirectory() as tmp:
            td = pathlib.Path(tmp)
            out_dir = td / "out"
            ledger_path = td / "ledger.json"
            state_path = td / "state.json"
            review_path = td / "review.json"

            # First run: fails once on Baa then succeeds on retry -> 3 calls total
            rc1 = gen.synthesize_batch(
                target_rows=rows,
                output_dir=out_dir,
                voice_name=gen.DEFAULT_CHIRP3_FEMALE_PRIMARY,
                use_character_voices=False,
                zaid_voice=gen.DEFAULT_CHIRP3_MALE,
                sarah_voice=gen.DEFAULT_CHIRP3_FEMALE_ALT,
                robo_voice=gen.DEFAULT_WAVENET_MALE,
                use_ssml=False,
                force=False,
                dry_run=False,
                max_chars_cap=5000,
                allow_paid_exceed=False,
                max_retries=2,
                ledger_path=ledger_path,
                state_path=state_path,
                review_list_path=review_path,
                tts_client_factory=lambda: (FlakyClient(fail_baa_times=1), FakeTtsMod),
            )
            self.assertEqual(0, rc1)
            self.assertEqual(3, len(calls))
            self.assertTrue((out_dir / "letter_alif_name.ogg").exists())
            self.assertTrue((out_dir / "letter_baa_name.ogg").exists())

            ledger = json.loads(ledger_path.read_text(encoding="utf-8"))
            self.assertEqual(3, ledger["requests_made"])
            self.assertEqual(1, ledger["retries_made"])

            # Second run (resume): BOTH valid files exist -> 0 new API calls!
            calls.clear()
            rc2 = gen.synthesize_batch(
                target_rows=rows,
                output_dir=out_dir,
                voice_name=gen.DEFAULT_CHIRP3_FEMALE_PRIMARY,
                use_character_voices=False,
                zaid_voice=gen.DEFAULT_CHIRP3_MALE,
                sarah_voice=gen.DEFAULT_CHIRP3_FEMALE_ALT,
                robo_voice=gen.DEFAULT_WAVENET_MALE,
                use_ssml=False,
                force=False,
                dry_run=False,
                max_chars_cap=5000,
                allow_paid_exceed=False,
                max_retries=2,
                ledger_path=ledger_path,
                state_path=state_path,
                review_list_path=review_path,
                tts_client_factory=lambda: (FlakyClient(fail_baa_times=0), FakeTtsMod),
            )
            self.assertEqual(0, rc2)
            self.assertEqual(0, len(calls))

    def test_quality_checks_detect_corrupt_and_silent_files(self):
        with tempfile.TemporaryDirectory() as tmp:
            td = pathlib.Path(tmp)
            corrupt = td / "corrupt.ogg"
            corrupt.write_bytes(b"NOT_AN_OGG_STREAM_0000")
            ok_c, _, _, msg_c = gen.probe_audio_quality(corrupt)
            self.assertFalse(ok_c)
            ok_imp_c, _, _ = imp.probe_audio_file(corrupt)
            self.assertFalse(ok_imp_c)

            silent = td / "silent.ogg"
            subprocess.run(
                [
                    "ffmpeg",
                    "-y",
                    "-v",
                    "error",
                    "-f",
                    "lavfi",
                    "-i",
                    "anullsrc=r=24000:cl=mono",
                    "-t",
                    "0.4",
                    "-c:a",
                    "libvorbis",
                    str(silent),
                ],
                check=True,
            )
            ok_s, _, _, msg_s = gen.probe_audio_quality(silent)
            self.assertFalse(ok_s, f"Expected silent file rejection, got {msg_s}")
            ok_imp_s, _, _ = imp.probe_audio_file(silent)
            self.assertFalse(ok_imp_s)

    def test_rest_api_key_client_uses_header_and_never_leaks_secret_in_state(self):
        fake_secret = "AIzaSyFAKE_TEST_SECRET_DO_NOT_LEAK"
        wav_bytes = make_sine_wav_bytes()
        captured_headers = []
        captured_urls = []

        class FakeResp:
            def __init__(self, payload: bytes):
                self._payload = payload

            def read(self) -> bytes:
                return self._payload

            def __enter__(self):
                return self

            def __exit__(self, exc_type, exc, tb):
                return False

        import base64
        from unittest import mock

        def fake_urlopen(req, timeout=15):
            captured_urls.append(req.full_url)
            captured_headers.append(dict(req.header_items()))
            if "voices" in req.full_url:
                return FakeResp(json.dumps({"voices": [{"name": "ar-XA-Chirp3-HD-Aoede"}]}).encode("utf-8"))
            return FakeResp(json.dumps({"audioContent": base64.b64encode(wav_bytes).decode("ascii")}).encode("utf-8"))

        client = gen.RestApiKeyTtsClient(fake_secret)
        with mock.patch("urllib.request.urlopen", side_effect=fake_urlopen):
            voices = client.list_ar_voices()
            self.assertEqual("ar-XA-Chirp3-HD-Aoede", voices[0]["name"])
            resp = client.synthesize_speech(
                input={"text": "أَلِف"},
                voice={"languageCode": "ar-XA", "name": "ar-XA-Chirp3-HD-Aoede"},
                audio_config={"audioEncoding": "LINEAR16", "sampleRateHertz": 24000, "speakingRate": 0.92},
            )
            self.assertEqual(wav_bytes, resp.audio_content)

        # Ensure key is only passed via X-Goog-Api-Key header and NEVER in URL query string
        for url in captured_urls:
            self.assertNotIn(fake_secret, url)
        for hdrs in captured_headers:
            lowered = {k.lower(): v for k, v in hdrs.items()}
            self.assertEqual(fake_secret, lowered.get("x-goog-api-key"))

    def test_global_100k_cap_and_pilot_four_chirp3_voices_dry_run(self):
        self.assertEqual(100_000, gen.DEFAULT_GLOBAL_MAX_CHARS)
        manifest_path = REPO_ROOT / "audio_production" / "huroofi_audio_manifest.csv"
        rows = gen.filter_target_rows(
            gen.load_manifest_rows(manifest_path), "ALL", pilot_mode=False, only_ids=["letter_alif_name"]
        )
        with tempfile.TemporaryDirectory() as tmp:
            td = pathlib.Path(tmp)
            ledger_path = td / "ledger.json"
            # Pre-seed ledger across mixed families summing to 99,998 chars
            ledger_path.write_text(
                json.dumps(
                    {
                        "schema_version": 1,
                        "consumed_chars_by_family": {"chirp3_hd": 60_000, "wavenet": 39_998, "standard": 0},
                        "requests_made": 100,
                        "retries_made": 0,
                        "failures": 0,
                    }
                ),
                encoding="utf-8",
            )
            # Even though chirp3_hd alone is 60k < 100k, global sum (99,998 + 4 > 100,000) must block!
            rc_blocked = gen.synthesize_batch(
                target_rows=rows,
                output_dir=td / "out",
                voice_name=gen.DEFAULT_CHIRP3_FEMALE_PRIMARY,
                use_character_voices=False,
                zaid_voice=gen.DEFAULT_CHIRP3_MALE,
                sarah_voice=gen.DEFAULT_CHIRP3_FEMALE_ALT,
                robo_voice=gen.DEFAULT_WAVENET_MALE,
                use_ssml=False,
                force=False,
                dry_run=False,
                max_chars_cap=None,
                allow_paid_exceed=False,
                max_retries=1,
                ledger_path=ledger_path,
                state_path=td / "state.json",
                review_list_path=td / "review.json",
                tts_client_factory=lambda: (None, FakeTtsMod),
            )
            self.assertEqual(4, rc_blocked)

            # Test --pilot-chirp3-voices --dry-run across all 4 requested voices
            rc_pilot = gen.main(
                [
                    "--manifest",
                    str(manifest_path),
                    "--pilot-dir",
                    str(td / "pilot"),
                    "--ledger",
                    str(td / "pilot_ledger.json"),
                    "--review-list",
                    str(td / "review.json"),
                    "--pilot-chirp3-voices",
                    "--dry-run",
                ]
            )
            self.assertEqual(0, rc_pilot)


    # ---- Phase 10B.1/10B.2 generator fixes: source headroom, raw clipping gate, loudness ----
    @staticmethod
    def _write_wav(path: pathlib.Path, samples) -> pathlib.Path:
        with wave.open(str(path), "wb") as wf:
            wf.setnchannels(1)
            wf.setsampwidth(2)
            wf.setframerate(24000)
            wf.writeframes(b"".join(struct.pack("<h", int(s)) for s in samples))
        return path

    def test_raw_source_clipping_detector_counts_consecutive_full_scale_samples(self):
        n = 24000
        clean = [int(0.5 * 32767 * math.sin(2 * math.pi * 220 * i / 24000)) for i in range(n)]
        touch = list(clean)
        touch[1000] = 32767  # single isolated touch of 0 dBFS is NOT clipping
        clipped = [max(-32768, min(32767, int(1.6 * 32767 * math.sin(2 * math.pi * 220 * i / 24000)))) for i in range(n)]
        with tempfile.TemporaryDirectory() as tmp:
            td = pathlib.Path(tmp)
            r_clean = gen.analyze_raw_source_clipping(self._write_wav(td / "c.wav", clean))
            r_touch = gen.analyze_raw_source_clipping(self._write_wav(td / "t.wav", touch))
            r_clip = gen.analyze_raw_source_clipping(self._write_wav(td / "x.wav", clipped))
        self.assertTrue(r_clean["ok"])
        self.assertEqual(0, r_clean["raw_full_scale_samples"])
        self.assertTrue(r_touch["ok"], "an isolated full-scale sample must not be rejected")
        self.assertEqual(1, r_touch["raw_max_consecutive_full_scale"])
        self.assertFalse(r_clip["ok"], "runs of >= 3 full-scale samples are true source clipping")
        self.assertGreaterEqual(r_clip["raw_max_consecutive_full_scale"], gen.RAW_CLIP_MAX_RUN)

    def test_synthesis_requests_minus_6_db_source_gain_and_rejects_clipped_source(self):
        self.assertEqual(-6.0, gen.TTS_SOURCE_VOLUME_GAIN_DB)
        rest_cfg = gen._RestTtsNamespace.AudioConfig(audio_encoding="LINEAR16", sample_rate_hertz=24000, volume_gain_db=-6.0)
        self.assertEqual(-6.0, rest_cfg["volumeGainDb"])
        manifest_path = REPO_ROOT / "audio_production" / "huroofi_audio_manifest.csv"
        rows = gen.filter_target_rows(gen.load_manifest_rows(manifest_path), "ALL", pilot_mode=False, only_ids=["letter_alif_name", "letter_baa_name"])
        good = make_sine_wav_bytes(duration_sec=0.6)
        buf = io.BytesIO()
        with wave.open(buf, "wb") as wf:
            wf.setnchannels(1); wf.setsampwidth(2); wf.setframerate(24000)
            wf.writeframes(b"".join(struct.pack("<h", max(-32768, min(32767, int(1.6 * 32767 * math.sin(2 * math.pi * 220 * i / 24000))))) for i in range(14400)))
        clipped = buf.getvalue()
        seen_cfgs = []

        class Client:
            def synthesize_speech(self, **kwargs):
                seen_cfgs.append(kwargs["audio_config"])
                return SimpleNamespace(audio_content=clipped if "بَاء" in kwargs["input"].text else good)

        with tempfile.TemporaryDirectory() as tmp:
            td = pathlib.Path(tmp)
            rc = gen.synthesize_batch(
                target_rows=rows, output_dir=td / "out", voice_name=gen.DEFAULT_CHIRP3_FEMALE_PRIMARY,
                use_character_voices=False, zaid_voice=gen.DEFAULT_CHIRP3_MALE, sarah_voice=gen.DEFAULT_CHIRP3_FEMALE_ALT,
                robo_voice=gen.DEFAULT_WAVENET_MALE, use_ssml=False, force=False, dry_run=False, max_chars_cap=5000,
                allow_paid_exceed=False, max_retries=0, ledger_path=td / "l.json", state_path=td / "s.json",
                review_list_path=td / "r.json", tts_client_factory=lambda: (Client(), FakeTtsMod),
            )
            self.assertEqual(0, rc)
            self.assertTrue(all(getattr(c, "volume_gain_db", None) == -6.0 for c in seen_cfgs))
            self.assertTrue((td / "out" / "letter_alif_name.ogg").exists())
            self.assertFalse((td / "out" / "letter_baa_name.ogg").exists(), "clipped source must not be masked by gain/limiting")
            state = json.loads((td / "s.json").read_text(encoding="utf-8"))["clips"]
            self.assertEqual("FAILED_RAW_SOURCE_CLIPPING", state["letter_baa_name"]["status"])
            self.assertIn("raw_source", state["letter_alif_name"])

    def test_converted_ogg_is_loudness_normalised_without_peaks_at_0_dbfs(self):
        quiet = [int(0.05 * 32767 * math.sin(2 * math.pi * 300 * i / 24000)) for i in range(36000)]
        with tempfile.TemporaryDirectory() as tmp:
            td = pathlib.Path(tmp)
            src = self._write_wav(td / "q.wav", quiet)
            dst = td / "q.ogg"
            gen.convert_wav_to_huroofi_ogg(src, dst)
            ok, dur_ms, max_vol, msg = gen.probe_audio_quality(dst)
            self.assertTrue(ok, msg)
            self.assertLessEqual(max_vol, -0.5)
            meas = subprocess.run(["ffmpeg", "-hide_banner", "-nostats", "-i", str(dst), "-af", "ebur128", "-f", "null", "-"], capture_output=True, text=True).stderr
            import re as _re
            lufs = float(_re.findall(r"I:\s+(-?[\d.]+) LUFS", meas)[-1])
            self.assertAlmostEqual(gen.LOUDNORM_TARGET_I, lufs, delta=1.5)


if __name__ == "__main__":
    unittest.main(verbosity=2)

