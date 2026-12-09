package org.example.excursionespatagoniatrek.model;

import java.time.LocalDate;

public abstract class Excursion {

    private final String id;
    private LocalDate fechaSalida;
    private int cantidadParticipantes;
    private Estado estado;
    private Idioma idiomaGuia;
    private Responsable responsable;

    //Constructor
    protected Excursion(String id,
                        LocalDate fechaSalida,
                        int cantidadParticipantes,
                        Estado estado,
                        Idioma idiomaGuia,
                        Responsable responsable){
        validarId(id);
        this.id = id;
        setFechaSalida(fechaSalida);
        setCantidadParticipantes(cantidadParticipantes);
        setEstado(estado);
        setIdiomaGuia(idiomaGuia);
        setResponsable(responsable);
    }

    //Validar id
    private void validarId(String id){
        String codigo = "PT-" + getCodigoTipo() + "[0-9]{3}";
        if (id == null || !id.matches(codigo)){
            throw new IllegalArgumentException("Formato de id incorrecto. Ejemplos correctos: PT-" + getCodigoTipo() + "001");
        }
    }

    //Getters y setters

    /**Getter del id*/
    public String getId() {
        return id;
    }

    /**Fecha de salida*/
    public LocalDate getFechaSalida(){
        return fechaSalida;
    }
    public void setFechaSalida(LocalDate fechaSalida){
        if (fechaSalida == null){
            throw new IllegalArgumentException("Debe seleccionar una fecha de salida.");
        }
        this.fechaSalida = fechaSalida;
    }

    /**Cantidad de participantes*/
    public int getCantidadParticipantes(){
        return cantidadParticipantes;
    }
    public void setCantidadParticipantes(int cantidad){
        this.cantidadParticipantes = cantidad;
    }

    /**Idioma del guia*/
    public Idioma getIdiomaGuia() {
        return idiomaGuia;
    }
    public final void setIdiomaGuia(Idioma idiomaGuia) {
        if(idiomaGuia == null) {
            throw new IllegalArgumentException("El guía debe tener un idioma");
        }
        this.idiomaGuia = idiomaGuia;
    }

    /**Datos responsable*/
    public Responsable getResponsable() {
        return responsable;
    }
    public void setResponsable(Responsable responsable) {
        this.responsable = responsable;
    }

    /**Estado actual de la excursion*/
    public Estado getEstado() {
        return estado;
    }
    public void setEstado(Estado estado) {
        this.estado = estado;
    }

//--Metodos abstractos----------------------------------------------------------------------------------------------
    /**Tipo de codigo segun excursion*/
    public abstract String getCodigoTipo();
    /**Nombre del tipo de excursion*/
    public abstract String getTipo();
    /**Calculo de precio segun excursion*/
    public abstract int calcularPrecioExcursion();

    @Override
    public String toString(){
        return id + "-" + getCodigoTipo();
    }
}
