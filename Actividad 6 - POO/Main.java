package com.mycompany.ejercicio_actividad6;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaContactos ventana = new VentanaContactos();
            ventana.setVisible(true);
        });
    }
}

