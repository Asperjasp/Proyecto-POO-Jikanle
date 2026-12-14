"""Genera el informe de Entrega 3 con las capturas de bash scripts/test.sh."""
from pathlib import Path
import os
import subprocess
import sys
from reportlab.pdfgen import canvas
from reportlab.lib.colors import HexColor
from reportlab.lib.pagesizes import A4
from reportlab.lib.utils import ImageReader
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont

os.chdir(Path(__file__).resolve().parents[1])
nota = sys.argv[1] if len(sys.argv) > 1 else ""
if nota and not 0 <= float(nota.replace(",", ".")) <= 5:
    raise ValueError("La nota debe estar entre 0 y 5.")
subprocess.run(["dot", "-Tpng", "-Gdpi=180", "docs/uml-final.dot", "-o", "build/uml-final.png"], check=True)
for nombre, peso in [("Lato", "Regular"), ("Negrita", "Bold"), ("Titulo", "Heavy")]:
    pdfmetrics.registerFont(TTFont(nombre, f"/usr/share/fonts/truetype/lato/Lato-{peso}.ttf"))
destino = Path("output/pdf/POO_Proy_Entrega_3_Equipo_8.pdf")
destino.parent.mkdir(exist_ok=True, parents=True)
pdf = canvas.Canvas(str(destino), pagesize=A4)
pdf.setTitle("Jikanle LyricLab | Entrega 3 | Equipo 8")
pdf.setAuthor("Alejandro Sánchez Poveda")
w, h = A4
x, ancho = 38, w - 76
tinta, violeta, gris, linea = "#221736", "#6032AA", "#534C65", "#DED6EB"
repo = "https://github.com/Asperjasp/Proyecto-POO-Jikanle"

def texto(y, valor, tam=11, tipo="Lato", color=tinta, izq=x):
    pdf.setFillColor(HexColor(color))
    pdf.setFont(tipo, tam)
    pdf.drawString(izq, h-y, valor)

def parrafo(y, valor, tam=11.5, espacio=15.5, izq=x, limite=ancho):
    actual = ""
    for palabra in valor.split():
        prueba = (actual + " " + palabra).strip()
        if pdfmetrics.stringWidth(prueba, "Lato", tam) > limite:
            texto(y, actual, tam)
            y += espacio
            actual = palabra
        else:
            actual = prueba
    texto(y, actual, tam)
    return y + espacio

def enlace(y, etiqueta, url, izq=x):
    texto(y, etiqueta, 11, "Negrita", violeta, izq)
    pdf.linkURL(url, (izq, h-y-3, izq+pdfmetrics.stringWidth(etiqueta,"Negrita",11), h-y+11))

def regla(y):
    pdf.setStrokeColor(HexColor(linea))
    pdf.line(x, h-y, w-x, h-y)

def inicio(num, titulo):
    if num == 1:
        enlace(32, repo, repo)
    else:
        texto(32, "JIKANLE    /    LYRICLAB", 10, "Titulo", violeta)
    texto(32, "APPLAB     /     ENTREGA 3", 9, "Negrita", gris, w-155)
    regla(45)
    texto(83, titulo, 26, "Titulo")

def final(num):
    regla(796)
    texto(815, "Universidad Nacional de Colombia     /     Programación Orientada a Objetos     /     2026-2", 9, "Lato", gris)
    texto(815, f"Equipo 8      {num} / 6", 9, "Negrita", violeta, w-112)
    pdf.showPage()

def seccion(y, valor):
    texto(y, valor, 15, "Titulo", violeta)

def imagen(y, ruta, limite=ancho, alto=320):
    im = ImageReader(ruta)
    a, b = im.getSize()
    escala = min(limite/a, alto/b)
    pdf.drawImage(im, (w-a*escala)/2, h-y-b*escala, a*escala, b*escala, mask="auto")

inicio(1, "Jikanle LyricLab")
texto(108, "Vocabulario japonés para clases con canciones", 16, "Negrita", violeta)
texto(133, "Alejandro Sánchez Poveda     /     asanchezpo@unal.edu.co     /     Equipo 8", 11, "Lato", gris)
seccion(173, "El problema de Jikanle")
parrafo(195, "Al preparar una clase con una canción japonesa, el editor necesita decidir qué palabras enseñar. Revisar la letra a mano exige contar repeticiones y consultar cada término. LyricLab reúne esos datos y propone actividades para el nivel que elija el docente.")
imagen(246, "build/resumen.png")
texto(583, "Figura 1. Resumen de la letra de ejemplo en la aplicación de escritorio.", 10, "Negrita", gris)
seccion(618, "De la letra al informe")
parrafo(641, "El editor pega un texto con título, abre un archivo UTF-8 o carga el ejemplo. Al pulsar Analizar y guardar, la aplicación agrupa las palabras por lema y lectura. Cuenta también las partículas y omite los signos y el texto latino.")
parrafo(706, "El ejemplo contiene siete palabras distintas y nueve apariciones. Una palabra de nivel N5 aparece dos veces, de modo que representa el 22,2 % del texto. Las entradas sin coincidencia fiable quedan sin clasificación.")
final(1)

inicio(2, "Cómo elegir el vocabulario")
imagen(101, "build/vocabulario.png", alto=283)
parrafo(400, "Figura 2. El buscador acepta parte del lema, la lectura o la primera forma observada. Se puede combinar con un filtro de nivel o de frecuencia.", 10.5, 13.5)
imagen(441, "build/matriz.png", alto=281)
parrafo(740, "Figura 3. La celda N5 del intervalo 1.001 a 5.000 contiene el verbo cantar. El rango 4.671 corresponde al corpus. Las dos apariciones corresponden a esta letra.", 10.5, 13.5)
final(2)

inicio(3, "De una palabra a tres actividades")
imagen(106, "build/lecciones.png")
texto(443, "Figura 4. El mismo informe produce tres vistas para el nivel seleccionado.", 10, "Negrita", gris)
seccion(478, "Una clase para principiantes")
parrafo(501, "En N5, el profesor puede presentar el verbo cantar, señalar el kanji dentro de la palabra y pedir al estudiante que lo identifique las dos veces que aparece. El repaso ordena las palabras repetidas de mayor a menor. El nivel corresponde a cada palabra completa.")
seccion(574, "Historial y recuperación")
parrafo(597, "Cada análisis guarda el título, la letra y el modo en datos/historial.properties. Al reiniciar, la aplicación recupera la última canción analizada y vuelve a calcular su informe. El selector del historial permite revisar otra canción. El contador de la sesión comienza de nuevo.")
seccion(672, "Reglas de entrada y de clasificación")
parrafo(695, "La ventana informa si faltan el título o la letra, si el texto supera los 50.000 caracteres o si no contiene palabras japonesas. Los filtros de frecuencia son acumulativos. El top 1.000 incluye el top 100. En cambio, cada palabra ocupa una sola posición de la matriz de seis niveles por seis intervalos.")
final(3)

inicio(4, "UML final del escritorio y el análisis")
imagen(102, "build/uml-final.png", alto=260)
parrafo(379, "PanelEstudio y PanelMatriz delegan las operaciones en Biblioteca. Informe y Celda implementan GrupoPalabras, por lo que el mismo método de búsqueda acepta una canción completa o una celda. El rombo indica composición y el triángulo discontinuo indica implementación.", 10.6, 14)
imagen(437, "docs/uml-analisis.png", alto=302)
parrafo(759, "El analizador delega la separación del texto en un Segmentador, consulta el léxico y construye el informe. Main conserva además el acceso por consola.", 10.5, 13.5)
final(4)

inicio(5, "UML final de lecciones y filtros")
imagen(103, "docs/uml-lecciones.png", alto=290)
seccion(421, "Herencia y polimorfismo")
parrafo(444, "Leccion concentra la canción, el nivel y las palabras seleccionadas. Sus tres subclases definen su objetivo y sobrescriben crearMaterial(). Biblioteca recorre un arreglo Leccion[] y llama al mismo método. Java elige la implementación según el objeto.")
imagen(508, "docs/uml-filtros.png", alto=147)
seccion(683, "Búsqueda y encapsulación")
parrafo(707, "Cada Criterio decide si acepta una palabra. CriterioTexto usa toLowerCase() y contains(). Palabra protege el contador y permite incrementarlo con registrarAparicion(). Un objeto Kanji conserva referencias a las palabras en las que aparece.")
final(5)

inicio(6, "Contribuciones y verificación")
texto(116, "EQUIPO 8     /     INTEGRANTE", 10, "Titulo", gris)
texto(116, "NOTA  (0 A 5)", 10, "Titulo", gris, w-137)
regla(128)
texto(160, "Alejandro Sánchez Poveda", 16, "Negrita")
if nota:
    texto(160, nota, 15, "Negrita", violeta, w-123)
else:
    pdf.acroForm.textfield(name="nota_equipo_8", tooltip="Nota acordada entre 0 y 5", x=w-138, y=h-170,
        width=93, height=30, borderColor=HexColor(violeta), fillColor=HexColor("#F4EFFB"),
        textColor=HexColor(tinta), fontName="Helvetica", fontSize=14, maxlen=4, fieldFlags="required")
parrafo(192, "Definición del caso de uso de Jikanle, selección del vocabulario que se quiere estudiar, pruebas del prototipo de consola y preparación de la documentación y de la demostración del proyecto.")
regla(236)
seccion(267, "Decisiones técnicas")
parrafo(291, "Analizador usa un HashMap para encontrar cada combinación de lema y lectura. Un ArrayList conserva el orden en el que aparecen las palabras. El informe organiza las referencias en 36 objetos Celda. Una expresión lambda ordena el repaso sin alterar el orden del informe.")
parrafo(354, "La ventana de Swing mantiene el editor a la izquierda y distribuye las consultas en cuatro pestañas a la derecha. Los botones llaman al servicio. La clase ArchivoCanciones se ocupa de los archivos y LetraInvalidaException comunica los errores de entrada.")
seccion(429, "Comprobaciones del programa")
parrafo(453, "Con el JDK 17 o superior, bash run.sh abre la aplicación y bash scripts/test.sh ejecuta las pruebas. Pasaron las 53 comprobaciones del núcleo, la prueba de orden del repaso y las pruebas del menú de consola.")
parrafo(512, "La prueba de escritorio activó los controles de Swing y verificó el ejemplo, la búsqueda, la matriz y las lecciones. También recuperó dos canciones desde un historial temporal. Las capturas proceden de esos paneles, renderizados sin un escritorio gráfico.")
seccion(591, "Fuentes y alcance")
parrafo(615, "El modo manual requiere palabras separadas y en forma de diccionario. El módulo opcional Kuromoji procesa texto continuo. Su prueba quedó pendiente por falta de las bibliotecas. Los niveles comunitarios son aproximados y el rango de una palabra depende del corpus.")
enlace(681, "OpenJLPT", "https://github.com/evanclan/OpenJLPT")
texto(681, "8.287 grafías con niveles de vocabulario. Licencia CC BY-SA 4.0.", 10.5, "Lato", gris, 135)
enlace(706, "Leeds / hingston", "https://github.com/hingston/japanese")
texto(706, "44.997 registros de frecuencia de palabras. Licencia CC BY 2.5.", 10.5, "Lato", gris, 135)
enlace(731, "Datos y licencias", repo + "/blob/main/docs/fuentes.md")
texto(731, "Procedencia, transformaciones y límites de los datos incluidos.", 10.5, "Lato", gris, 135)
final(6)
pdf.save()
print(destino)
