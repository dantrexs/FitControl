package cl.fitcontrol.repository;

import cl.fitcontrol.dao.SocioDAO;
import cl.fitcontrol.dao.SocioDAOImpl;
import cl.fitcontrol.dao.MembresiaDAO;
import cl.fitcontrol.dao.MembresiaDAOImpl;
import cl.fitcontrol.modelo.Socio;
import cl.fitcontrol.modelo.Membresia;

import java.sql.SQLException;
import java.util.ArrayList;

public class FitControlRepository {

    private final SocioDAO socioDAO;
    private final MembresiaDAO membresiaDAO;

    public FitControlRepository() {
        socioDAO = new SocioDAOImpl();
        membresiaDAO = new MembresiaDAOImpl();
    }

    // OPERACIONES DE SOCIOS

    public void registrarSocio(Socio socio) throws SQLException {
        socioDAO.registrar(socio);
    }

    public ArrayList<Socio> listarSocios() throws SQLException {
        return socioDAO.listar();
    }

    public void modificarSocio(Socio socio) throws SQLException {
        socioDAO.modificar(socio);
    }

    public void eliminarSocio(String rut) throws SQLException {
        socioDAO.eliminar(rut);
    }

    // OPERACIONES DE MEMBRESIAS

    public void registrarMembresia(Membresia membresia) throws SQLException {
        membresiaDAO.registrar(membresia);
    }

    public ArrayList<Membresia> listarMembresias() throws SQLException {
        return membresiaDAO.listar();
    }

    public void modificarMembresia(Membresia membresia) throws SQLException {
        membresiaDAO.modificar(membresia);
    }

    public void eliminarMembresia(String codigo) throws SQLException {
        membresiaDAO.eliminar(codigo);
    }
}
