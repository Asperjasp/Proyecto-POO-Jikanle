# Jikanle LyricLab — Entrega 2, Equipo 8

Video específico: **pendiente de publicación** ([canal previsto](https://www.youtube.com/@jikanle))  
Repositorio: https://github.com/Asperjasp/Proyecto-POO-Jikanle  
Integrante actual: **Alejandro Sánchez Poveda**, asanchezpo@unal.edu.co. Modalidad individual por confirmar con el docente.

## Objetivo y cliente

Ayudar al equipo educativo de Jikanle a identificar vocabulario presente en una letra japonesa y consultar su nivel JLPT aproximado y frecuencia en un corpus. Un integrante del proyecto pertenece a Jikanle; la hipótesis concreta es reducir consultas manuales al preparar contenido. Aún falta validar con la persona que diseñará las lecciones si este informe responde a su flujo real. No se afirma que haya ocurrido una entrevista.

## Requisitos funcionales implementados

1. Introducir texto pegado o leer un archivo UTF-8.
2. Analizar palabras y agrupar repeticiones por lema y lectura.
3. Informar cantidades de palabras únicas, apariciones y porcentajes por nivel.
4. Filtrar por JLPT, top de frecuencia y subcadena.
5. Dibujar `Celda[6][6]` y consultar sus palabras por coordenadas.
6. Mostrar acumulados de sesión al salir.
7. Crear vistas previas de lecciones de vocabulario, kanji en contexto y repaso según el nivel elegido.

## Requisitos no funcionales

Java 17, ejecución por consola, atributos privados, paquetes separados, grupos de objetos en arreglos, sin `ArrayList` ni `HashMap` en código propio. Archivos UTF-8. Máximo 50.000 caracteres por análisis. Sin envío de letras por red. La segmentación automática depende de una biblioteca pública externa, cuya aceptación en el curso queda por confirmar.

## Historias y aceptación

| Historia | Criterio de aceptación | Estado |
|---|---|---|
| Como editor, quiero analizar una letra para preparar vocabulario. | Texto válido produce un informe; entrada vacía se rechaza sin cerrar el menú. | Verificado en modo manual; integración automática pendiente. |
| Como editor, quiero distinguir repeticiones de vocabulario nuevo. | Una palabra repetida dos veces cuenta como una única y dos apariciones. | Verificado. |
| Como editor, quiero consultar un nivel para escoger palabras. | El filtro N5 devuelve solo las entradas identificadas como N5; las desconocidas se separan. | Verificado. |
| Como editor, quiero consultar vocabulario común. | Top 1.000 acepta rangos 1–1.000, excluye rango desconocido e incluye top 100. | Verificado. |
| Como editor, quiero explorar una cuadrícula. | Cada palabra ocupa una celda; consultar coordenadas muestra sus palabras; coordenadas inválidas producen un mensaje. | Verificado. |
| Como editor, quiero buscar una parte de una palabra. | La búsqueda consulta lema, lectura y forma observada sin distinguir mayúsculas. | Verificado. |
| Como docente, quiero material de una canción para un nivel. | La misma canción produce tres vistas didácticas y cada una selecciona solo palabras del nivel elegido. | Verificado. |

## Reglas del negocio

- No asignar una categoría inventada a palabras ausentes o ambiguas: quedan sin clasificación.
- Contar todas las repeticiones para cobertura, pero solo un par lema/lectura para vocabulario único.
- No mezclar los top acumulados con las bandas excluyentes de la cuadrícula.

## POO y UML

Los diagramas de clases actualizados se dividen para que sean legibles: [lecciones y herencia](uml-lecciones.png), [análisis y matriz](uml-analisis.png) y [filtros](uml-filtros.png). Sus archivos `.dot` permiten modificarlos con Graphviz. El [UML Mermaid](clases.mmd) ofrece una vista conjunta.

| Concepto | Clase y razón |
|---|---|
| Clases y objetos | `Cancion`, `Palabra`, `Informe` y `Leccion` representan conceptos distintos del trabajo editorial; `Analizador` coordina la operación. |
| Encapsulación | Los atributos son `private`; `Cancion` valida sus datos y `Palabra.registrarAparicion()` controla el cambio de estado. |
| Abstracción y herencia | `Leccion` reúne estado común; `LeccionVocabulario`, `LeccionKanji` y `LeccionRepaso` sobrescriben `getObjetivo()` y `crearMaterial()` porque producen material diferente. |
| Polimorfismo | `Main` recorre un `Leccion[]` mixto y llama `crearMaterial()` sin comprobar el tipo; el catálogo `Criterio[]` usa el mismo principio para filtros. |
| Relaciones | `Analizador` usa `Lexico` y `Segmentador`; `Informe` crea y conserva sus 36 objetos `Celda` y referencias a `Palabra`. `Kanji` se relaciona con palabras, no hereda de ellas. |
| Arreglos y matriz | `Palabra[]` guarda entradas únicas y `Celda[6][6]` cruza nivel JLPT con bandas de frecuencia. |
| Strings y paquetes | `CriterioTexto` usa `toLowerCase()` y `contains()` para buscar; `Palabra` usa `String.format()`. Los paquetes separan menú, modelo, servicios, datos e integración. |

La jerarquía principal es `Leccion`, con tres subclases que se guardan juntas en `Leccion[]`. `Criterio` aporta una segunda jerarquía. Ver [diseño y decisiones](diseno.md) para ejemplos de código y límites del modelo.

## Pendientes de la entrega académica

- Acordar con el docente el uso de la biblioteca externa. Presentar `Leccion[]` como catálogo polimórfico de productos educativos.
- Ejecutar la prueba de Kuromoji tras instalar las dependencias.
- Verificar que el código esté publicado en el repositorio y agregar el enlace directo del video.
- Mostrar la maqueta Swing incluida en `slides/presentacion.html` durante el video; todavía no se implementa GUI.
- Revisar el [PDF de Equipo 8](../output/pdf/POO_Proy_Entrega_2_Equipo_8.pdf) y grabar video de máximo diez minutos con demo real y explicación de POO.
- Completar contribuciones y nota individual acordada de 0 a 5; mantener commits reales de todos.

Este prototipo es de E2 y no sirve como Entrega 1 estricta: usa arreglos. No se afirma que constituya una entrega académica completa.
