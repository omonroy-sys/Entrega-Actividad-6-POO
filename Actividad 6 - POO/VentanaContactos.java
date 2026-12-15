package com.mycompany.ejercicio_actividad6;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class VentanaContactos extends JFrame {
    private final ArchivoContactos archivoContactos;
    private final JTextField campoNombre;
    private final JTextField campoTelefono;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private String nombreSeleccionado;

    public VentanaContactos() {
        archivoContactos = new ArchivoContactos();

        setTitle("Administración de contactos");
        setSize(600, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        campoNombre = new JTextField(20);
        campoTelefono = new JTextField(20);

        JPanel formulario = new JPanel(new GridLayout(2, 2, 8, 8));
        formulario.add(new JLabel("Nombre:"));
        formulario.add(campoNombre);
        formulario.add(new JLabel("Teléfono:"));
        formulario.add(campoTelefono);

        modelo = new DefaultTableModel(new Object[]{"Nombre", "Teléfono"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tabla.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting() && tabla.getSelectedRow() != -1) {
                int fila = tabla.getSelectedRow();
                nombreSeleccionado = modelo.getValueAt(fila, 0).toString();
                campoNombre.setText(nombreSeleccionado);
                campoTelefono.setText(modelo.getValueAt(fila, 1).toString());
            }
        });

        JButton botonCrear = new JButton("Create");
        JButton botonLeer = new JButton("Read");
        JButton botonActualizar = new JButton("Update");
        JButton botonEliminar = new JButton("Delete");

        botonCrear.addActionListener(e -> crearContacto());
        botonLeer.addActionListener(e -> cargarContactos());
        botonActualizar.addActionListener(e -> actualizarContacto());
        botonEliminar.addActionListener(e -> eliminarContacto());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        botones.add(botonCrear);
        botones.add(botonLeer);
        botones.add(botonActualizar);
        botones.add(botonEliminar);

        JPanel superior = new JPanel(new BorderLayout(8, 8));
        superior.add(formulario, BorderLayout.CENTER);
        superior.add(botones, BorderLayout.SOUTH);

        add(superior, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
    }

    private Contacto obtenerContactoFormulario() {
        return new Contacto(campoNombre.getText(), campoTelefono.getText());
    }

    private void crearContacto() {
        try {
            archivoContactos.crear(obtenerContactoFormulario());
            mostrarMensaje("Contacto registrado correctamente.");
            limpiarCampos();
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (IOException ex) {
            mostrarError("No fue posible escribir en el archivo: " + ex.getMessage());
        }
    }

    private void cargarContactos() {
        try {
            modelo.setRowCount(0);
            List<Contacto> contactos = archivoContactos.leerTodos();
            for (Contacto contacto : contactos) {
                modelo.addRow(new Object[]{contacto.getNombre(), contacto.getTelefono()});
            }
        } catch (IOException ex) {
            mostrarError("No fue posible leer el archivo: " + ex.getMessage());
        }
    }

    private void actualizarContacto() {
        if (nombreSeleccionado == null) {
            mostrarError("Seleccione un contacto de la tabla para actualizarlo.");
            return;
        }

        try {
            archivoContactos.actualizar(nombreSeleccionado, obtenerContactoFormulario());
            mostrarMensaje("Contacto actualizado correctamente.");
            limpiarCampos();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            mostrarError(ex.getMessage());
        } catch (IOException ex) {
            mostrarError("No fue posible actualizar el archivo: " + ex.getMessage());
        }
    }

    private void eliminarContacto() {
        if (nombreSeleccionado == null) {
            mostrarError("Seleccione un contacto de la tabla para eliminarlo.");
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
                this, "¿Desea eliminar el contacto seleccionado?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {
            try {
                archivoContactos.eliminar(nombreSeleccionado);
                mostrarMensaje("Contacto eliminado correctamente.");
                limpiarCampos();
            } catch (IllegalStateException ex) {
                mostrarError(ex.getMessage());
            } catch (IOException ex) {
                mostrarError("No fue posible eliminar el contacto: " + ex.getMessage());
            }
        }
    }

    private void limpiarCampos() {
        campoNombre.setText("");
        campoTelefono.setText("");
        nombreSeleccionado = null;
        tabla.clearSelection();
    }

    private void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
