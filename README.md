# Jikanle LyricLab · AppLab · Entrega 3

**Equipo 8** · Alejandro Sánchez Poveda · asanchezpo@unal.edu.co

Universidad Nacional de Colombia · Programación Orientada a Objetos 2026-2

[Repositorio](https://github.com/Asperjasp/Proyecto-POO-Jikanle)

LyricLab ayuda a preparar una clase de japonés a partir de una canción. El editor puede localizar palabras repetidas, comparar su nivel JLPT estimado con su frecuencia en un corpus y preparar ejercicios de vocabulario, kanji en contexto y repaso.

## Inicio rápido

Se necesita un JDK 17 o superior con Swing, un escritorio gráfico y una fuente con caracteres japoneses (por ejemplo, Noto Sans CJK JP). Desde la raíz del repositorio, en Linux o macOS con Bash, ejecuta

```bash
bash run.sh
```

En un IDE con JDK 17, marca `src` como raíz de fuentes, excluye `src/integracion` si faltan los JAR opcionales y ejecuta `app.Main` sin argumentos con la carpeta del proyecto como directorio de trabajo. Las rutas de datos son relativas a esa carpeta.

1. Pulsa **Ejemplo** y **Analizar y guardar**. El ejemplo funciona sin internet y utiliza los diccionarios de `data/`.
2. **Resumen** muestra 7 palabras únicas y 9 apariciones. Las partículas también cuentan. Los filtros Top 100, 1.000, 5.000 y 10.000 se acumulan.
3. En **Vocabulario**, filtra por JLPT N5 o escribe `歌` y pulsa **Buscar**. El verbo `歌う` aparece dos veces. Quita el filtro y borra la búsqueda para volver a ver todo.
4. En **Cuadrícula**, pulsa la celda N5 de la columna 1.001–5.000. Cada palabra ocupa una sola de las 36 celdas. El rango de `歌う` es 4.671.
5. En **Lecciones**, selecciona N5. Las tres vistas muestran el vocabulario, el carácter `歌` en su palabra y el repaso por número de apariciones.
6. Cierra la ventana y vuelve a abrirla. Se restaura el último análisis guardado. El selector **Historial local** y **Ver** recuperan otros análisis. Los contadores de sesión se reinician.

El botón **Analizar y guardar** conserva título, texto y modo en `datos/historial.properties` (UTF-8, excluido de Git). La aplicación recalcula el informe al abrir la canción. El contenido editado sin analizar aún no se guarda. Los errores se muestran en ventanas.

## Introducir otra letra

Pega la letra y escribe un título, o pulsa **Abrir .txt** para leer un archivo UTF-8. El máximo por canción es 50.000 caracteres. El **modo manual** requiere palabras separadas por espacios y en forma de diccionario. No proporciona lectura contextual. El ejemplo original está en [manual.txt](examples/manual.txt).

Para procesar japonés continuo, instala una vez los JAR opcionales de Lucene Kuromoji con acceso a Maven Central y `curl`. Vuelve a abrir la aplicación y marca **Texto continuo con Kuromoji**. Puedes probar [automatic.txt](examples/automatic.txt).

```bash
bash scripts/setup.sh
bash scripts/test.sh
bash run.sh
```

Las etiquetas JLPT de OpenJLPT son comunitarias. Las coincidencias dudosas pueden quedar sin clasificación. Los rangos de Leeds corresponden a palabras del corpus. El nivel de una palabra no determina la dificultad de toda la canción ni la de un kanji aislado. Consulta [procedencia y licencias](docs/fuentes.md) y [procesamiento](docs/procesamiento.md).

## Verificación

```bash
bash scripts/test.sh
```

La suite cubre el núcleo, el orden del repaso, la consola y los paneles Swing. Activa controles reales de Swing sin mostrar una ventana, guarda capturas PNG en `build/` y comprueba la reapertura con un historial temporal. La prueba opcional de Kuromoji se ejecuta solo si están instalados sus JAR. La consola de las entregas anteriores sigue disponible con `bash run.sh --segmented` (manual), `bash run.sh --auto` (Kuromoji) y `bash scripts/demo.sh` (ejemplo automático del menú manual).

## Diseño

| Paquete | Responsabilidad |
|---|---|
| `app` e `interfaz` | Arranque, formulario, tablas, botones, mensajes y navegación Swing. |
| `servicio` | `Biblioteca` coordina el historial y las consultas. `Analizador` usa un `HashMap` por lema y lectura y un `ArrayList` en orden de aparición. |
| `modelo` | `Informe` y `Celda` implementan `GrupoPalabras`. Las subclases de `Leccion` y `Criterio` aportan comportamientos polimórficos. |
| `persistencia` y `excepciones` | `ArchivoCanciones` lee y guarda archivos. `LetraInvalidaException` identifica errores de entrada. |
| `datos` e `integracion` | Léxico local y adaptador opcional de Kuromoji. |

[UML del escritorio y los servicios](docs/uml-final.png) · [UML de análisis](docs/uml-analisis.png) · [Lecciones](docs/uml-lecciones.png) · [Filtros](docs/uml-filtros.png) · [Temario](docs/aprendizaje.md) · [Ejercicio de repaso](docs/ejercicio.md)

La [maqueta](slides/presentacion.html) y el [guion de consola](docs/guion-video-entrega2.md) corresponden a la Entrega 2. En la versión final el editor sigue a la izquierda y las consultas se distribuyen en cuatro pestañas a la derecha.
