package com.mycompany.ejercicio_actividad6;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ArchivoContactos {
    private final File archivo;

    public ArchivoContactos() {
        this("friendsContact.txt");
    }

    public ArchivoContactos(String ruta) {
        archivo = new File(ruta);
    }

    public void crear(Contacto nuevo) throws IOException {
        List<Contacto> contactos = leerTodos();

        for (Contacto contacto : contactos) {
            if (contacto.getNombre().equalsIgnoreCase(nuevo.getNombre())
                    || contacto.getTelefono().equals(nuevo.getTelefono())) {
                throw new IllegalArgumentException("Ya existe un contacto con ese nombre o teléfono.");
            }
        }

        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(archivo, true))) {
            escritor.write(nuevo.toString());
            escritor.newLine();
        }
    }

    public List<Contacto> leerTodos() throws IOException {
        List<Contacto> contactos = new ArrayList<>();

        if (!archivo.exists()) {
            archivo.createNewFile();
            return contactos;
        }

        try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
            String linea;
            int numeroLinea = 0;

            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                String[] datos = linea.split("!", -1);

                if (datos.length != 2) {
                    throw new IOException("Formato inválido en la línea " + numeroLinea + " del archivo.");
                }

                try {
                    contactos.add(new Contacto(datos[0], datos[1]));
                } catch (IllegalArgumentException ex) {
                    throw new IOException("Datos inválidos en la línea " + numeroLinea + ": " + ex.getMessage(), ex);
                }
            }
        }

        return contactos;
    }

    public void actualizar(String nombreOriginal, Contacto actualizado) throws IOException {
        List<Contacto> contactos = leerTodos();
        boolean encontrado = false;

        for (Contacto contacto : contactos) {
            if (contacto.getNombre().equalsIgnoreCase(nombreOriginal)) {
                encontrado = true;
            } else if (contacto.getNombre().equalsIgnoreCase(actualizado.getNombre())
                    || contacto.getTelefono().equals(actualizado.getTelefono())) {
                throw new IllegalArgumentException("El nuevo nombre o teléfono ya pertenece a otro contacto.");
            }
        }

        if (!encontrado) {
            throw new IllegalStateException("No se encontró el contacto que desea actualizar.");
        }

        List<Contacto> nuevos = new ArrayList<>();
        for (Contacto contacto : contactos) {
            if (contacto.getNombre().equalsIgnoreCase(nombreOriginal)) {
                nuevos.add(actualizado);
            } else {
                nuevos.add(contacto);
            }
        }
        escribirTodos(nuevos);
    }

    public void eliminar(String nombre) throws IOException {
        List<Contacto> contactos = leerTodos();
        boolean eliminado = contactos.removeIf(
                contacto -> contacto.getNombre().equalsIgnoreCase(nombre));

        if (!eliminado) {
            throw new IllegalStateException("No se encontró el contacto que desea eliminar.");
        }

        escribirTodos(contactos);
    }

    private void escribirTodos(List<Contacto> contactos) throws IOException {
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(archivo, false))) {
            for (Contacto contacto : contactos) {
                escritor.write(contacto.toString());
                escritor.newLine();
            }
        }
    }
}

