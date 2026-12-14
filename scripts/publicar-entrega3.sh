#!/usr/bin/env bash
# Publica el código y la documentación técnica. El PDF con nota se entrega en Moodle.
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ "$(git branch --show-current)" != main ]]; then
    echo 'Este proyecto se entrega desde la rama main. Revisa la rama actual.'
    exit 1
fi
case "$(git remote get-url --push origin)" in
    https://github.com/Asperjasp/Proyecto-POO-Jikanle|https://github.com/Asperjasp/Proyecto-POO-Jikanle.git|git@github.com:Asperjasp/Proyecto-POO-Jikanle.git) ;;
    *) echo 'Revisa el remoto origin de Proyecto-POO-Jikanle.'; exit 1 ;;
esac
bash scripts/test.sh
archivos=(
    .gitignore
    README.md
    docs/aprendizaje.md
    docs/demo-y-video.md
    docs/ejercicio.md
    docs/procesamiento.md
    docs/guion-video-entrega2.md
    docs/uml-final.dot
    scripts/test.sh
    slides/presentacion.html
    src/app/Main.java
    src/modelo/Cancion.java
    src/modelo/Celda.java
    src/modelo/Informe.java
    src/modelo/LeccionRepaso.java
    src/servicio/Analizador.java
    src/servicio/Segmentador.java
    src/excepciones/LetraInvalidaException.java
    src/interfaz/Estilo.java
    src/interfaz/PanelEstudio.java
    src/interfaz/PanelMatriz.java
    src/interfaz/VentanaPrincipal.java
    src/modelo/GrupoPalabras.java
    src/persistencia/ArchivoCanciones.java
    src/servicio/Biblioteca.java
    tests/EscritorioTest.java
    docs/uml-final.png
    scripts/build-entrega3.py
    scripts/publicar-entrega3.sh
)
git add -- "${archivos[@]}"
if ! git diff --cached --quiet -- "${archivos[@]}"; then
    git diff --cached --check -- "${archivos[@]}"
    git commit --only -m "Entrega 3: escritorio Swing, historial, pruebas y UML de LyricLab" -- "${archivos[@]}"
fi
git push origin main
git ls-remote --exit-code origin refs/heads/main
