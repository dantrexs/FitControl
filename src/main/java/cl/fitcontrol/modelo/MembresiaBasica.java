package cl.fitcontrol.modelo;

import java.time.LocalDate;

public class MembresiaBasica extends Membresia {

    private int clasesGrupales;

    public MembresiaBasica(String codigo, LocalDate fechaInicio,
                           int duracionMeses, Socio socio,
                           int clasesGrupales) {

        super(codigo, fechaInicio, duracionMeses, socio);
        this.clasesGrupales = clasesGrupales;
    }

    public int getClasesGrupales() {
        return clasesGrupales;
    }

    public void setClasesGrupales(int clasesGrupales) {
        this.clasesGrupales = clasesGrupales;
    }

    @Override
    public double calcularPrecio() {
        return 20000 * getDuracionMeses();
    }
}
