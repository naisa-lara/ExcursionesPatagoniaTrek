package org.example.excursionespatagoniatrek.model;

public enum Embarcacion {
    LANCHA("Lancha"),
    CATAMARAN("Catamarán");

    private final String texto;
    Embarcacion(String texto) {
        this.texto = texto;
    }
    @Override
    public String toString() {
        return texto;
    }
}
