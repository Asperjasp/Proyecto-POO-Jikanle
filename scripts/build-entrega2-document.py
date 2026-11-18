#!/usr/bin/env python3
"""Build an editable Entrega 2 report and render it separately to PDF."""

from pathlib import Path
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT
from docx.oxml import OxmlElement
from docx.oxml.ns import qn

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "output" / "word"
OUT.mkdir(parents=True, exist_ok=True)
DOCX = OUT / "POO_Proy_Entrega_2_Equipo_8.docx"
VIOLET = RGBColor(91, 47, 150)
GRAY = RGBColor(75, 75, 75)


def shade(cell, fill):
    shd = OxmlElement("w:shd")
    shd.set(qn("w:fill"), fill)
    cell._tc.get_or_add_tcPr().append(shd)


def field(paragraph, instruction):
    run = paragraph.add_run()
    for kind, value in (("begin", None), (None, instruction), ("separate", None), ("end", None)):
        element = OxmlElement("w:instrText" if kind is None else "w:fldChar")
        if kind is None:
            element.set(qn("xml:space"), "preserve")
            element.text = value
        else:
            element.set(qn("w:fldCharType"), kind)
        run._r.append(element)


def title(doc, text):
    doc.add_heading(text, level=1)


def bullet(doc, text):
    doc.add_paragraph(text, style="List Bullet")


def image(doc, filename, caption, width=6.7):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.add_run().add_picture(str(ROOT / "docs" / filename), width=Inches(width))
    p = doc.add_paragraph(caption)
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    for run in p.runs:
        run.italic = True
        run.font.size = Pt(8)


doc = Document()
section = doc.sections[0]
section.top_margin = Inches(.7)
section.bottom_margin = Inches(.67)
section.left_margin = Inches(.73)
section.right_margin = Inches(.73)
section.header_distance = Inches(.28)
section.footer_distance = Inches(.3)
styles = doc.styles
styles["Normal"].font.name = "Liberation Sans"
styles["Normal"].font.size = Pt(9.4)
styles["Normal"].paragraph_format.space_after = Pt(5)
styles["Normal"].paragraph_format.line_spacing = 1.08
styles["Title"].font.name = "Liberation Sans"
styles["Title"].font.size = Pt(20)
styles["Title"].font.bold = True
styles["Title"].font.color.rgb = RGBColor(0, 0, 0)
styles["Title"].paragraph_format.space_after = Pt(5)
title_ppr = styles["Title"]._element.get_or_add_pPr()
for border in title_ppr.findall(qn("w:pBdr")):
    title_ppr.remove(border)
for name, size in (("Heading 1", 12), ("Heading 2", 10)):
    styles[name].font.name = "Liberation Sans"
    styles[name].font.size = Pt(size)
    styles[name].font.bold = True
    styles[name].font.color.rgb = VIOLET
    styles[name].paragraph_format.space_before = Pt(9)
    styles[name].paragraph_format.space_after = Pt(4)

header = section.header.paragraphs[0]
header.text = "Universidad Nacional de Colombia  |  Programación Orientada a Objetos 2026-2"
header.runs[0].font.size = Pt(8)
header.runs[0].font.color.rgb = GRAY
footer = section.footer.paragraphs[0]
footer.alignment = WD_ALIGN_PARAGRAPH.RIGHT
footer.add_run("Jikanle LyricLab  |  Entrega 2  |  Equipo 8  |  Página ")
field(footer, "PAGE")
for run in footer.runs:
    run.font.size = Pt(8)
    run.font.color.rgb = GRAY

doc.add_paragraph("Jikanle LyricLab", style="Title")
p = doc.add_paragraph("Catálogo de vocabulario japonés  |  Entrega 2  |  Equipo 8")
p.runs[0].font.bold = True
p.runs[0].font.color.rgb = VIOLET
doc.add_paragraph("Video específico: pendiente de publicar y agregar el enlace")
doc.add_paragraph("Repositorio: https://github.com/Asperjasp/Proyecto-POO-Jikanle")
doc.add_paragraph("Canal previsto para el video: https://www.youtube.com/@jikanle")
doc.add_paragraph("Integrante actual: Alejandro Sánchez Poveda  |  asanchezpo@unal.edu.co")
doc.add_paragraph("Estado: documento en preparación; faltan el video directo y la nota de contribución.")

title(doc, "Cliente y problema")
doc.add_paragraph(
    "Jikanle es el cliente propuesto. Al preparar una lección con una canción japonesa, el editor "
    "de contenido necesita separar palabras, identificar repeticiones y revisar un nivel JLPT "
    "aproximado y la frecuencia de cada palabra. LyricLab produce un informe inicial para esa "
    "revisión. La persona que prepara las lecciones debe validar su utilidad."
)
title(doc, "Objetivo y alcance")
doc.add_paragraph(
    "Permitir que un editor analice texto japonés en consola, filtre palabras por nivel, frecuencia "
    "o texto y consulte una matriz nivel por banda de frecuencia. A partir del mismo informe, "
    "genera vistas previas de tres tipos de lección. No asigna automáticamente un nivel global a la canción."
)
title(doc, "Requisitos implementados")
for item in (
    "Ingresar una letra pegada o un archivo UTF-8; mostrar errores de entrada y resumen de sesión.",
    "Contar apariciones y pares únicos lema más lectura; clasificar N5 a N1 o Sin JLPT.",
    "Filtrar por nivel, top 100, 1.000, 5.000 y 10.000, o buscar parte del lema o lectura.",
    "Mostrar Celda[6][6] en consola y consultar palabras por fila y columna.",
    "Crear LeccionVocabulario, LeccionKanji y LeccionRepaso en un mismo Leccion[].",
):
    bullet(doc, item)
title(doc, "Requisitos no funcionales")
doc.add_paragraph(
    "Java 17 o superior; código propio organizado en paquetes y basado en arreglos, sin ArrayList "
    "ni HashMap; una clase por archivo; atributos privados; entrada UTF-8; máximo 50.000 caracteres "
    "por análisis. La interfaz de esta entrega es de consola."
)

doc.add_page_break()
title(doc, "Historias implementadas y criterios de aceptación")
rows = [
    ("Como editor, quiero analizar una letra para elegir vocabulario.", "Una entrada válida produce informe y una vacía se rechaza sin cerrar el menú."),
    ("Como editor, quiero distinguir repeticiones de palabras nuevas.", "Dos apariciones de la misma entrada cuentan como dos apariciones y una única."),
    ("Como editor, quiero filtrar por nivel y frecuencia.", "N5 muestra sus entradas; top 1.000 incluye rangos 1 a 1.000 y excluye los desconocidos."),
    ("Como editor, quiero buscar una parte de la palabra.", "La búsqueda consulta lema, lectura y forma observada sin distinguir mayúsculas."),
    ("Como editor, quiero explorar la cuadrícula.", "Cada palabra ocupa una celda; coordenadas inválidas muestran un error; la consulta lista su contenido."),
    ("Como docente, quiero preparar tres tipos de material.", "El mismo informe produce vistas de vocabulario, kanji en contexto y repaso para un nivel elegido."),
]
table = doc.add_table(rows=1, cols=2)
table.alignment = WD_TABLE_ALIGNMENT.CENTER
table.style = "Table Grid"
table.rows[0].cells[0].text = "Historia"
table.rows[0].cells[1].text = "Aceptación"
for cell in table.rows[0].cells:
    shade(cell, "EEE8F7")
    for run in cell.paragraphs[0].runs:
        run.bold = True
for left, right in rows:
    cells = table.add_row().cells
    cells[0].text = left
    cells[1].text = right
    for cell in cells:
        cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER

title(doc, "Reglas del negocio")
bullet(doc, "Si una entrada no tiene coincidencia JLPT inequívoca, queda Sin JLPT; no se inventa un nivel.")
bullet(doc, "Los top de frecuencia son acumulados; las columnas de la matriz representan intervalos excluyentes.")
bullet(doc, "El nivel de una lección corresponde a sus palabras seleccionadas; no clasifica cada kanji por JLPT.")

title(doc, "Por qué se usó cada concepto de POO")
for label, detail in (
    ("Clases y objetos", "Cancion, Palabra, Informe y Leccion representan elementos distintos del trabajo editorial. Analizador coordina la operación sin guardar el menú."),
    ("Encapsulación", "Los atributos son private. Cancion valida título y tamaño al construirse; Palabra cambia su contador con registrarAparicion()."),
    ("Abstracción y herencia", "Leccion reúne canción, nivel, palabras y kanji; sus tres subclases sobrescriben getObjetivo() y crearMaterial() con productos didácticos distintos."),
    ("Polimorfismo", "Main recorre Leccion[] y llama crearMaterial() sin preguntar el subtipo. Criterio[] hace lo mismo con acepta(Palabra) para filtros."),
    ("Asociación y composición", "Analizador usa Lexico y Segmentador; Informe contiene Cancion, Palabra[] y crea sus 36 objetos Celda."),
    ("Arreglos y matriz", "Palabra[] conserva entradas únicas; Celda[6][6] cruza nivel y banda de frecuencia para consultar una posición."),
    ("String y paquetes", "CriterioTexto usa toLowerCase() y contains(); Palabra usa String.format(). app, modelo, servicio, datos e integracion separan responsabilidades."),
):
    p = doc.add_paragraph()
    r = p.add_run(label + ": ")
    r.bold = True
    p.add_run(detail)

doc.add_page_break()
title(doc, "UML 1  Catálogo de lecciones")
doc.add_paragraph(
    "Leccion es la clase padre abstracta. Las flechas de triángulo vacío representan herencia. "
    "Los tres objetos se guardan en Leccion[] y responden a crearMaterial() según su subtipo."
)
image(doc, "uml-lecciones.png", "Figura 1. Jerarquía didáctica y objetos que cada lección utiliza.")
doc.add_paragraph(
    "LeccionVocabulario muestra lemas, lecturas y rango; LeccionKanji muestra cada carácter "
    "en palabras de la canción; LeccionRepaso incluye solo entradas con dos o más apariciones. "
    "Kanji se relaciona con Palabra: no hereda de ella."
)

doc.add_page_break()
title(doc, "UML 2  Flujo del análisis y cuadrícula")
doc.add_paragraph(
    "Main solo presenta el menú. Analizador usa Lexico y una variante de Segmentador, y crea "
    "Informe. Informe construye y conserva Celda[6][6]; cada celda reúne referencias a Palabra."
)
image(doc, "uml-analisis.png", "Figura 2. Clases de consola, servicio, datos, segmentación y matriz.")

doc.add_page_break()
title(doc, "UML 3  Filtros polimórficos")
image(doc, "uml-filtros.png", "Figura 3. Tres criterios que implementan acepta(Palabra) de distinta manera.")
doc.add_paragraph(
    "La opción de buscador es la funcionalidad opcional: CriterioTexto encuentra subcadenas "
    "en el lema, la lectura o la primera forma observada. Informe.filtrar(Criterio) recibe "
    "cualquier subtipo y llama acepta(Palabra)."
)
title(doc, "Pruebas y límites")
doc.add_paragraph(
    "bash scripts/test.sh aprobó 53 comprobaciones del núcleo y las pruebas de menú, filtros, "
    "cuadrícula y lecciones. La integración Kuromoji se omite mientras falten sus JAR. "
    "La demo sin dependencias exige palabras separadas y en forma de diccionario; por ello "
    "no demuestra segmentación automática de una letra normal."
)
title(doc, "Fuentes y producto creativo")
doc.add_paragraph(
    "OpenJLPT aporta niveles comunitarios y la lista Leeds aporta rangos de palabras. "
    "docs/fuentes.md y data/sources.json registran procedencia y licencias. "
    "La maqueta de la interfaz Swing para la Entrega Final está en slides/presentacion.html. "
    "Debe mostrarse dentro del video junto a una ejecución real y la explicación de POO."
)
title(doc, "Contribuciones y pendientes")
doc.add_paragraph(
    "Alejandro Sánchez Poveda: aporte concreto y nota de 0 a 5 por completar con evidencia. "
    "No hay otros integrantes informados. Faltan el enlace directo del video, verificar "
    "el código publicado en GitHub y la confirmación docente del trabajo individual."
)

doc.save(DOCX)
print(DOCX)
