package org.example.excursionespatagoniatrek.model;

public enum EnumEmbarcacion {
    LANCHA("Lancha"),
    CATAMARAN("Catamarán");

    private final String tipoEmbarcacion;

    EnumEmbarcacion(String tipoEmbarcacion){
        this.tipoEmbarcacion = tipoEmbarcacion;
    }

    @Override
    public String toString(){
        return tipoEmbarcacion;
    }
}
