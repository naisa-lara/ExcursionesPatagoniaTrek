package org.example.excursionespatagoniatrek.model;

import java.time.LocalDate;

public class Navegacion extends Excursion{
        private Embarcacion embarcacion;
        private int cantidadHoras;

    public Navegacion(String id,
                         LocalDate fechaSalida,
                         int cantidadParticipantes,
                         Estado estado,
                         Idioma idiomaGuia,
                         Responsable responsable,
                         Embarcacion embarcacion,
                         int cantidadHoras) {
        super(id, fechaSalida, cantidadParticipantes, estado, idiomaGuia, responsable);
        setEmbarcacion(embarcacion);
        this.cantidadHoras = cantidadHoras;
    }

    //Getters y setters

    /**Tipo embarcacion*/
    public Embarcacion getEmbarcacion() {
        return embarcacion;
    }
    public void setEmbarcacion(Embarcacion embarcacion) {
        this.embarcacion = embarcacion;
    }

    /**Cantidad de horas*/
    public int getCantidadHoras() {
        return cantidadHoras;
    }
    public void setCantidadHoras(int cantidadHoras) {
        if(cantidadHoras >= 1 && cantidadHoras <= 8){
            this.cantidadHoras = cantidadHoras;
        } else {
            throw new IllegalArgumentException("Debe ingresar una cantidad de horas validas");
        }

    }

//--Implementacion de metodos abstractos------------------------------------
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
        int precio;
        int precioPorParticipante;
        int extra;
        if (getEmbarcacion() == Embarcacion.LANCHA) {
            precio = 25000;
        } else if (getEmbarcacion() == Embarcacion.CATAMARAN) {
            precio = 40000;
        } else {
            throw new IllegalArgumentException("Debe seleccionar un tipo de embarcación");
        }

        precioPorParticipante = precio * getCantidadParticipantes();

        if(getCantidadHoras() > 3){
            extra = precioPorParticipante + 5000*getCantidadParticipantes();
            return extra;
        }
        else{
            return precioPorParticipante;
        }
    }
}
