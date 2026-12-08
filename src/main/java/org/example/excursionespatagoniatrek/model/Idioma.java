package org.example.excursionespatagoniatrek.model;

public enum Idioma {
    ESPANOL("Español"),
    INGLES("Ingles"),
    PORTUGUES("Portugués");

    private final String texto;
    Idioma(String texto) {
        this.texto = texto;
    }
    @Override
    public String toString() {
        return texto;
    }
}
