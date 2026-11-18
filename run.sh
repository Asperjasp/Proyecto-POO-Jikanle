#!/usr/bin/env bash
set -euo pipefail
project_dir="$(cd "$(dirname "$0")" && pwd)"
# Las rutas --file relativas se interpretan respecto a la carpeta del proyecto.
cd "$project_dir"
bash scripts/build.sh
exec java -Dfile.encoding=UTF-8 -cp 'build/classes:lib/*' app.Main "$@"
