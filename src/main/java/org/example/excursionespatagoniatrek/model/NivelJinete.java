package org.example.excursionespatagoniatrek.model;

public enum NivelJinete {
    PRINCIPIANTE("Pricipiante"),
    INTERMEDIO("Intermedio"),
    AVANZADO("Avanzado");

    private final String texto;
    NivelJinete(String texto) {
        this.texto = texto;
    }
    @Override
    public String toString() {
        return texto;
    }
}
