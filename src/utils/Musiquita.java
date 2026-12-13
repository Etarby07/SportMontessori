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
}