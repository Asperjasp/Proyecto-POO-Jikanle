# Ejercicio guiado: priorizar palabras para repasar

La app ya construye tres tipos de lección desde una canción. Tu parte es pequeña y tiene un resultado visible: **mostrar primero las palabras que más se repiten en la lección de repaso**.

1. Prueba la versión actual: `bash run.sh --segmented --file examples/manual.txt` muestra el análisis; para ver las lecciones usa `bash run.sh --segmented`, pega una letra y escoge la opción 7. Elige un nivel que tenga palabras clasificadas.
2. Abre `src/modelo/LeccionRepaso.java`. Encuentra `crearMaterial()` y el comentario `EJERCICIO PARA EL ESTUDIANTE`.
3. Ese método ya excluye palabras con una sola aparición. Modifícalo para ordenar las palabras restantes de **mayor a menor** según `getApariciones()`. Usa un arreglo de `Palabra`, dos ciclos y un intercambio; no uses `ArrayList` ni `HashMap`.
4. El caso de empate puede conservar el orden original. Evita modificar el arreglo devuelto por `getPalabras()` fuera de este método.
5. Ejecuta `bash scripts/test-exercise.sh`. La prueba falla antes de tu cambio a propósito y debe pasar después. También ejecuta `bash scripts/test.sh` para comprobar que el resto sigue funcionando.

Caso de prueba: si `猫` aparece dos veces, `歌う` tres y `空` una, la lección debe mostrar primero `歌う · 3 veces`, después `猫 · 2 veces`; `空` se omite. El programa base ya funciona sin el ordenamiento; este ejercicio no bloquea su ejecución.

Pistas, en orden:

- `getPalabras()` ya entrega un arreglo; puedes crear otro de longitud igual y guardar solo las palabras repetidas.
- Para comparar dos objetos `Palabra`, usa `getApariciones()`.
- Intercambia dos posiciones con una variable temporal `Palabra temporal`.
- Crea las cadenas de salida **después** de ordenar los objetos.

Para explicarlo en clase, intenta responder con tus propias palabras:

1. ¿Por qué `LeccionRepaso` puede ir dentro de un `Leccion[]` junto a los otros dos tipos?
2. ¿Qué método se llama cuando el menú ejecuta `leccion.crearMaterial()`?
3. ¿Por qué `Leccion` tiene `Palabra[]` y `Kanji[]` como atributos en vez de hacer que `Palabra` herede de `Kanji`?
4. ¿De dónde sale el nivel N5 de una palabra y por qué no equivale a un nivel N5 del kanji que contiene?

Si quieres un segundo paso después de terminar, cambia el texto del repaso para incluir la lectura entre corchetes. Es una mejora pequeña que puedes comprobar en la consola.
