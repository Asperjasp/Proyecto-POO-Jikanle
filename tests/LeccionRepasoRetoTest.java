import modelo.*;

/** Prueba opcional del ejercicio; falla antes de que el estudiante lo resuelva. */
public final class LeccionRepasoRetoTest {
    public static void main(String[] args) {
        Palabra neko = new Palabra(new Token("猫", "猫", "ねこ", "n"), 5, 200);
        neko.registrarAparicion();
        Palabra uta = new Palabra(new Token("歌う", "歌う", "うたう", "v"), 5, 300);
        uta.registrarAparicion();
        uta.registrarAparicion();
        Palabra sora = new Palabra(new Token("空", "空", "そら", "n"), 5, 400);
        Leccion leccion = new LeccionRepaso(new Informe(new Cancion("Reto", "猫 猫 歌う 歌う 歌う 空"),
                new Palabra[] {neko, uta, sora}), 5);
        String[] material = leccion.crearMaterial();
        if (material.length != 2 || !material[0].startsWith("歌う · 3")
                || !material[1].startsWith("猫 · 2")) {
            throw new AssertionError("Ordena por apariciones: primero 歌う (3), después 猫 (2); 空 (1) no aparece.");
        }
        System.out.println("¡Reto logrado! El repaso muestra primero las palabras más repetidas.");
    }
}
