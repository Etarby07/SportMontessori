package app;

import javax.swing.SwingUtilities;

import vista.Ventana;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Ventana frame = new Ventana();
            frame.setVisible(true);
        });
    }
}