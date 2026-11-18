# Ruta de aprendizaje: notebooks del curso → LyricLab

El [repositorio oficial del profesor](https://github.com/dherreraal/object_oriented_programming) tiene notebooks Java organizados por `Clase_01` a `Clase_11` al momento de esta consulta (22-10-2026). Ábrelos en Google Colab como indica su README. El objetivo es estudiar un concepto, encontrarlo en el código y cambiar una pequeña parte que puedas justificar. No copies los ejemplos del curso como si fueran una funcionalidad propia.

| Notebook del profesor | Concepto | Busca aquí | Práctica corta |
|---|---|---|---|
| [Clase 01: variables y tipos](https://github.com/dherreraal/object_oriented_programming/blob/main/Clase_01/01_POO_Intro_Variables_Tipos.ipynb) | `String`, `int`, variables | `Palabra.java` | Explica por qué `nivel` es `int` y `lema` es `String`. |
| [Clase 02: Scanner y constantes](https://github.com/dherreraal/object_oriented_programming/blob/main/Clase_02/02_POO_Scanner_Constantes.ipynb) | entrada de consola | `Main.java`, `Cancion.java` | Encuentra `Scanner`, `linea()` y `MAX_CARACTERES`. |
| [Clase 04: clases y objetos](https://github.com/dherreraal/object_oriented_programming/blob/main/Clase_04/04_POO_Clases_Objetos.ipynb) | constructor, atributos y objetos | `Cancion.java`, `Kanji.java` | Crea en papel `new Cancion("Ensayo", "歌う")` y describe su estado. |
| [Clase 05: funciones y parámetros](https://github.com/dherreraal/object_oriented_programming/blob/main/Clase_05/05_POO_Funciones_Parametros.ipynb) | métodos, entradas y retorno | `Lexico.java`, `Informe.java` | Sigue `buscarNivel(lema, lectura)` hasta su valor devuelto. |
| [Clase 06: selección](https://github.com/dherreraal/object_oriented_programming/blob/main/Clase_06/06_POO_Estructuras_Seleccion.ipynb) | `if` y validaciones | `Cancion.java`, `Analizador.java` | Prueba letra vacía y explica qué condición la rechaza. |
| [Clase 07: switch](https://github.com/dherreraal/object_oriented_programming/blob/main/Clase_07/07_POO_Estructuras_Complementarias_Switch.ipynb) | menú | `Main.java` | Sigue la opción 7 desde `switch` hasta `leccion.crearMaterial()`. |
| [Clases 08 y 09: ciclos](https://github.com/dherreraal/object_oriented_programming/tree/main/Clase_08) | `while` y `for` | `Main.java`, `Analizador.java`, `Leccion.java` | Explica por qué se repite el menú y cómo se recorre `Palabra[]`. |
| [Clase 10: objetos de nuevo](https://github.com/dherreraal/object_oriented_programming/blob/main/Clase_10/10_POO_Objects_Revisited.ipynb) | relaciones entre objetos | `Informe.java`, `Leccion.java` | Dibuja quién **contiene** a `Cancion`, `Palabra[]` y `Kanji[]`. |
| [Clase 11: Strings](https://github.com/dherreraal/object_oriented_programming/blob/main/Clase_11/11_POO_Strings.ipynb) | búsqueda y formato | `CriterioTexto.java`, `Palabra.java` | Busca `contains`, `toLowerCase` y `String.format`. |

Los nombres de esos notebooks indican el tema. **Arreglos, matrices, herencia y polimorfismo** son requisitos de Entrega 2, pero no aparecen como notebooks dedicados en las once carpetas consultadas. Para ellos usa la guía del proyecto y los ejemplos que publique después el profesor; en este repositorio estudia `Palabra[]`, `Celda[][]` y `Leccion[]` en ese orden.

## Cómo se construye una clase Java aquí

Cada clase está en su propio archivo y declara un paquete: `src/modelo/Leccion.java` comienza con `package modelo;`. Su constructor establece el estado inicial. Los atributos `private` protegen ese estado; los getters permiten consultarlo. Los métodos hacen el trabajo del objeto. `extends Leccion` significa que una subclase hereda la estructura común y sobrescribe `crearMaterial()`.

`scripts/build.sh` pasa todos los archivos `.java` a `javac --release 17` y escribe `.class` en `build/classes`. `run.sh` lanza `app.Main`; Java carga las clases compiladas desde el classpath. Si editas un `.java`, ejecutar `bash run.sh --segmented` recompila antes de abrir el menú. Comprueba la versión con `java -version` y la del compilador con `javac -version`.

## Tres ciclos de práctica de 30–45 minutos

1. **Entender:** ejecuta `bash scripts/demo.sh`; dibuja el flujo `Cancion → Token → Palabra → Informe → Leccion`. Localiza en el código quién crea cada objeto y qué método cambia su estado.
2. **Modificar:** completa [el ejercicio de `LeccionRepaso`](ejercicio.md). Mira el fallo esperado de `bash scripts/test-exercise.sh`, cambia un método, ejecuta ambas suites y explica por qué ahora ordena correctamente.
3. **Explicar:** sin leer este documento, cuenta en voz alta el ejemplo `歌う` repetido dos veces. Describe el resultado en el filtro N5, en la matriz y en la lección. Después graba el video de práctica siguiendo [el guion](demo-y-video.md).

Haz commits pequeños de **tus cambios reales**, por ejemplo después del ejercicio y después de editar la documentación. En un equipo, cada persona debe construir y explicar una pieza distinta; el historial de Git debe reflejarlo. Antes de integrar a Jikanle, valida con alguien que prepara lecciones qué información realmente necesita. Este prototipo guarda datos locales y no cambia el backend de la empresa.

## Preguntas para defender el diseño

- ¿Qué cambia entre `LeccionVocabulario`, `LeccionKanji` y `LeccionRepaso` aunque compartan el mismo padre?
- ¿Por qué un `Kanji` está contenido en una lección y no hereda de `Palabra`?
- ¿Qué significa `Sin JLPT` y qué no significa?
- ¿Por qué el top 100 se incluye en el top 1.000, mientras cada palabra ocupa una sola celda de la matriz?
- ¿Qué servicio usaría una futura ventana Swing para calcular un informe sin rehacer la lógica?
