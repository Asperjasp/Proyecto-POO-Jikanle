# Datos incluidos y ampliación de kanji

La demo de Entrega 2 ya incluye `jlpt.tsv` (palabras y nivel aproximado) y
`frequency.tsv` (rango de **palabras**). `sources.json` guarda la procedencia.
**No necesitas descargar ni subir un dataset de kanji para ejecutar o entregar
este prototipo.** `LeccionKanji` extrae caracteres presentes en las palabras
seleccionadas, sin atribuirles un nivel, significado o frecuencia propios.

Si más adelante decidimos añadir datos reales de kanji, guárdalos aquí en
`data/`, por ejemplo como `kanji.tsv` para metadatos y `components.tsv` para
componentes. Conserva el archivo de licencia y apunta el URL, versión y fecha
en `sources.json`. Primero habría que definir las columnas, escribir un lector
en `src/datos/`, probarlo con casos pequeños y explicar el límite de cada fuente
en `docs/fuentes.md`. Las fuentes candidatas ya están comparadas allí:
KANJIDIC2 para frecuencia y lecturas, KRADFILE para componentes.

No mezcles un ranking de kanji con el ranking de palabras: `歌` y `歌う` son
unidades diferentes. Para este plazo, ampliar datos de kanji haría el proyecto
más difícil sin mejorar las dos funcionalidades obligatorias de Entrega 2.
