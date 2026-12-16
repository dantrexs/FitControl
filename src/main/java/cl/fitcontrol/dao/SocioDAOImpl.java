package cl.fitcontrol.dao;

import cl.fitcontrol.modelo.Socio;
import cl.fitcontrol.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;

public class SocioDAOImpl implements SocioDAO {

    @Override
    public void registrar(Socio socio) throws SQLException {
        String sql = "INSERT INTO socio (rut, nombre, telefono, correo) VALUES (?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setString(1, socio.getRut());
            consulta.setString(2, socio.getNombre());
            consulta.setString(3, socio.getTelefono());
            consulta.setString(4, socio.getCorreo());

            consulta.executeUpdate();
        }
    }

    @Override
    public ArrayList<Socio> listar() throws SQLException {
        ArrayList<Socio> lista = new ArrayList<>();
        String sql = "SELECT * FROM socio";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {

            while (resultado.next()) {
                Socio socio = new Socio(
                        resultado.getString("rut"),
                        resultado.getString("nombre"),
                        resultado.getString("telefono"),
                        resultado.getString("correo")
                );

                lista.add(socio);
            }
        }

        return lista;
    }

    @Override
    public void modificar(Socio socio) throws SQLException {
        String sql = "UPDATE socio SET nombre = ?, telefono = ?, correo = ? WHERE rut = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setString(1, socio.getNombre());
            consulta.setString(2, socio.getTelefono());
            consulta.setString(3, socio.getCorreo());
            consulta.setString(4, socio.getRut());

            consulta.executeUpdate();
        }
    }

    @Override
    public void eliminar(String rut) throws SQLException {
        String sql = "DELETE FROM socio WHERE rut = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setString(1, rut);
            consulta.executeUpdate();
        }
    }
}
