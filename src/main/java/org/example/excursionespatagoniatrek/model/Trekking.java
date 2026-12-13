package org.example.excursionespatagoniatrek.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Trekking extends Excursion implements RequiereEquipamiento{
    private int dificultad;
    private int distanciaKm;

    public Trekking(String id,
                    LocalDate fechaSalida,
                    int cantidadParticipantes,
                    Estado estado,
                    Idioma idiomaGuia,
                    Responsable responsable,
                    int dificultad,
                    int distanciaKm) {
        super(id,fechaSalida,cantidadParticipantes, estado, idiomaGuia,responsable);
        this.dificultad = dificultad;
        this.distanciaKm = distanciaKm;
    }

    //Getters y setters

    /**Distancia en kilometros*/
    public int getDistanciaKm() {
        return distanciaKm;
    }
    public void setDistanciaKm(int distanciaKm) {
        this.distanciaKm = distanciaKm;
    }

    /**Nivel de dificultad*/
    public int getDificultad() {
        return dificultad;
    }

    public void setDificultad(int dificultad) {
        this.dificultad = dificultad;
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

    @Override
    public List<String> equipamientoObligatorio() {
        List<String> equipo = new ArrayList<>();
        equipo.add("Botas de trekking");
        equipo.add("Chaqueta impermeable");
        equipo.add("Mochila con 2 litros de agua");
        if (dificultad >= 4) {
            equipo.add("Bastones de trekking");
            equipo.add("Polainas");
        }
        if (distanciaKm > 20) {
            equipo.add("Comida energética");
        }
        return equipo;
    }
}
