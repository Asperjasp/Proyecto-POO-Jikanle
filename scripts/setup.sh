#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p lib
version=9.12.3
for artifact in lucene-core lucene-analysis-common lucene-analysis-kuromoji; do
    target="lib/$artifact-$version.jar"
    if [[ ! -f "$target" ]]; then
        url="https://repo.maven.apache.org/maven2/org/apache/lucene/$artifact/$version/$artifact-$version.jar"
        printf 'Descargando %s\n' "$artifact"
        curl --fail --location --connect-timeout 15 --max-time 180 --retry 2 "$url" -o "$target.part"
        jar tf "$target.part" > /dev/null
        mv "$target.part" "$target"
    fi
done
bash scripts/build.sh
printf 'Listo. Ejecuta: bash run.sh\n'
