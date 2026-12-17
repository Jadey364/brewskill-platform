"""Render one batch of local American English narration with Kokoro Heart."""

import json
import re
import subprocess
import sys
import wave
from pathlib import Path

import numpy as np
import onnxruntime as ort


def phonemes(text, speech, vocabulary):
    result = subprocess.run(
        [speech, "-q", "--ipa", "-v", "en-us", "--stdin"],
        input=text,
        text=True,
        encoding="utf-8",
        stdout=subprocess.PIPE,
        stderr=subprocess.DEVNULL,
        check=True,
        timeout=5,
    )
    ipa = " ".join(result.stdout.replace("\u200d", "").split())
    # eSpeak strips terminal punctuation from its IPA output. Restore the prosody cue.
    ending = re.search(r"[.!?,;:](?=[\"'”’)]*$)", text)
    if ending and not ipa.endswith(ending[0]):
        ipa += ending[0]
    return [vocabulary[character] for character in ipa if character in vocabulary]


def main():
    models = Path(__file__).resolve().parent
    count = int(sys.argv[1])
    speech = sys.argv[2]
    options = ort.SessionOptions()
    options.intra_op_num_threads = 2
    options.inter_op_num_threads = 1
    options.log_severity_level = 3
    session = ort.InferenceSession(
        str(models / "model_quantized.onnx"),
        sess_options=options,
        providers=["CPUExecutionProvider"],
    )
    vocabulary = json.loads((models / "tokenizer.json").read_text(encoding="utf-8"))["model"]["vocab"]
    voice = np.fromfile(models / "af_heart.bin", dtype="<f4").reshape(-1, 256)
    rate = 24000
    for index in range(count):
        cue = Path(f"cue-{index}")
        tokens = phonemes(cue.with_suffix(".txt").read_text(encoding="utf-8"), speech, vocabulary)
        if not 0 < len(tokens) < len(voice):
            raise ValueError("Invalid phoneme count")
        signal = session.run(
            None,
            {
                "input_ids": np.array([[0, *tokens, 0]], dtype=np.int64),
                "style": voice[len(tokens) : len(tokens) + 1],
                "speed": np.array([0.95], dtype=np.float32),
            },
        )[0].reshape(-1)
        if not rate // 10 <= signal.size <= rate * 90 or not np.isfinite(signal).all():
            raise ValueError("Invalid speech samples")
        peak = float(np.max(np.abs(signal)))
        if peak < 0.001:
            raise ValueError("No audible speech")
        # Retain headroom if inference produces samples outside the PCM range.
        pcm = np.rint(signal * (32767 * min(1.0, 0.98 / peak))).astype("<i2")
        with wave.open(str(cue.with_suffix(".wav")), "wb") as output:
            output.setparams((1, 2, rate, 0, "NONE", ""))
            output.writeframes(pcm.tobytes())


if __name__ == "__main__":
    main()
