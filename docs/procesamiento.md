# Cómo la app procesa texto japonés

Este documento sigue una palabra desde la letra hasta la pantalla. Úsalo para comprender el código antes de explicarlo.

## Flujo

```text
Cancion (texto UTF-8)
  -> Segmentador (Kuromoji o modo manual explícito)
  -> Token[] (forma observada, lema, lectura, categoría)
  -> Analizador (agrupa por lema + lectura)
  -> Lexico (nivel JLPT y rango de palabra)
  -> Informe (Palabra[], totales y Celda[6][6])
  -> Criterio[] (filtros) o Leccion[] (material didáctico)
  -> Biblioteca y PanelEstudio (Swing) o Main (consola)
```

1. `Cancion` exige título, texto y un máximo de 50.000 caracteres.
2. `SegmentadorKuromoji` usa el modo `NORMAL` de [Lucene Kuromoji](https://lucene.apache.org/core/9_12_3/analysis/kuromoji/org/apache/lucene/analysis/ja/JapaneseTokenizer.html). Divide el japonés en tokens, obtiene la forma base de verbos/adjetivos, lectura y categoría. Así `歌った` puede agruparse con `歌う`. Se usa la lectura de la forma base para intentar buscar el mismo vocabulario.
3. `SegmentadorEspaciado` solo divide por espacios y signos: las palabras deben venir ya en forma de diccionario. Es útil para pruebas sin bibliotecas, pero no procesa una canción japonesa normal.
4. `TextoJapones` normaliza texto Unicode con NFKC y convierte lectura katakana a hiragana. `Analizador` omite tokens sin escritura japonesa, agrupa las repeticiones por **lema más lectura** y crea `Palabra[]`.
5. `Lexico` lee `data/jlpt.tsv` y `data/frequency.tsv`. Busca la forma escrita y, para JLPT, la lectura cuando existe. Si no hay coincidencia confiable, devuelve 0, que la interfaz muestra como desconocido. Los datos están documentados y atribuidos en [fuentes](fuentes.md).
6. `Informe` cuenta palabras únicas y apariciones por separado. Cada palabra se pone en una celda de una matriz: fila = nivel JLPT, columna = intervalo de frecuencia. Los top 100/1.000 son acumulativos en los filtros; las columnas de la matriz son intervalos excluyentes.
7. `Leccion` toma el informe y un nivel objetivo. `LeccionVocabulario`, `LeccionKanji` y `LeccionRepaso` generan tres vistas para enseñar con la canción. El `Kanji` actual registra solo un carácter y las palabras donde aparece; no carga lecturas, trazos, significados ni frecuencia de kanji.

## Ejemplo que puedes narrar

Con `歌った。歌う。`, el segmentador automático debería producir dos apariciones con lema `歌う`. El informe las reúne como una palabra única. El diccionario JLPT atribuye a `歌う` un N5 aproximado en la fuente incluida. La frecuencia de `歌う` corresponde a una **palabra** de un corpus; el carácter `歌` no recibe ese mismo rango. La prueba de integración está en `tests/KuromojiTest.java` y solo se ejecuta cuando los JAR estén instalados.

## Límites que sí afectan la interpretación

- El japonés escrito no separa normalmente todas las palabras con espacios. Un simple `split(" ")` es insuficiente; de ahí la dependencia del segmentador.
- Canciones contienen repeticiones, contracciones, onomatopeyas, nombres y expresiones poéticas. Un segmentador general puede dividir algunas de forma inesperada.
- Una palabra puede tener varias lecturas y sentidos. Sin lectura, un homógrafo puede permanecer desconocido. Las listas JLPT comunitarias no son oficiales y pueden omitir formas frecuentes.
- NFKC puede cambiar variantes tipográficas. El rango se consulta por grafía normalizada del lema; el corpus de frecuencia y el diccionario del segmentador pueden usar convenciones diferentes.
- El corpus Leeds representa su colección de textos, no la distribución de canciones ni la dificultad real para cada estudiante. `Sin rango` y `Sin JLPT` son resultados explícitos, no errores del programa.
- `LeccionKanji` extrae caracteres Han de las palabras del nivel elegido. Eso no significa que los caracteres tengan ese nivel JLPT. Los componentes se incluirían después usando [KRADFILE](https://www.edrdg.org/krad/kradinf.html), con atribución y una prueba de carga.

En la Entrega 3, `Analizador` conserva el orden de aparición en un `ArrayList` e indexa cada par de lema y lectura en un `HashMap`. `Biblioteca` coordina las consultas de Swing y delega la lectura y escritura del historial a `ArchivoCanciones`. El archivo conserva título, texto y modo. Al abrir una canción, el servicio reconstruye el informe con los diccionarios locales.
