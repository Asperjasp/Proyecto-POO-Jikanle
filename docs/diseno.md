# Diseño POO para Jikanle

## Cliente y utilidad

Cliente propuesto: equipo de contenido educativo de Jikanle. Su tarea es escoger canciones y preparar vocabulario para experiencias de aprendizaje de japonés. El prototipo ayuda a explorar cobertura de vocabulario; no declara automáticamente que una canción sea adecuada para cierto nivel.

Contexto consultado, sin modificarlo: `../Jikanle_Business/AGENTS.md`, `STATUS.md`, `Docs/Project-Context/Jikanle_Founders_Brief_v0.1.md` y `Jikanle_Website_Product_Brief_v0.2.md`. Los documentos conectan música, vocabulario y continuidad de aprendizaje, y priorizan idiomas asiáticos. El analizador puede ser una herramienta local de preparación de contenido. La integración con productos existentes queda para después de validar su utilidad.

## ¿Kanji debería ser la clase padre?

Un componente de un kanji **forma parte** del kanji; no es una especialización de él. Una palabra **contiene** cero o más kanji; tampoco es una especialización de kanji. Frecuencia, número de trazos y nivel son valores, no subclases con comportamiento distinto.

Por eso no se propone `Palabra extends Kanji`, `Componente extends Kanji` ni `KanjiN5 extends Kanji`. La versión actual crea un objeto `Kanji` por carácter distinto en las palabras de la lección, y cada uno referencia las palabras donde aparece. Para agregar fuentes externas de componentes más adelante, la relación conceptual completa sería:

```mermaid
classDiagram
    Palabra "1" o-- "0..*" Kanji : contiene
    Kanji "1" o-- "0..*" ComponenteKanji : tiene
    class Kanji {
        -String simbolo
        -String[] lecturasOn
        -String[] lecturasKun
        -int rangoFrecuencia
        -String fuenteFrecuencia
        -ComponenteKanji[] componentes
    }
    class ComponenteKanji {
        -String simbolo
        -String fuente
    }
```

`Palabra` y `Kanji` **sí existen**; la asociación se construye al crear una `Leccion`. `ComponenteKanji` y los atributos de lectura/rango mostrados son **diseño futuro**. Se usa `String` para el símbolo, porque algunos caracteres Unicode necesitan más de un `char` de Java. Un componente visual no tiene por qué ser un kanji independiente ni uno de los 214 radicales clásicos.

Ejemplo conceptual: `時間` contiene `時` y `間`. Cada kanji puede tener sus propios componentes y su rango de frecuencia; el rango de la palabra `時間` se calcula con otra lista. Un `Kanji` puede aparecer en muchas palabras, por lo que no es propiedad exclusiva de una sola.

## Clase padre principal: Leccion

`Leccion` es abstracta y contiene una `Cancion`, un nivel objetivo N1–N5, las `Palabra[]` clasificadas a ese nivel y los `Kanji[]` encontrados en esas palabras. Las tres subclases crean **materiales diferentes** a partir del mismo análisis:

| Subclase | `crearMaterial()` |
|---|---|
| `LeccionVocabulario` | Lista lemas, lecturas y rango de corpus para reconocer palabras. |
| `LeccionKanji` | Lista caracteres encontrados y las palabras que los contienen, para reconocerlos en contexto. |
| `LeccionRepaso` | Lista solo palabras que aparecen al menos dos veces en la canción. |

El menú crea un `Leccion[]` con una instancia de cada subtipo y llama `leccion.crearMaterial()` al recorrerlo. No pregunta por el tipo de lección. Esta es la jerarquía que recomendaría presentar al docente: cada subtipo responde a una tarea educativa real de Jikanle. El nivel de la lección es el **nivel de las palabras seleccionadas**; no se deduce de ello el nivel JLPT de cada kanji.

El método de repaso tiene un [ejercicio opcional](ejercicio.md) para ordenar las palabras repetidas. La funcionalidad base ya está implementada.

## Otra jerarquía que reutiliza el análisis

También existe la clase abstracta **`Criterio`**, que representa las distintas consultas que hace el editor de contenido:

| Subclase | Implementación de `acepta(Palabra)` |
|---|---|
| `CriterioNivel` | Comprueba un nivel JLPT exacto, o ausencia de clasificación. |
| `CriterioFrecuencia` | Comprueba un rango positivo menor o igual al límite. |
| `CriterioTexto` | Busca una subcadena en lema, lectura o primera forma observada. |

El menú conserva un `Criterio[]` con objetos de las tres clases. `Informe.filtrar()` y `contarApariciones()` llaman a `criterio.acepta(palabra)` sin `instanceof`, sin preguntar la clase y sin seleccionar algoritmos mediante tipos. Cada criterio tiene comportamiento diferente y todos sirven para la operación principal.

```java
Criterio[] catalogo = {
    new CriterioNivel(5),
    new CriterioFrecuencia(1000),
    new CriterioTexto("歌")
};
for (Criterio criterio : catalogo) {
    Palabra[] resultado = informe.filtrar(criterio);
    // Presentar resultado.
}
```

La jerarquía `Criterio` facilita filtros sin duplicar lógica; para la presentación académica la de `Leccion` comunica mejor el valor pedagógico.

## Separación de responsabilidades

- `Cancion`: valida título, letra y límite de tamaño.
- `Segmentador`: transforma texto en `Token[]`; el adaptador Kuromoji lematiza y obtiene lecturas.
- `Lexico`: consulta datasets locales y deja explícitas las coincidencias desconocidas o ambiguas.
- `Analizador`: agrupa apariciones por lema y lectura, clasifica y acumula el resumen de sesión.
- `Informe`: responde consultas y construye `Celda[][]`.
- `Leccion`: conserva canción, nivel y vocabulario del análisis; sus tres subclases producen materiales distintos.
- `Kanji`: representa un carácter encontrado y las palabras de la lección que lo contienen, todavía sin datos de diccionario externo.
- `Main`: lee con `Scanner`, mantiene el menú con `switch` y presenta resultados.

Para la entrega final se podrá construir una GUI que llame estos servicios. La GUI no necesita duplicar los cálculos.
