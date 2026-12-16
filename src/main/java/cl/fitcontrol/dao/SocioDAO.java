package cl.fitcontrol.dao;

import cl.fitcontrol.modelo.Socio;
import java.sql.SQLException;
import java.util.ArrayList;

public interface SocioDAO {

    void registrar(Socio socio) throws SQLException;

    ArrayList<Socio> listar() throws SQLException;

    void modificar(Socio socio) throws SQLException;

    void eliminar(String rut) throws SQLException;
}
