#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
bash scripts/build.sh
mkdir -p build/tests
javac --release 17 -encoding UTF-8 -cp build/classes -d build/tests tests/LeccionRepasoRetoTest.java
java -cp build/classes:build/tests LeccionRepasoRetoTest
