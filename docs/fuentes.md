# Fuentes y límites de los datos

Consulta: 22 de octubre de 2026. Los datos usados y las propuestas futuras se distinguen a continuación.

## Incluido en este prototipo

### Vocabulario JLPT: OpenJLPT

- Repositorio: https://github.com/evanclan/OpenJLPT
- Archivos originales: `data/csv/vocab-n5.csv` hasta `vocab-n1.csv`.
- Resultado local: `data/jlpt.tsv`: 7.811 entradas fuente y 8.287 filas de grafías, incluyendo `other_forms`.
- Conversión: conservar palabra, lectura y nivel; expandir las grafías alternativas separadas por punto y coma; omitir traducciones y ejemplos. No se generan niveles nuevos. Las coincidencias de nivel conflictivas quedan desconocidas si no se pueden distinguir por lectura.
- Procedencia/versiones: `data/sources.json` registra SHA de los blobs originales. Los hashes identifican los archivos efectivamente leídos, no una promesa de que la rama remota siga igual.
- Datos derivados: CC BY-SA 4.0. Ver `data/OpenJLPT-LICENSE` y `data/OpenJLPT-NOTICE.md`.
- Atribución: contiene datos de OpenJLPT, que utiliza JMdict y KANJIDIC2 (EDRDG), listas JLPT de Jonathan Waller y Tatoeba. Este extracto conserva solo grafías, lecturas y niveles; no incluye frases Tatoeba.

Son etiquetas comunitarias aproximadas. El JLPT no publica listas oficiales de vocabulario del sistema actual: https://www.jlpt.jp/sp/e/faq/

### Frecuencia de palabras: Leeds / hingston

- Repositorio: https://github.com/hingston/japanese
- Fuente declarada por el repositorio: University of Leeds Corpus, http://corpus.leeds.ac.uk/frqc/internet-jp.num
- Archivo original: `44998-japanese-words.txt`.
- Resultado local: `data/frequency.tsv`, 44.997 filas después de excluir el marcador `EOS`.
- El rango conserva el número de línea original: excluir `EOS` no renumera las palabras. Existen artefactos del corpus, por lo que “top 100” significa posiciones 1–100 de esta lista, no una lista editorial depurada de exactamente cien lemas.
- Si distintas filas normalizadas coinciden, la consulta utiliza el menor rango.
- Licencia declarada: CC BY 2.5. Fuente: https://github.com/hingston/japanese/blob/master/LICENSE.md ; licencia: https://creativecommons.org/licenses/by/2.5/
- Atribución: University of Leeds Corpus; edición y limpieza de hingston. Transformación local: añadir rango de línea y excluir `EOS`.

Es una referencia de corpus, no un ranking universal ni específico de canciones. No se presume que todas sus formas estén lematizadas igual que Kuromoji. La coincidencia es exacta sobre la grafía normalizada del lema.

### Segmentación: Apache Lucene / Kuromoji 9.12.3

- API: https://lucene.apache.org/core/9_12_3/analysis/kuromoji/org/apache/lucene/analysis/ja/JapaneseTokenizer.html
- Conceptos y proyecto original: https://github.com/atilika/kuromoji
- Artefactos Maven: `org.apache.lucene:lucene-core:9.12.3`, `lucene-analysis-common:9.12.3`, `lucene-analysis-kuromoji:9.12.3`.
- Licencia del software Lucene: Apache License 2.0. Las distribuciones incluyen sus avisos y los del diccionario.
- Proporciona segmentación, forma base, lectura y categoría gramatical. **No proporciona directamente niveles JLPT ni estos rankings de frecuencia.**
- Modo `NORMAL`: evita contar caminos alternativos superpuestos que puede producir el modo de búsqueda.

El adaptador usa el flujo de tokens de Lucene para no declarar colecciones en el código propio. La instalación descarga los JAR desde Maven Central; después el análisis se hace sin red. En esta sesión no fue posible ejecutar esta integración por falta de acceso de red del terminal.

## Fuentes para una ampliación de kanji

| Necesidad | Fuente recomendada | Qué aporta y qué no |
|---|---|---|
| Datos y frecuencia de kanji | [KANJIDIC2](https://www.edrdg.org/kanjidic/kanjidic2_dtdh.html) | Lecturas, significados, trazos, radical de diccionario y ranking basado en periódicos. No es frecuencia de palabras ni de canciones. |
| Consulta sencilla de kanji | [kanjiapi.dev](https://kanjiapi.dev/) y [repositorio](https://github.com/onlyskin/kanjiapi.dev) | JSON por carácter, lecturas, significados y `freq_mainichi_shinbun`. Es un servicio HTTP utilizable desde Java, no un paquete Java. |
| Lista sencilla de componentes | [KRADFILE / RADKFILE](https://www.edrdg.org/krad/kradinf.html) | Descomposición visual para búsqueda. Los componentes no equivalen exactamente a los 214 radicales clásicos ni a una explicación etimológica. |
| Estructura visual y trazos | [KanjiVG](https://kanjivg.tagaini.net/) y [formato](https://kanjivg.tagaini.net/svg-format.html) | SVG/XML con componentes, posiciones y trazos. CC BY-SA 3.0. Más trabajo de integración; útil en una GUI posterior. |

**Recomendación para una primera ampliación:** KANJIDIC2 para metadatos/rango y KRADFILE para componentes, convertidos previamente a TSV local y cargados en arreglos. Un radical principal de diccionario no reemplaza la lista completa de componentes visuales. Registrar fuente y fecha para cada conjunto de datos.

KANJIDIC2 documenta que su campo `jlpt` utiliza los **cuatro niveles anteriores a 2010**. No copiarlo directamente como N1–N5. Su ranking de frecuencia cubre aproximadamente los 2.500 caracteres más usados en el corpus de referencia; una ausencia debe mostrarse como rango desconocido.

Ejemplo de API: https://kanjiapi.dev/v1/kanji/猫 . Java 17 incluye [HttpClient](https://docs.oracle.com/en/java/javase/17/docs/api/java.net.http/java/net/http/HttpClient.html) para HTTP. El parseo de JSON requeriría una biblioteca adicional o conversión previa; para E2 es más simple usar archivos locales. No se implementó una integración con esta API en la versión actual.

Antes de distribuir datos adicionales, conservar su licencia y atribuciones específicas. Las licencias del código de una API y de los diccionarios que sirve pueden ser diferentes.
