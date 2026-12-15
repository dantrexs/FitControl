package cl.fitcontrol.modelo;

import java.time.LocalDate;

public abstract class Membresia implements Contratable {

    private String codigo;
    private LocalDate fechaInicio;
    private int duracionMeses;
    private String estado;
    private Socio socio;

    public Membresia(String codigo, LocalDate fechaInicio,
                     int duracionMeses, Socio socio) {

        this.codigo = codigo;
        this.fechaInicio = fechaInicio;
        this.duracionMeses = duracionMeses;
        this.estado = "Pendiente";
        this.socio = socio;
    }

    public String getCodigo() {
        return codigo;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    public String getEstado() {
        return estado;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void setDuracionMeses(int duracionMeses) {
        this.duracionMeses = duracionMeses;
    }
}
