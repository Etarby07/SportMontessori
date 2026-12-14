package app;

import javax.swing.SwingUtilities;

import vista.Ventana;

public class Main {
    public static void main(String[] args) {
        // Lo llamamos despues pa tener problemas al actualizar componentes visuales,
        // pa utilizar el hilo del propio swing, como hemos dado en la asignatura de hilos el tema de los hilos, si lo
        // instanciamos desde main tendremos problema con el tema de los componentes visuales
        SwingUtilities.invokeLater(() -> {
            Ventana frame = new Ventana();
            frame.setVisible(true);
        });
    }
}