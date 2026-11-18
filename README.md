# Jikanle LyricLab — AppLab, Entrega 2

Prototipo Java 17 de consola para preparar vocabulario de canciones japonesas en Jikanle. Recibe texto UTF-8, cuenta apariciones y palabras únicas, filtra por JLPT estimado o frecuencia y permite consultar una matriz nivel × frecuencia.

La opción 7 crea vistas previas de tres lecciones a partir del análisis: vocabulario, kanji en contexto y repaso de palabras repetidas. `Leccion` es ahora la clase padre más cercana al propósito educativo de Jikanle.

**Equipo 8. Integrante actual:** Alejandro Sánchez Poveda (asanchezpo@unal.edu.co). La modalidad individual está pendiente de confirmar con el docente.

**Repositorio del proyecto:** https://github.com/Asperjasp/Proyecto-POO-Jikanle

**Demo rápida, sin descargas:** `bash scripts/demo.sh`. Pruebas: `bash scripts/test.sh`.
Para grabar el video, sigue [la guía de demo y grabación](docs/demo-y-video.md) y abre
[las diapositivas](slides/presentacion.html) en un navegador. Presiona `F11` para pantalla
completa y usa las flechas para avanzar. La [ruta de aprendizaje](docs/aprendizaje.md)
conecta este código con los notebooks del profesor.

## Ejecutar

Requisitos para la demo manual: JDK 17+ y Bash. Los datos de vocabulario ya están incluidos.

```bash
bash scripts/demo.sh
bash run.sh --segmented
```

El modo manual requiere palabras japonesas ya separadas y en forma de diccionario. Para letras normales sin espacios, instala Lucene Kuromoji; esto requiere `curl` y conexión a Maven Central:

```bash
# Desde esta carpeta, una sola vez, para instalar las bibliotecas de Lucene:
bash scripts/setup.sh

# Menú interactivo: pegar letra o indicar archivo.
bash run.sh

# Análisis directo de un archivo:
bash run.sh --file examples/automatic.txt
```

El programa usa arrays; el código propio no usa `ArrayList`, `HashMap` ni lambdas. Lucene es una dependencia externa para segmentación japonesa, no código que el grupo haya escrito. El docente debe aceptar el uso de esta biblioteca; sus estructuras internas no están sujetas al diseño de arreglos del proyecto. La lógica de clasificación sí es propia de este prototipo y debe ser estudiada y adaptada por el grupo.

### Modo sin dependencias externas

```bash
bash run.sh --segmented --file examples/manual.txt
bash run.sh --segmented
```

Este modo **requiere palabras ya separadas por espacios y en forma de diccionario**. No convierte `歌った` a `歌う` ni separa `私は歌う`. Sirve para aprender y probar la clasificación; no sustituye al segmentador de letras normales. La app nunca cambia a este modo silenciosamente.

En el menú, terminar el texto pegado con una línea `FIN`. Las rutas relativas se interpretan desde la carpeta del proyecto. Los ejemplos son frases originales de prueba, no letras de canciones publicadas.

## Qué significa el resultado

- **Apariciones:** todas las repeticiones de tokens japoneses, incluidas partículas y auxiliares.
- **Únicas:** pares distintos de lema + lectura; con segmentación automática las conjugaciones se agrupan por su lema. En modo manual la lectura está vacía.
- **JLPT:** N5 a N1 según un dataset comunitario; ausencia o conflicto de coincidencias se muestra como `Sin JLPT`. No significa automáticamente N1, ni determina el nivel de una canción.
- **Frecuencia:** rango de la forma escrita del lema en el corpus Leeds. No es frecuencia dentro de la canción ni frecuencia de un kanji aislado. Si falta la forma exacta se muestra `?`; no se inventa un rango ni se infiere por homófonos.
- **Top 100 / 1.000 / 5.000 / 10.000:** filtros acumulados. No sumar sus resultados entre sí.
- **Cuadrícula:** seis filas (N5, N4, N3, N2, N1, desconocido) y seis intervalos excluyentes de frecuencia. Cada celda contiene objetos `Palabra`; se consulta por fila y columna.
- Se ignoran puntuación, números aislados y tokens sin caracteres japoneses. El filtro Unicode acepta caracteres Han, que también existen en chino; el idioma japonés de la entrada es una precondición.

Se normaliza Unicode con NFKC y las lecturas katakana a hiragana. No se resuelven todas las variantes ortográficas, nombres propios, expresiones de varias palabras, lecturas poéticas ni contracciones. Las etiquetas dependen de cobertura, segmentación y lectura contextual. Por ejemplo, `空` sin lectura puede referirse a entradas de distintos niveles y queda sin clasificar en modo manual.

## Probar

```bash
bash scripts/test.sh
```

Hay 53 comprobaciones del núcleo con datos sintéticos y reales, más pruebas de consola. Si los JAR están instalados, también se prueba con Kuromoji real que `歌った` y `歌う` se agrupan en la misma entrada N5.
El mensaje `OMITIDA (no es un fallo)` indica que esa prueba de integración no pudo ejecutarse; las demás pruebas aprobaron.

Para practicar POO y arreglos, sigue el [ejercicio guiado](docs/ejercicio.md). Su prueba `bash scripts/test-exercise.sh` **falla intencionalmente** hasta que ordenes las palabras repetidas en `LeccionRepaso`. La aplicación y `bash scripts/test.sh` ya funcionan sin completar el reto.

Estado de esta sesión: núcleo y consola verificados con Java 17; prueba de integración Kuromoji pendiente. El terminal no pudo resolver `repo.maven.apache.org`, por lo que no se pudieron descargar los JAR. No se afirma que la integración automática haya sido ejecutada.

## Organización

```text
src/app/          Menú y presentación por consola
src/modelo/       Canción, tokens, palabras, informe, celdas y filtros
src/servicio/     Análisis, normalización y segmentación manual
src/datos/        Lectura y consulta de los diccionarios TSV
src/integracion/  Adaptador de Lucene/Kuromoji
data/            Datos públicos, licencias y procedencia
docs/            Decisiones POO, fuentes, requisitos y UML
tests/           Pruebas sin frameworks
examples/        Texto original de prueba
```

La carga opcional del adaptador en `Main.cargarAutomatico()` permite compilar y probar el núcleo sin los JAR. La reflexión queda limitada a esa integración. El procesamiento lingüístico funciona localmente una vez instalados los archivos; no se envían letras a un servicio externo.

## Documentación y alcance

- [Modelo POO y por qué Leccion es la clase padre](docs/diseno.md)
- [Fuentes de vocabulario, kanji y componentes](docs/fuentes.md)
- [Paso a paso del procesamiento y límites](docs/procesamiento.md)
- [Guía para probar, grabar y explicar](docs/demo-y-video.md)
- [Diapositivas de Jikanle y maqueta Swing](slides/presentacion.html)
- [Documento de Entrega 2](docs/entrega2.md)
- Diagramas UML de [lecciones](docs/uml-lecciones.png), [análisis](docs/uml-analisis.png) y [filtros](docs/uml-filtros.png); [vista Mermaid](docs/clases.mmd)

El [PDF de Entrega 2, Equipo 8](output/pdf/POO_Proy_Entrega_2_Equipo_8.pdf) y el
[Word editable](output/word/POO_Proy_Entrega_2_Equipo_8.docx) incluyen historias con
criterios, tres diagramas de clases legibles y justificación de POO. El PDF sigue en
preparación: falta el enlace directo del video, la contribución y nota acordada, y
verificar el código publicado en GitHub. La fuente reproducible es `scripts/build-entrega2-document.py`.

Esta versión implementa análisis de **palabras** y una lección que encuentra los kanji presentes en las palabras seleccionadas. No carga todavía un catálogo de significados, frecuencia ni componentes de kanji. El diseño documenta cómo incorporarlo sin confundir composición con herencia. No tiene GUI, persistencia del historial ni integración con el backend de Jikanle.

Antes de entregar: completar autores/equipo, validar requisitos con el cliente, grabar el video, completar contribuciones y revisar el PDF; cada integrante debe comprender y aportar al código. No se crearon commits en nombre de otras personas.
