#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
bash scripts/build.sh
mkdir -p build/tests
javac --release 17 -encoding UTF-8 -cp build/classes -d build/tests tests/ExportacionTest.java
java -cp build/classes:build/tests ExportacionTest
javac --release 17 -encoding UTF-8 -cp build/classes -d build/tests tests/AnalizadorTest.java
java -cp build/classes:build/tests AnalizadorTest
javac --release 17 -encoding UTF-8 -cp build/classes -d build/tests tests/LeccionRepasoRetoTest.java
java -cp build/classes:build/tests LeccionRepasoRetoTest
javac --release 17 -encoding UTF-8 -cp build/classes -d build/tests tests/EscritorioTest.java
java -Djava.awt.headless=true -Dfile.encoding=UTF-8 -cp build/classes:build/tests EscritorioTest
if [[ -f build/classes/integracion/SegmentadorKuromoji.class ]]; then
    javac --release 17 -encoding UTF-8 -cp 'build/classes:lib/*' -d build/tests tests/KuromojiTest.java
    java -cp 'build/classes:build/tests:lib/*' KuromojiTest
else
    printf 'OMITIDA (no es un fallo): integración Kuromoji sin JAR instalados. Para habilitarla: bash scripts/setup.sh\n'
fi
printf 'texto\n3\n1\nEnsayo\n歌う 歌う 空\nFIN\n4\n1\n5\n1\n3\n0\n' | java -cp 'build/classes:lib/*' app.Main --segmented > build/menu-test.txt
grep -q 'Escribe un número entero' build/menu-test.txt
grep -q 'Primero analiza una letra' build/menu-test.txt
grep -q '2 únicas · 3 apariciones' build/menu-test.txt
grep -q 'Cierre de sesión: 1 análisis' build/menu-test.txt
java -cp 'build/classes:lib/*' app.Main --segmented < /dev/null > build/eof-test.txt
grep -q 'Cierre de sesión: 0 análisis' build/eof-test.txt
printf '1\nEnsayo\n歌う 歌う 歌う\nFIN\n7\n5\n0\n' | java -cp 'build/classes:lib/*' app.Main --segmented > build/lecciones-test.txt
grep -q 'Vocabulario · Ensayo · N5' build/lecciones-test.txt
grep -q 'Kanji en contexto · Ensayo · N5' build/lecciones-test.txt
grep -q 'Repaso del estribillo · Ensayo · N5' build/lecciones-test.txt
grep -q '歌う · 3 veces' build/lecciones-test.txt
printf 'OK: menú, entrada inválida, filtros, cuadrícula, lecciones y fin de entrada.\n'
printf 'RESULTADO: pruebas disponibles aprobadas.\n'
