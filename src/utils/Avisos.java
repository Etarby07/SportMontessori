package utils;

import javax.swing.*;
import java.awt.*;

// Hacemos esta clase para no estar escribiendo JOptionPane.showMessageDialog all el rato por los paneles,
// así si queremos cambiar algo de los avisos lo tocamos aquí y listo
public class Avisos {

    private Avisos() {
        // Evitamos que se instancie, ya que solo tiene métodos estáticos
    }

    public static void mostrarInfo(Component parent, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void mostrarAdvertencia(Component parent, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, titulo, JOptionPane.WARNING_MESSAGE);
    }

    public static void mostrarError(Component parent, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmar(Component parent, String titulo, String mensaje) {
        int respuesta = JOptionPane.showConfirmDialog(parent, mensaje, titulo, JOptionPane.YES_NO_OPTION);
        return respuesta == JOptionPane.YES_OPTION;
    }
}