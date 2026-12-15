package cl.fitcontrol.dao;

import cl.fitcontrol.modelo.Socio;
import cl.fitcontrol.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class SocioDAO {

    // Registrar un socio
    public void registrar(Socio socio) throws SQLException {

        String sql = "INSERT INTO socio (rut, nombre, telefono, correo) VALUES (?, ?, ?, ?)";

        Connection conexion = ConexionBD.conectar();
        PreparedStatement consulta = conexion.prepareStatement(sql);

        consulta.setString(1, socio.getRut());
        consulta.setString(2, socio.getNombre());
        consulta.setString(3, socio.getTelefono());
        consulta.setString(4, socio.getCorreo());

        consulta.executeUpdate();

        consulta.close();
        conexion.close();
    }

    // Listar todos los socios
    public ArrayList<Socio> listar() throws SQLException {

        ArrayList<Socio> lista = new ArrayList<>();

        String sql = "SELECT * FROM socio";

        Connection conexion = ConexionBD.conectar();
        PreparedStatement consulta = conexion.prepareStatement(sql);
        ResultSet resultado = consulta.executeQuery();

        while (resultado.next()) {

            Socio socio = new Socio(
                    resultado.getString("rut"),
                    resultado.getString("nombre"),
                    resultado.getString("telefono"),
                    resultado.getString("correo")
            );

            lista.add(socio);
        }

        resultado.close();
        consulta.close();
        conexion.close();

        return lista;
    }

    // Modificar un socio
    public void modificar(Socio socio) throws SQLException {

        String sql = "UPDATE socio SET nombre = ?, telefono = ?, correo = ? WHERE rut = ?";

        Connection conexion = ConexionBD.conectar();
        PreparedStatement consulta = conexion.prepareStatement(sql);

        consulta.setString(1, socio.getNombre());
        consulta.setString(2, socio.getTelefono());
        consulta.setString(3, socio.getCorreo());
        consulta.setString(4, socio.getRut());

        consulta.executeUpdate();

        consulta.close();
        conexion.close();
    }

    // Eliminar un socio
    public void eliminar(String rut) throws SQLException {

        String sql = "DELETE FROM socio WHERE rut = ?";

        Connection conexion = ConexionBD.conectar();
        PreparedStatement consulta = conexion.prepareStatement(sql);

        consulta.setString(1, rut);

        consulta.executeUpdate();

        consulta.close();
        conexion.close();
    }
}
