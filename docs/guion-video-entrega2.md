# Guion para grabar la Entrega 2 (Equipo 8)

Duración objetivo: **8 minutos**. La guía permite máximo 10. Presenta el programa en vivo; las diapositivas sirven de apoyo. Habla con tus propias palabras: el texto siguiente es una guía, no algo que debas memorizar.

## Antes de pulsar «Grabar»

1. Abre `slides/presentacion.html` en el navegador. Usa las flechas para avanzar y `F11` para pantalla completa. Deja la primera diapositiva visible.
2. Abre una terminal en la raíz del proyecto con letra grande. Deja otra ventana preparada con `docs/uml-lecciones.png` y el editor en `src/modelo/Leccion.java`, `src/modelo/LeccionVocabulario.java`, `src/modelo/LeccionKanji.java`, `src/modelo/LeccionRepaso.java`, `src/modelo/Informe.java` y `src/app/Main.java`.
3. Comprueba `java -version` y `bash scripts/test.sh`. La salida esperada es **53 comprobaciones del núcleo aprobadas** y pruebas de menú aprobadas. La prueba de Kuromoji puede figurar como omitida si faltan sus JAR.
4. En OBS, captura la pantalla y el micrófono, graba diez segundos de prueba y reproduce el archivo para revisar legibilidad y audio.

## Orden de exposición

| Tiempo | Pantalla y acción | Idea que debes explicar |
|---|---|---|
| 0:00–0:35 | Diapositiva 1, portada | «Soy Alejandro Sánchez Poveda, del Equipo 8. Para Jikanle, estoy explorando cómo convertir canciones japonesas en material de estudio. LyricLab es un prototipo de consola para preparar ese material». |
| 0:35–1:15 | Diapositiva 2, problema | «Al preparar una actividad con una canción, un editor necesita identificar vocabulario, ver qué se repite y escoger qué enseñar. Hoy esa revisión puede requerir consultas manuales. La utilidad para Jikanle es tener una primera vista organizada de la letra. Aún debemos validar el flujo con quien diseñe las lecciones». |
| 1:15–1:40 | Diapositiva 3, solución | «La app cuenta palabras únicas y apariciones, consulta niveles JLPT estimados y rangos de frecuencia, y permite crear tres vistas de lección. Voy a mostrar la versión que funciona sin descargas, con palabras previamente separadas». |
| 1:40–4:15 | Terminal; pasos exactos abajo | Ejecuta el programa y explica cada resultado mientras aparece. Usa el ejemplo original incluido en el repositorio. |
| 4:15–5:45 | Diapositiva 4 y `docs/uml-lecciones.png`; después código | «`Leccion` es abstracta porque una lección genérica no sabe qué material producir. Guarda canción, nivel objetivo, palabras y kanji. Las tres hijas sobrescriben `crearMaterial()` y `getObjetivo()`. En `Main`, las tres se guardan en un `Leccion[]`; el ciclo llama el mismo método sin preguntar el tipo». Muestra el constructor y atributos `private` de `Leccion.java`, una implementación hija y el arreglo en `Main.java`. |
| 5:45–6:35 | `docs/uml-analisis.png` e `Informe.java`; luego `docs/uml-filtros.png` si alcanza | «`Informe` organiza las palabras en una matriz `Celda[6][6]`: filas por nivel y columnas por banda de frecuencia. Cada posición es un objeto consultable. La búsqueda usa `contains()` sobre texto normalizado; los filtros también forman una jerarquía `Criterio[]`». |
| 6:35–7:15 | Diapositiva 5, maqueta | «Esta es la maqueta pedida para la siguiente etapa. Propongo Swing: entrada de letra a la izquierda y vocabulario, cuadrícula y lecciones a la derecha. Hoy la app funciona enteramente en consola. La ventana futura llamaría a las clases de servicio existentes». |
| 7:15–8:00 | Diapositiva 6, fuentes y cierre | «OpenJLPT aporta etiquetas comunitarias de vocabulario; Leeds aporta rangos de frecuencia de palabras de su corpus. No son una certificación oficial de dificultad ni frecuencia propia de las canciones. En modo manual no hay lectura contextual para cada palabra. El siguiente paso para Jikanle es probar el informe con una persona que prepare clases y ajustar las vistas a su trabajo real». |

## Pasos exactos para la demo en vivo

Desde la raíz del repositorio, escribe:

```bash
bash run.sh --segmented
```

Luego introduce esta secuencia **a mano**, dejando tiempo para explicar cada pantalla:

| Escribe | Qué aparece y qué decir |
|---|---|
| `2` y `examples/manual.txt` | Carga el texto original `私 は 歌う / 君 は 歌う / 夢 愛 空`. El resumen da **7 palabras únicas y 9 apariciones**. |
| `3` | Repite el resumen. «Únicas evita contar dos veces el mismo vocabulario; apariciones conserva sus repeticiones». Los filtros top son acumulados: top 100 está incluido en top 1.000. |
| `4` y luego `1` | Filtra N5; debe aparecer `歌う` con **2 apariciones**. «Una etiqueta ausente se presenta como sin clasificación». |
| `4`, luego `11`, luego `歌` | Busca una parte del lema. «El buscador usa métodos de `String`, como `contains()`». |
| `5`, luego fila `1`, columna `3` | Muestra la matriz y consulta la celda N5 / rango 1.001–5.000. Aparece `歌う`. «La matriz contiene objetos `Celda`, no solo números impresos». |
| `7`, luego `5` | Muestra `LeccionVocabulario`, `LeccionKanji` y `LeccionRepaso` para N5. «Las tres parten del mismo informe y producen material diferente». |
| `0` | Cierra la sesión y muestra el acumulado. |

Si te equivocas al teclear, vuelve al menú y repite el paso; no hace falta reiniciar la grabación. La lectura `?` en el modo manual es esperada: el archivo contiene palabras separadas y sin lectura. La segmentación automática usa Kuromoji, pero su prueba está pendiente mientras falten las dependencias.

## Puntos de POO para responder preguntas

- **Encapsulación:** los atributos de `Leccion` son `private`; el constructor valida título, informe y nivel. `Palabra.registrarAparicion()` controla su contador.
- **Abstracción y herencia:** `Leccion` reúne datos comunes y exige que cada hija defina objetivo y material. La jerarquía representa productos educativos distintos, no tipos arbitrarios de kanji.
- **Polimorfismo:** `Leccion[]` almacena las tres hijas y `for (Leccion leccion : catalogo)` llama `crearMaterial()` según el objeto real. No hay un `if` que pregunte el subtipo.
- **Arreglos y matriz:** `Palabra[]` almacena el vocabulario; `Celda[][]` organiza las consultas por nivel y frecuencia. El código propio de esta entrega no usa `ArrayList` ni `HashMap`.
- **Relaciones:** una `Leccion` contiene una `Cancion` y referencias a `Palabra[]` y `Kanji[]`; un kanji se identifica dentro de palabras, pero no hereda de `Palabra`.

## Después de grabar

Reproduce el video completo, confirma que dure **menos de 10 minutos**, que se oiga la voz y que se lean el terminal y el UML. Sube el video y copia su **enlace directo** (no solo el enlace al canal) al principio del PDF, encima del repositorio. Revisa el PDF final y la página de contribuciones antes de entregarlo en Moodle.
