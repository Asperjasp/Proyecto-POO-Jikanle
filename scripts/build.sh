#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/classes
# Eliminar solo clases generadas de este proyecto, para evitar un adaptador obsoleto.
find build/classes -name '*.class' -delete
find src -name '*.java' ! -path 'src/integracion/*' > build/sources.txt
if [[ -f lib/lucene-core-9.12.3.jar && -f lib/lucene-analysis-kuromoji-9.12.3.jar && -f lib/lucene-analysis-common-9.12.3.jar ]]; then
    find src/integracion -name '*.java' >> build/sources.txt
fi
javac --release 17 -encoding UTF-8 -cp 'lib/*' -d build/classes @build/sources.txt
