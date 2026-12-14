# Demo en vivo y video de Entrega 2

## Ejecutarlo ahora

Desde la carpeta raíz del proyecto:

```bash
java -version
bash scripts/test.sh
bash scripts/demo.sh
```

El primer comando debe mostrar Java 17 o superior. La prueba normal debe terminar con `OK`; la prueba de Kuromoji queda pendiente si sus JAR no están instalados. `demo.sh` muestra una corrida completa sin tocar archivos de datos ni usar letra protegida: lee `examples/manual.txt`, filtra, dibuja la matriz, consulta una celda y crea las tres lecciones.

Abre `slides/presentacion.html` en tu navegador antes de empezar la grabación. Avanza con las flechas del teclado y usa `F11` si quieres pantalla completa. Se puede imprimir a PDF desde el navegador con `Ctrl+P`. La diapositiva 5 es la **maqueta**, no una interfaz implementada.

Para grabar ahora, sigue el [guion cronometrado de Equipo 8](guion-video-entrega2.md). Incluye el texto orientativo, los comandos exactos de la demo y el orden de ventanas.

Para manejarlo **tú mismo** mientras grabas:

```bash
bash run.sh --segmented
```

Introduce `2` y luego `examples/manual.txt`. Después usa `3` (resumen), `4` (filtros), `5` (cuadrícula), `7` (lecciones) y `0` (salir). En la cuadrícula, la palabra `歌う` aparece en fila **1** (N5) y columna **3** (rango 1.001–5.000). En lecciones, elige nivel **5**. La palabra `歌う` debe aparecer dos veces en el informe, una vez como palabra única y en la lección de repaso. Hay otras entradas sin clasificación porque el modo manual no entrega lectura para resolver homógrafos; explícalo sin ocultarlo.

Para probar una letra japonesa **sin separar las palabras**, instala la segmentación automática en una terminal con conexión:

```bash
bash scripts/setup.sh
bash scripts/test.sh
bash run.sh --file examples/automatic.txt
```

La prueba de integración verifica que `歌った` y `歌う` se agrupan bajo el lema `歌う`. Si `setup.sh` falla por DNS o red, continúa con `--segmented`; no presentes ese modo como segmentación automática. Si un JAR está dañado, borra solo ese archivo de `lib/` y repite `setup.sh`. Para una letra propia, guarda texto UTF-8 en `private/` (ignorados por Git) y analiza con `bash run.sh --file private/mi-letra.txt`.

## Qué grabar (máximo diez minutos)

| Tiempo aproximado | Acción visible | Qué explicar |
|---|---|---|
| 0:00–0:45 | Diapositiva de Jikanle | Jikanle conecta idiomas, música y experiencias de aprendizaje. Eres parte del cliente; identifica quién preparará contenido y validará la utilidad. |
| 0:45–1:30 | Problema y objetivo | Preparar vocabulario de una canción requiere separar palabras, contar repeticiones y revisar su dificultad aproximada. La app hace un primer análisis para el docente. |
| 1:30–4:30 | Terminal en vivo | Ejecuta el ejemplo, muestra resumen, filtro, cuadrícula y consulta, y opción 7 de lecciones. Corrige deliberadamente una coordenada inválida para demostrar validación. |
| 4:30–7:30 | Código y UML | Abre `Leccion.java` y las tres subclases; muestra `Leccion[]` en `Main`. Después `Analizador`, `Lexico`, `Informe` y `Celda[][]`. Explica `private`, constructor, encapsulación, herencia y despacho polimórfico. |
| 7:30–8:45 | Fuentes y límite | Señala `data/sources.json` y `docs/fuentes.md`. JLPT es aproximado, rango de palabra procede de un corpus y kanji todavía no tiene significados o componentes externos. |
| 8:45–9:30 | Maqueta y siguiente paso | Muestra la diapositiva de interfaz futura; será Swing en la Entrega Final, encima de los mismos servicios. |

Usa una captura de pantalla continua o cortes visibles entre terminal, código y diapositivas. Mantén texto legible y aumenta el tamaño de fuente del terminal. Habla mientras la app **se ejecuta realmente**. Antes de grabar, ensaya con `bash scripts/demo.sh`; durante la grabación ejecuta los pasos manualmente.

Si aparecen otros integrantes en el equipo, distribuyan partes del código y trabajo real para que cada persona lo pueda explicar y tenga commits propios. La diapositiva de apertura cubre el producto creativo de esta entrega; la diapositiva de maqueta muestra la idea para la interfaz final.

## Qué mostrar en pantalla si preguntan por la GUI

**Hoy: consola.** Es un requisito de Entrega 2. La diapositiva de interfaz es una **maqueta**, no una ventana ya programada. Para Entrega Final se propone **Swing**, incluido en el JDK y suficiente para formularios, tablas y una cuadrícula. `interfaz/` llamaría a `Analizador`, `Informe` y `Leccion` existentes; no copiaría cálculos dentro de botones.

## Artefactos de entrega que faltan completar

El documento [docs/entrega2.md](entrega2.md) tiene requisitos, historias con criterios de aceptación, justificación de POO y enlaces al UML. El PDF de Equipo 8 está en `output/pdf/POO_Proy_Entrega_2_Equipo_8.pdf` y el Word editable en `output/word/POO_Proy_Entrega_2_Equipo_8.docx`. Antes de subir el PDF, incorpora el enlace **directo** del video al principio, revisa la página de contribuciones y verifica que todo describa funcionalidades probadas. `scripts/build-entrega2-document.py` es la fuente para regenerar el documento desde el repositorio. No declares una entrevista o una función que todavía no se haya realizado.
