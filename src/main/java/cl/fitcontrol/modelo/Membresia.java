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

        if (codigo == null || codigo.isEmpty()) {
            throw new IllegalArgumentException("El codigo es obligatorio");
        }

        if (duracionMeses < 1 || duracionMeses > 24) {
            throw new IllegalArgumentException("La duracion debe ser entre 1 y 24 meses");
        }

        if (fechaInicio == null) {
            throw new IllegalArgumentException("La fecha es obligatoria");
        }

        if (socio == null) {
            throw new IllegalArgumentException("Debe seleccionar un socio");
        }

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
        if (estado == null || estado.isEmpty()) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }
        this.estado = estado;
    }

    public void setDuracionMeses(int duracionMeses) {
        if (duracionMeses < 1 || duracionMeses > 24) {
            throw new IllegalArgumentException("La duracion debe ser entre 1 y 24 meses");
        }
        this.duracionMeses = duracionMeses;
    }
}
