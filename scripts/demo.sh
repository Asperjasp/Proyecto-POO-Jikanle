#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

# Guion reproducible para comprobar la app sin depender de una canción publicada.
# El modo manual exige palabras ya separadas y en forma de diccionario.
printf '2\nexamples/manual.txt\n4\n1\n5\n1\n3\n7\n5\n0\n' | bash run.sh --segmented
