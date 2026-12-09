package org.example.excursionespatagoniatrek.model;

import java.time.LocalDate;

public abstract class Excursion {

    private final String id;
    private LocalDate fechaSalida;
    private int cantidadParticipantes;
    private String idiomaGuia;
    private Responsable responsable;

    //Constructor
    protected Excursion(String id, LocalDate fechaSalida, int cantidadParticipantes, String idiomaGuia, Responsable responsable){
        validarId(id);
        this.id = id;
        setFechaSalida(fechaSalida);
        setCantidadParticipantes(cantidadParticipantes);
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

    public String getId() {
        return id;
    }
    public LocalDate getFechaSalida(){
        return fechaSalida;
    }
    public void setFechaSalida(LocalDate fechaSalida){
        if (fechaSalida == null){
            throw new IllegalArgumentException("Debe seleccionar una fecha de salida.");
        }
        this.fechaSalida = fechaSalida;
    }

    public int getCantidadParticipantes(){
        return cantidadParticipantes;
    }
    public void setCantidadParticipantes(int cantidad){
        this.cantidadParticipantes = cantidad;
    }

    public String getIdiomaGuia() {
        return idiomaGuia;
    }

    public void setIdiomaGuia(String idiomaGuia) {
        this.idiomaGuia = idiomaGuia;
    }

    public Responsable getResponsable() {
        return responsable;
    }

    public void setResponsable(Responsable responsable) {
        this.responsable = responsable;
    }

    public abstract String getCodigoTipo();
    public abstract String getTipo();
    public abstract int calcularPrecioExcursion();

    @Override
    public String toString(){
        return id + "-" + getCodigoTipo();
    }
}
