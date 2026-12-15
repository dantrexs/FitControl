
package cl.fitcontrol.modelo;

public class Socio {

    private String rut;
    private String nombre;
    private String telefono;
    private String correo;

    public Socio(String rut, String nombre, String telefono, String correo) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isEmpty()) {
            throw new IllegalArgumentException("El RUT es obligatorio");
        }
        this.rut = rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.length() != 9) {
            throw new IllegalArgumentException("El telefono debe tener 9 digitos");
        }
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.contains("@")) {
            throw new IllegalArgumentException("El correo no es valido");
        }
        this.correo = correo;
    }

    @Override
    public String toString() {
        return nombre + " - " + rut;
    }
}

