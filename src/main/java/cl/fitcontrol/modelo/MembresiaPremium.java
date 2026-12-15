package cl.fitcontrol.modelo;

import java.time.LocalDate;

public class MembresiaPremium extends Membresia {

    private int clasesPersonalizadas;

    public MembresiaPremium(String codigo, LocalDate fechaInicio,
                            int duracionMeses, Socio socio,
                            int clasesPersonalizadas) {

        super(codigo, fechaInicio, duracionMeses, socio);
        this.clasesPersonalizadas = clasesPersonalizadas;
    }

    public int getClasesPersonalizadas() {
        return clasesPersonalizadas;
    }

    public void setClasesPersonalizadas(int clasesPersonalizadas) {
        this.clasesPersonalizadas = clasesPersonalizadas;
    }

    @Override
    public double calcularPrecio() {
        return 35000 * getDuracionMeses();
    }
}
