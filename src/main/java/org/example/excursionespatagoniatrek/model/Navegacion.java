package org.example.excursionespatagoniatrek.model;

import java.time.LocalDate;

public class Navegacion extends Excursion{
    private String embarcacion;
    private int duracionHoras;

    Navegacion(String id,
               LocalDate fechaSalida,
               int cantidadParticipantes,
               String idiomaGuia,
               Responsable responsable,
               String embarcacion,
               int duracionHoras){
        super(id,fechaSalida,cantidadParticipantes,idiomaGuia,responsable);
        this.embarcacion = embarcacion;
        this.duracionHoras = duracionHoras;
    }

    @Override
    public String getCodigoTipo() {
        return "NAV";
    }

    @Override
    public String getTipo() {
        return "Navegacion";
    }

    @Override
    public int calcularPrecioExcursion() {
        int precioPorPersona;
        if (embarcacion.equals(EnumEmbarcacion.CATAMARAN)) {
            precioPorPersona = 40000;
        } else {
            precioPorPersona = 25000;
        }
        int total = precioPorPersona * getCantidadParticipantes();
        int horasExtra = duracionHoras - 3;
        if (horasExtra > 0) {
            total = total + 5000 * getCantidadParticipantes() * horasExtra;
        }
        return total;
    }
}
