#!/bin/sh
set -eu

base='https://huggingface.co/onnx-community/Kokoro-82M-v1.0-ONNX/resolve/1939ad2a8e416c0acfeecc08a694d14ef25f2231'
wget -q -O model_quantized.onnx "$base/onnx/model_quantized.onnx"
wget -q -O af_heart.bin "$base/voices/af_heart.bin"
wget -q -O tokenizer.json "$base/tokenizer.json"
wget -q -O LICENSE "https://www.apache.org/licenses/LICENSE-2.0.txt"
sha256sum -c <<'CHECKSUMS'
fbae9257e1e05ffc727e951ef9b9c98418e6d79f1c9b6b13bd59f5c9028a1478  model_quantized.onnx
d583ccff3cdca2f7fae535cb998ac07e9fcb90f09737b9a41fa2734ec44a8f0b  af_heart.bin
77a02c8e164413299b4b4c403b14f8e0e1c1b727db4d46a09d6327b861060a34  tokenizer.json
cfc7749b96f63bd31c3c42b5c471bf756814053e847c10f3eb003417bc523d30  LICENSE
CHECKSUMS
