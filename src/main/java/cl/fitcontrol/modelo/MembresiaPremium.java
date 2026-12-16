
package cl.fitcontrol.modelo;

import java.time.LocalDate;

public class MembresiaPremium extends Membresia {

    private int clasesPersonalizadas;
    private boolean asesoriaNutricional;

    public MembresiaPremium(String codigo, LocalDate fechaInicio,
                            int duracionMeses, Socio socio,
                            int clasesPersonalizadas,
                            boolean asesoriaNutricional) {

        super(codigo, fechaInicio, duracionMeses, socio);

        if (clasesPersonalizadas < 0 || clasesPersonalizadas > 20) {
            throw new IllegalArgumentException(
                    "Las clases personalizadas deben ser entre 0 y 20"
            );
        }

        this.clasesPersonalizadas = clasesPersonalizadas;
        this.asesoriaNutricional = asesoriaNutricional;
    }

    public int getClasesPersonalizadas() {
        return clasesPersonalizadas;
    }

    public void setClasesPersonalizadas(int clasesPersonalizadas) {

        if (clasesPersonalizadas < 0 || clasesPersonalizadas > 20) {
            throw new IllegalArgumentException(
                    "Las clases personalizadas deben ser entre 0 y 20"
            );
        }

        this.clasesPersonalizadas = clasesPersonalizadas;
    }

    public boolean isAsesoriaNutricional() {
        return asesoriaNutricional;
    }

    public void setAsesoriaNutricional(boolean asesoriaNutricional) {
        this.asesoriaNutricional = asesoriaNutricional;
    }

    @Override
    public double calcularPrecio() {
        return 35000 * getDuracionMeses();
    }
}
