package org.example.excursionespatagoniatrek.model;

public enum EnumJinete {
    PRINCIPIANTE("Principiante"),
    INTERMEDIO("Intermedio"),
    AVANZADO("Avanzado");

    private final String nivel;

    EnumJinete(String nivel){
        this.nivel = nivel;
    }

    @Override
    public String toString(){
        return nivel;
    }
}
