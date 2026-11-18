#!/usr/bin/env python3
"""Build editable Word and matching PDF drafts for AppLab Entrega 1."""

from pathlib import Path
import subprocess
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT
from docx.oxml import OxmlElement
from docx.oxml.ns import qn


ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "output" / "word"
OUT.mkdir(parents=True, exist_ok=True)
NAME = "POO_Proy_Entrega_1_Equipo_8"
DOCX = OUT / f"{NAME}.docx"
VIOLET = RGBColor(91, 47, 150)
GRAY = RGBColor(75, 75, 75)


def shade(cell, fill):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:fill"), fill)
    tc_pr.append(shd)


def add_field(paragraph, instruction):
    run = paragraph.add_run()
    begin = OxmlElement("w:fldChar")
    begin.set(qn("w:fldCharType"), "begin")
    text = OxmlElement("w:instrText")
    text.set(qn("xml:space"), "preserve")
    text.text = instruction
    separate = OxmlElement("w:fldChar")
    separate.set(qn("w:fldCharType"), "separate")
    value = OxmlElement("w:t")
    value.text = "1"
    end = OxmlElement("w:fldChar")
    end.set(qn("w:fldCharType"), "end")
    for part in (begin, text, separate, value, end):
        run._r.append(part)


def heading(doc, title):
    doc.add_heading(title, level=1)


def bullet(doc, text):
    doc.add_paragraph(text, style="List Bullet")


doc = Document()
section = doc.sections[0]
section.top_margin = Inches(.72)
section.bottom_margin = Inches(.68)
section.left_margin = Inches(.78)
section.right_margin = Inches(.78)
section.header_distance = Inches(.3)
section.footer_distance = Inches(.32)

styles = doc.styles
styles["Normal"].font.name = "Liberation Sans"
styles["Normal"].font.size = Pt(9.5)
styles["Normal"].paragraph_format.space_after = Pt(5)
styles["Normal"].paragraph_format.line_spacing = 1.1
styles["Title"].font.name = "Liberation Sans"
styles["Title"].font.size = Pt(21)
styles["Title"].font.bold = True
styles["Title"].font.color.rgb = RGBColor(0, 0, 0)
styles["Title"].paragraph_format.space_after = Pt(5)
title_ppr = styles["Title"]._element.get_or_add_pPr()
for border in title_ppr.findall(qn("w:pBdr")):
    title_ppr.remove(border)
for name in ("Heading 1", "Heading 2"):
    styles[name].font.name = "Liberation Sans"
    styles[name].font.bold = True
    styles[name].font.color.rgb = VIOLET
    styles[name].font.size = Pt(12 if name == "Heading 1" else 10)
    styles[name].paragraph_format.space_before = Pt(10)
    styles[name].paragraph_format.space_after = Pt(4)

header = section.header.paragraphs[0]
header.text = "Universidad Nacional de Colombia  |  Programación Orientada a Objetos 2026-2"
header.style = styles["Normal"]
header.runs[0].font.size = Pt(8)
header.runs[0].font.color.rgb = GRAY
footer = section.footer.paragraphs[0]
footer.alignment = WD_ALIGN_PARAGRAPH.RIGHT
footer.add_run("Jikanle LyricLab  |  Equipo 8  |  Página ")
add_field(footer, "PAGE")
for run in footer.runs:
    run.font.size = Pt(8)
    run.font.color.rgb = GRAY

doc.add_paragraph("Jikanle LyricLab", style="Title")
p = doc.add_paragraph("Documento del proyecto  |  Entrega 1  |  Equipo 8")
p.runs[0].font.color.rgb = VIOLET
p.runs[0].font.bold = True
doc.add_paragraph("Video específico: pendiente de publicar y agregar el enlace de la demostración")
doc.add_paragraph("Repositorio: https://github.com/Asperjasp/Proyecto-POO-Jikanle")
doc.add_paragraph("Canal previsto para el video: https://www.youtube.com/@jikanle")
doc.add_paragraph("Autor registrado: Alejandro Sánchez Poveda  |  asanchezpo@unal.edu.co")
doc.add_paragraph("Integrante actual: Alejandro Sánchez Poveda. Trabajo individual por confirmar con el docente.")

heading(doc, "Resumen y cliente")
doc.add_paragraph(
    "Jikanle es el cliente propuesto para una herramienta de preparación de contenido educativo. "
    "El equipo que diseña lecciones de japonés necesita reconocer el vocabulario de una canción, "
    "contar repeticiones y consultar una dificultad aproximada. LyricLab ofrece un primer informe "
    "para orientar esa revisión. La utilidad concreta debe validarse con quien prepare las lecciones."
)
heading(doc, "Objetivos")
bullet(doc, "Objetivo general: apoyar la selección de vocabulario de una canción japonesa para crear material de aprendizaje en Jikanle.")
bullet(doc, "Objetivos específicos: recibir texto, contar apariciones, distinguir palabras únicas, mostrar categorías JLPT estimadas y aplicar reglas de validación.")

heading(doc, "Requisitos funcionales")
for item in (
    "RF1. Ingresar una canción con título y letra, o leer un archivo de texto UTF-8.",
    "RF2. Analizar entradas japonesas y mostrar palabras únicas, apariciones y un resumen por nivel.",
    "RF3. Consultar una palabra o categoría para apoyar la preparación de una lección.",
    "RF4. Mostrar al salir cuántos análisis y apariciones se procesaron durante la sesión.",
):
    bullet(doc, item)

heading(doc, "Requisitos no funcionales")
doc.add_paragraph(
    "Java 17 o superior; ejecución en consola; entrada con Scanner; clases en archivos separados; "
    "atributos privados; texto UTF-8; límite de 50.000 caracteres por canción. En la demostración "
    "sin bibliotecas externas, las palabras deben venir separadas por espacios y en forma de diccionario."
)

doc.add_page_break()
heading(doc, "Historias de usuario")
stories = [
    ("Como editor de Jikanle, quiero ingresar una canción para revisar su vocabulario.",
     "Una entrada válida produce un informe; una letra vacía muestra un error y permite continuar."),
    ("Como docente, quiero distinguir palabras repetidas de palabras nuevas para decidir qué practicar.",
     "Dos apariciones de una palabra cuentan como dos apariciones y una palabra única."),
    ("Como editor, quiero consultar una categoría JLPT aproximada para escoger material.",
     "El informe separa N5 a N1 y deja visibles las entradas sin clasificación."),
]
table = doc.add_table(rows=1, cols=2)
table.alignment = WD_TABLE_ALIGNMENT.CENTER
table.style = "Table Grid"
table.rows[0].cells[0].text = "Historia"
table.rows[0].cells[1].text = "Criterio de aceptación"
for cell in table.rows[0].cells:
    shade(cell, "EEE8F7")
    for run in cell.paragraphs[0].runs:
        run.bold = True
for story, criterion in stories:
    cells = table.add_row().cells
    cells[0].text = story
    cells[1].text = criterion
    for cell in cells:
        cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER

heading(doc, "Reglas del negocio")
bullet(doc, "Una letra vacía o de más de 50.000 caracteres se rechaza; no se genera un informe incompleto.")
bullet(doc, "Una palabra sin coincidencia inequívoca en los datos JLPT queda como Sin clasificación; no se le asigna N1 por defecto.")
bullet(doc, "Las repeticiones aumentan el total de apariciones, pero no el conteo de palabras únicas.")

heading(doc, "Clases y relaciones")
doc.add_paragraph(
    "Cancion conserva el título y la letra. Token representa una forma detectada. Palabra agrupa "
    "sus apariciones y clasificación. Lexico consulta los datos. Analizador coordina la operación. "
    "Informe reúne los resultados. Main lee la entrada, repite el menú con switch y presenta el resultado. "
    "Analizador tiene referencias a Lexico y Segmentador; Informe tiene una Cancion."
)
doc.add_paragraph(
    "En el modelo actual también existen Leccion y tres subclases educativas; esa jerarquía y la "
    "matriz nivel por frecuencia corresponden al avance de Entrega 2."
)

heading(doc, "Estado de cumplimiento de Entrega 1")
p = doc.add_paragraph()
run = p.add_run(
    "El repositorio actual es un prototipo de Entrega 2: usa Token[], Palabra[] y Celda[][]. "
    "Por tanto, no cumple la restricción de Entrega 1 que prohíbe arreglos y colecciones. "
    "Para someterlo a la rúbrica de Entrega 1 se necesita una versión separada que conserve "
    "pocos objetos en variables individuales y demuestre la operación principal, dos reglas y el cierre."
)
run.bold = True

heading(doc, "Verificación y fuentes")
doc.add_paragraph(
    "La última ejecución de bash scripts/test.sh aprobó 53 comprobaciones del núcleo y las pruebas "
    "de consola. La prueba de Kuromoji se omite hasta instalar sus JAR. Fuentes y licencias: "
    "docs/fuentes.md y data/sources.json."
)
heading(doc, "Contribuciones y pendientes")
doc.add_paragraph(
    "Alejandro Sánchez Poveda: describir aporte real. Nota de 0 a 5: pendiente de indicación "
    "del docente, dado que aún no hay otros integrantes para acordarla. Falta publicar el video "
    "específico, verificar el código en el repositorio y resolver la diferencia entre la versión "
    "actual y la restricción de Entrega 1."
)

doc.add_page_break()
heading(doc, "Diagrama de clases UML del prototipo actual")
dot = r'''digraph G {
  graph [rankdir=TB, bgcolor=white, nodesep=.45, ranksep=.56];
  node [shape=record, fontname="DejaVu Sans", fontsize=11, color="#5b2f96", fillcolor="#f7f2fb", style=filled];
  edge [color="#666666", arrowsize=.6, fontsize=9, fontname="DejaVu Sans"];
  Cancion [label="{Cancion|− titulo: String\l− letra: String\l|+ getTitulo(): String\l+ getLetra(): String\l}"];
  Token [label="{Token|− lema: String\l− lectura: String\l|+ getLema(): String\l}"];
  Palabra [label="{Palabra|− lema: String\l− apariciones: int\l− nivel: int\l|+ registrarAparicion(): void\l}"];
  Lexico [label="{Lexico|− datos JLPT y frecuencia\l|+ buscarNivel(): int\l}"];
  Analizador [label="{Analizador|− lexico: Lexico\l− segmentador: Segmentador\l|+ analizar(Cancion): Informe\l}"];
  Informe [label="{Informe|− cancion: Cancion\l− palabras: Palabra[]\l|+ getApariciones(): int\l}"];
  Analizador -> Lexico [label="usa"];
  Analizador -> Cancion [label="analiza"];
  Analizador -> Informe [label="crea"];
  Informe -> Cancion [label="contiene"];
  Informe -> Palabra [label="agrupa"];
  Palabra -> Token [label="se crea desde"];
}'''
uml = ROOT / "output" / "word" / "entrega1-uml.png"
subprocess.run(["dot", "-Tpng", "-Gdpi=170", "-o", str(uml)], input=dot, text=True, check=True)
doc.add_picture(str(uml), width=Inches(6.75))
doc.add_paragraph("Figura 1. Clases centrales del código actual; Palabra[] señala el avance de Entrega 2.")

doc.save(DOCX)
print(DOCX)
