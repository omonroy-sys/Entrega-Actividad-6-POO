package com.mycompany.ejercicio_actividad6;

public class Contacto {
    private String nombre;
    private String telefono;

    public Contacto(String nombre, String telefono) {
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (nombre.contains("!") || nombre.contains("\n") || nombre.contains("\r")) {
            throw new IllegalArgumentException("El nombre no puede contener ! ni saltos de línea.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("[0-9]{7,15}")) {
            throw new IllegalArgumentException("El teléfono debe contener entre 7 y 15 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombre + "!" + telefono;
    }
}
