package cl.fitcontrol.dao;

import cl.fitcontrol.modelo.Membresia;
import java.sql.SQLException;
import java.util.ArrayList;

public interface MembresiaDAO {

    void registrar(Membresia membresia) throws SQLException;

    ArrayList<Membresia> listar() throws SQLException;

    void modificar(Membresia membresia) throws SQLException;

    void eliminar(String codigo) throws SQLException;
}
