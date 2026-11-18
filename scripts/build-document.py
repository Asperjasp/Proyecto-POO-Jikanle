#!/usr/bin/env python3
"""Produce a compact, editable-source PDF draft for the course submission.

Requires matplotlib (available in this workspace). The Markdown in docs/ remains
the main source for revisions; this script supplies the PDF layout.
"""

import argparse
import os
import textwrap
from matplotlib import pyplot as plt
from matplotlib.backends.backend_pdf import PdfPages
from matplotlib.patches import FancyArrowPatch, FancyBboxPatch


INK = '#1f1438'
VIOLET = '#6d2dd3'
PINK = '#c7297d'
SOFT = '#5b4b7a'
PAPER = '#fbf7f8'


def page(pdf, number, label):
    fig = plt.figure(figsize=(8.27, 11.69), facecolor='white')
    fig.text(.07, .97, 'JIKANLE  /  LYRICLAB', fontsize=10, weight='bold', color=VIOLET)
    fig.text(.07, .045, f'POO 2026-2  ·  Entrega 2  ·  {label}', fontsize=8, color=SOFT)
    fig.text(.91, .045, str(number), fontsize=8, color=SOFT)
    return fig


def heading(fig, y, title):
    fig.text(.07, y, title, fontsize=14, weight='bold', color=INK)
    return y - .034


def para(fig, y, text, width=93, size=9.2, line=.019, indent=.07):
    for piece in textwrap.wrap(text, width=width, break_long_words=False, break_on_hyphens=False):
        fig.text(indent, y, piece, fontsize=size, color=INK)
        y -= line
    return y - .012


def bullet(fig, y, text):
    fig.text(.075, y, '•', fontsize=10, color=PINK)
    return para(fig, y, text, width=85, indent=.095)


def uml_box(fig, x, y, w, h, title, detail):
    rect = FancyBboxPatch((x, y), w, h, boxstyle='round,pad=0.004,rounding_size=.009',
                          linewidth=1, edgecolor=VIOLET, facecolor=PAPER,
                          transform=fig.transFigure)
    fig.add_artist(rect)
    fig.text(x + .01, y + h - .025, title, fontsize=9.5, weight='bold', color=INK)
    fig.text(x + .01, y + h - .052, detail, fontsize=8, color=SOFT)


def arrow(fig, start, end):
    fig.add_artist(FancyArrowPatch(start, end, arrowstyle='-|>', mutation_scale=11,
                                  color=SOFT, linewidth=1, transform=fig.transFigure))


parser = argparse.ArgumentParser()
parser.add_argument('--equipo', default='PENDIENTE')
parser.add_argument('--integrantes', default='PENDIENTE: añadir nombres reales del grupo')
parser.add_argument('--video', default='PENDIENTE: pegar enlace al video')
parser.add_argument('--repositorio', default='https://github.com/Asperjasp/Proyecto-POO-Jikanle')
parser.add_argument('--contribuciones', default='PENDIENTE: nombre, aporte concreto y nota 0-5 por integrante')
args = parser.parse_args()

os.makedirs('output/pdf', exist_ok=True)
safe_equipo = ''.join(c for c in args.equipo if c.isalnum() or c in '-_') or 'PENDIENTE'
name = f'POO_Proy_Entrega_2_Equipo_{safe_equipo}_BORRADOR.pdf'
output = os.path.join('output', 'pdf', name)
with PdfPages(output) as pdf:
    f = page(pdf, 1, 'Proyecto y requisitos')
    f.text(.07, .91, 'Video: ' + args.video, fontsize=9, color=INK)
    f.text(.07, .885, 'Repositorio: ' + args.repositorio, fontsize=9, color=INK)
    f.text(.07, .83, 'LyricLab: canciones para aprender japonés', fontsize=20,
           weight='bold', color=INK)
    y = .79
    y = para(f, y, 'Cliente: Jikanle, emprendimiento que conecta aprendizaje de idiomas y música. '
             'Autores: ' + args.integrantes, width=92)
    y = heading(f, y, 'Problema y objetivo')
    y = para(f, y, 'Preparar vocabulario de una canción japonesa exige separar palabras, '
             'contar repeticiones y revisar nivel y frecuencia. El objetivo de LyricLab es dar al '
             'equipo educativo un primer informe para seleccionar material de una lección. '
             'La utilidad deberá validarse con quien prepara las clases.')
    y = heading(f, y, 'Requisitos funcionales implementados')
    for item in [
        'Analizar texto pegado o un archivo UTF-8 de hasta 50.000 caracteres.',
        'Contar palabras únicas y apariciones; filtrar por nivel JLPT aproximado, frecuencia o texto.',
        'Mostrar una matriz de objetos de 6 × 6 y consultar una celda.',
        'Generar tres vistas didácticas: vocabulario, kanji en contexto y repaso.',
        'Mostrar errores de entrada y acumulados de sesión en consola.',
    ]:
        y = bullet(f, y, item)
    y = heading(f, y, 'Requisitos no funcionales')
    y = para(f, y, 'Java 17 o superior, paquetes separados, atributos privados, una clase por archivo, '
             'arreglos y matrices en el código propio; ejecución en consola. '
             'La segmentación automática requiere Lucene Kuromoji. '
             'Las letras se procesan localmente; el prototipo no las sube a un servicio.')
    pdf.savefig(f); plt.close(f)

    f = page(pdf, 2, 'Historias y criterios')
    f.text(.07, .91, 'Historias de usuario y aceptación', fontsize=17, weight='bold', color=INK)
    y = .86
    rows = [
        ('Editor: analizar una canción', 'Un texto válido produce informe; texto vacío se rechaza.'),
        ('Editor: distinguir repeticiones', 'Una palabra dos veces = una única y dos apariciones.'),
        ('Editor: consultar dificultad', 'El filtro N5 separa sus entradas de las desconocidas.'),
        ('Editor: consultar frecuencia', 'Top 1.000 incluye rangos 1–1.000; excluye rango desconocido.'),
        ('Editor: explorar cuadrícula', 'Cada palabra ocupa una celda; las coordenadas inválidas se rechazan.'),
        ('Docente: preparar material', 'La misma canción produce tres vistas según el nivel elegido.'),
    ]
    for story, criterion in rows:
        f.text(.075, y, story, fontsize=10.2, color=VIOLET, weight='bold')
        y -= .025
        y = para(f, y, criterion, size=9.3)
        y -= .016
    y = heading(f, y - .01, 'Reglas del negocio')
    y = bullet(f, y, 'Una entrada ausente o ambigua queda como Sin JLPT o Sin rango; no se le inventa un nivel.')
    y = bullet(f, y, 'Los top de frecuencia son acumulados; las bandas de la matriz son excluyentes.')
    y = bullet(f, y, 'La lección de un nivel toma palabras de ese nivel; el kanji encontrado no hereda automáticamente ese nivel.')
    pdf.savefig(f); plt.close(f)

    f = page(pdf, 3, 'POO y UML')
    f.text(.07, .91, 'Diagrama de clases UML resumido', fontsize=17, weight='bold', color=INK)
    uml_box(f, .29, .73, .42, .105, '<<abstract>> Leccion',
            'Cancion, nivelObjetivo, Palabra[], Kanji[]')
    f.text(.34, .744, '+ crearMaterial(): String[]', fontsize=8, color=INK)
    uml_box(f, .07, .54, .25, .085, 'LeccionVocabulario', '+ crearMaterial()')
    uml_box(f, .37, .54, .25, .085, 'LeccionKanji', '+ crearMaterial()')
    uml_box(f, .67, .54, .25, .085, 'LeccionRepaso', '+ crearMaterial()')
    for x in [.19, .49, .79]: arrow(f, (x, .63), (.5, .725))
    f.text(.07, .47, 'Asociaciones principales', fontsize=11, color=VIOLET, weight='bold')
    f.text(.075, .435, 'Analizador → Lexico, Segmentador, Informe', fontsize=9, color=INK)
    f.text(.075, .405, 'Informe → Cancion, Palabra[], Celda[6][6]', fontsize=9, color=INK)
    f.text(.075, .375, 'Leccion → Cancion, Palabra[], Kanji[]', fontsize=9, color=INK)
    f.text(.07, .31, 'Justificación', fontsize=12, color=VIOLET, weight='bold')
    para(f, .28, 'Leccion reúne el estado compartido. Sus tres subclases sobrescriben '
         'crearMaterial(): cada una resuelve una tarea educativa distinta. El menú guarda '
         'objetos de los tres tipos en Leccion[] y llama al mismo método sin preguntar el tipo. '
         'Analizador clasifica palabras, Informe construye la matriz y Main solo presenta datos.')
    pdf.savefig(f); plt.close(f)

    f = page(pdf, 4, 'Fuentes y contribuciones')
    f.text(.07, .91, 'Datos, verificación y equipo', fontsize=17, weight='bold', color=INK)
    y = .86
    y = heading(f, y, 'Fuentes')
    for item in [
        'OpenJLPT: grafías, lecturas y niveles de vocabulario N5–N1 (aproximados; CC BY-SA 4.0).',
        'University of Leeds / hingston: rango de frecuencia de palabras (CC BY 2.5).',
        'Lucene Kuromoji: segmentación y forma base del texto japonés (Apache 2.0).',
    ]:
        y = bullet(f, y, item)
    y = para(f, y, 'Procedencia exacta, SHA de archivos originales y licencias: docs/fuentes.md. '
             'No se usa todavía un diccionario externo de componentes o significados de kanji.')
    y = heading(f, y, 'Verificación y límites')
    y = para(f, y, '53 comprobaciones del núcleo y pruebas de consola ejecutadas. La demo manual '
             'termina con 7 palabras únicas y 9 apariciones. La prueba de Kuromoji se ejecuta '
             'después de instalar sus JAR; no se verificó en este entorno. El modo manual exige '
             'palabras separadas y en forma de diccionario. JLPT no publica listas oficiales '
             'actuales; el informe es apoyo para el docente, no una certificación de nivel.')
    y = heading(f, y, 'Contribuciones del equipo')
    y = para(f, y, args.contribuciones, width=83)
    y = heading(f, y - .01, 'Producto creativo y siguiente entrega')
    y = para(f, y, 'Video de hasta diez minutos: demostración ejecutada, explicación de POO y '
             'diapositiva inicial de Jikanle. La maqueta muestra una futura interfaz Swing. '
             'Para la Entrega Final se integrarán GUI, persistencia e interfaces; esta entrega '
             'se mantiene en consola.')
    y = para(f, y - .02, 'BORRADOR: completar enlaces, autores, número de equipo y notas '
             'individuales antes de subir a Moodle.', size=9, width=85)
    pdf.savefig(f); plt.close(f)

print(output)
