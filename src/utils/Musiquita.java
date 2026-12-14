package utils;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class Musiquita {

    private static Clip clipActual;

    private Musiquita() {
        // Igual que en avisos, como queremos ahcer que podamos usar nuestra clase en all el programa, la hacemos estática
    }

    public static void reproducirMusiquita(String rutaArchivo) {
        detener(); // Paramos lo que estuviera sonando ante, para no hacer un caos de música mezclada

        try {
            File archivo = new File(rutaArchivo);
            if (archivo.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(archivo);
                clipActual = AudioSystem.getClip();
                clipActual.open(audioStream);
                clipActual.loop(Clip.LOOP_CONTINUOUSLY);
                clipActual.start();
            } else {
                System.err.println("No se encuentra el archivo: " + archivo.getAbsolutePath());
            }
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException ex) {
            System.err.println("Error de audio: " + ex.getMessage()); // usamos err, para que salga en rojo en la consola en vez de el syso de toda la vida
        }
    }

    public static void detener() {
        if (clipActual != null) {
            clipActual.stop();
            clipActual.close();
            clipActual = null;
        }
    }
    public static String obtenerSignificado(int pestania) {
        if (pestania == 0) {
            return "Scared - Half an Orange\n\n"
                    + "Habla sobre el miedo a dar el primer paso y salir de la zona de confort, "
                    + "recordando que dudar al empezar algo nuevo es completamente normal.";
        } else if (pestania == 1) {
            return "People Watching - Sam Fender\n\n"
                    + "Retrata la empatía y la observación silenciosa de las historias de la gente "
                    + "que nos rodea en el día a día, con un tono nostálgico pero lleno de humanidad.";
        } else if (pestania == 2) {
            return "Happy Xmas (War Is Over) - John Lennon\n\n"
                    + "Un mensaje de paz, reflexión sobre el año que termina y esperanza "
                    + "de cara al año nuevo.";
        } else {
            return "Mt. Whateverest - The F16s\n\n"
                    + "Refleja el cansancio mental, la saturación diaria y la sensación de "
                    + "intentar escalar una montaña interminable sin perder la calma.";
        }
    }
    public static String obtenerLyrics(int pestania) {
        if (pestania == 0) {
            return "Scared - Half an Orange\n\n"
                    + "Pega aquí la letra de Scared...\n"
                    + "Segunda línea...";
        } else if (pestania == 1) {
            return "People Watching - Sam Fender\n\n"
                    + "Pega aquí la letra de People Watching...\n"
                    + "Segunda línea...";
        } else if (pestania == 2) {
            return "Happy Xmas (War Is Over) - John Lennon\n\n"
                    + "So this is Christmas...\n"
                    + "And what have you done...";
        } else {
            return "Mt. Whateverest - The F16s\n\n"
                    + "Pega aquí la letra de Mt. Whateverest...";
        }
    }
}