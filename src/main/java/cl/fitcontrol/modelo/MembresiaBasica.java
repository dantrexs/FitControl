package cl.fitcontrol.modelo;

import java.time.LocalDate;

public class MembresiaBasica extends Membresia {

    private int clasesGrupales;

    public MembresiaBasica(String codigo, LocalDate fechaInicio,
                           int duracionMeses, Socio socio,
                           int clasesGrupales) {

        super(codigo, fechaInicio, duracionMeses, socio);

        if (clasesGrupales < 0 || clasesGrupales > 12) {
            throw new IllegalArgumentException("Las clases grupales deben ser entre 0 y 12");
        }

        this.clasesGrupales = clasesGrupales;
    }

    public int getClasesGrupales() {
        return clasesGrupales;
    }

    public void setClasesGrupales(int clasesGrupales) {
        if (clasesGrupales < 0 || clasesGrupales > 12) {
            throw new IllegalArgumentException("Las clases grupales deben ser entre 0 y 12");
        }

        this.clasesGrupales = clasesGrupales;
    }

    @Override
    public double calcularPrecio() {
        return 20000 * getDuracionMeses();
    }
}
