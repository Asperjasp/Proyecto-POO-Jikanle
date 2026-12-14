# Ejercicio de repaso

En la Entrega 3, `LeccionRepaso.crearMaterial()` ya ordena las palabras de mayor a menor por apariciones y omite las que solo aparecen una vez. Verifica la implementación con `bash scripts/test-exercise.sh`.

## Práctica de cinco minutos

1. Predice el resultado para `猫` dos veces, `歌う` tres veces y `空` una vez, con las tres entradas marcadas como N5 en la prueba.
2. Lee la expresión lambda de `Arrays.sort`. Explica por qué compara primero el contador de `b` y después el de `a`.
3. Revisa `Leccion.getPalabras()`. Explica cómo protege el orden del informe cuando el repaso ordena su copia.
4. En una copia del método, reemplaza la lambda por dos ciclos y un intercambio. Conserva el orden original de los empates y ejecuta la prueba de nuevo.

El repaso debe presentar primero `歌う`, después `猫` y omitir `空`. La prueba construye objetos con niveles sintéticos para evaluar únicamente el orden.
