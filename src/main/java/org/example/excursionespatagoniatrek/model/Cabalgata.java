package org.example.excursionespatagoniatrek.model;

import java.time.LocalDate;
import java.util.List;

public class Cabalgata extends Excursion implements RequiereEquipamiento {
    private NivelJinete nivelJinete;
    private int duracionHoras;

    public Cabalgata(String id,
              LocalDate fechaSalida,
              int cantidadParticipantes,
              Estado estado,
              Idioma idiomaGuia,
              Responsable responsable,
              NivelJinete nivelJinete,
              int duracionHoras){
        super(id,fechaSalida,cantidadParticipantes,estado,idiomaGuia,responsable);
        this.nivelJinete = nivelJinete;
        this.duracionHoras = duracionHoras;
    }

    //Getters y setters

    /** Nivel jinete */
    public NivelJinete getNivelJinete() {
        return nivelJinete;
    }
    public void setNivelJinete(NivelJinete nivelJinete) {
        if(nivelJinete == null){
            throw new IllegalArgumentException("Debe elegir el nivel del jinete");
        }
        this.nivelJinete = nivelJinete;
    }

    /** Duracion horas*/
    public int getDuracionHoras() {
        return duracionHoras;
    }
    public void setDuracionHoras(int duracionHoras) {
        if (duracionHoras >= 1 && duracionHoras <= 6){
            this.duracionHoras = duracionHoras;
        } else {
            throw new IllegalArgumentException("Debe ingresar una cantidad de horas válida entre 1 y 6");
        }
    }

    @Override
    public String getCodigoTipo() {
        return "";
    }

    @Override
    public String getTipo() {
        return "";
    }

    @Override
    public int calcularPrecioExcursion() {
        return 0;
    }

    @Override
    public List<String> equipamientoObligatorio() {
        return List.of();
    }
}
