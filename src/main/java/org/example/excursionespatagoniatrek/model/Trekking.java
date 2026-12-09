package org.example.excursionespatagoniatrek.model;

import java.time.LocalDate;

public class Trekking extends Excursion{
    private int dificultad;
    private int distanciaKm;

    public Trekking(String id, LocalDate fechaSalida, int cantidadParticipantes, String idiomaGuia, Responsable responsable, int dificultad, int distanciaKm) {
        super(id,fechaSalida,cantidadParticipantes, idiomaGuia,responsable);
        this.dificultad = dificultad;
        this.distanciaKm = distanciaKm;
    }

    @Override
    public String getCodigoTipo() {
        return "TRK";
    }

    @Override
    public String getTipo() {
        return "Trekking";
    }

    @Override
    public int calcularPrecioExcursion() {
        int total = 18000 * getCantidadParticipantes() ;
        int nivelParticipante  = dificultad - 2;

        if (nivelParticipante > 0){
            total = total + 2000 * getCantidadParticipantes() * nivelParticipante;
        }
        return total;
    }
}
