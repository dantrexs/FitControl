
package cl.fitcontrol.dao;

import cl.fitcontrol.modelo.Membresia;
import cl.fitcontrol.modelo.MembresiaBasica;
import cl.fitcontrol.modelo.MembresiaPremium;
import cl.fitcontrol.modelo.Socio;
import cl.fitcontrol.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class MembresiaDAO {

    // Registrar una membresia
    public void registrar(Membresia membresia) throws SQLException {

        String sql = "INSERT INTO membresia " +
                "(codigo, fecha_inicio, duracion_meses, estado, tipo, " +
                "clases_grupales, clases_personalizadas, id_socio) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, " +
                "(SELECT id_socio FROM socio WHERE rut = ?))";

        Connection conexion = ConexionBD.conectar();
        PreparedStatement consulta = conexion.prepareStatement(sql);

        consulta.setString(1, membresia.getCodigo());
        consulta.setDate(2, java.sql.Date.valueOf(membresia.getFechaInicio()));
        consulta.setInt(3, membresia.getDuracionMeses());
        consulta.setString(4, membresia.getEstado());

        if (membresia instanceof MembresiaBasica) {
            MembresiaBasica basica = (MembresiaBasica) membresia;
            consulta.setString(5, "Basica");
            consulta.setInt(6, basica.getClasesGrupales());
            consulta.setInt(7, 0);
        } else {
            MembresiaPremium premium = (MembresiaPremium) membresia;
            consulta.setString(5, "Premium");
            consulta.setInt(6, 0);
            consulta.setInt(7, premium.getClasesPersonalizadas());
        }

        consulta.setString(8, membresia.getSocio().getRut());

        consulta.executeUpdate();

        consulta.close();
        conexion.close();
    }

    // Listar membresias
    public ArrayList<Membresia> listar() throws SQLException {

        ArrayList<Membresia> lista = new ArrayList<>();

        String sql = "SELECT m.*, s.rut, s.nombre, s.telefono, s.correo " +
                "FROM membresia m INNER JOIN socio s " +
                "ON m.id_socio = s.id_socio";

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

            Membresia membresia;

            if (resultado.getString("tipo").equals("Basica")) {
                membresia = new MembresiaBasica(
                        resultado.getString("codigo"),
                        resultado.getDate("fecha_inicio").toLocalDate(),
                        resultado.getInt("duracion_meses"),
                        socio,
                        resultado.getInt("clases_grupales")
                );
            } else {
                membresia = new MembresiaPremium(
                        resultado.getString("codigo"),
                        resultado.getDate("fecha_inicio").toLocalDate(),
                        resultado.getInt("duracion_meses"),
                        socio,
                        resultado.getInt("clases_personalizadas")
                );
            }

            membresia.setEstado(resultado.getString("estado"));
            lista.add(membresia);
        }

        resultado.close();
        consulta.close();
        conexion.close();

        return lista;
    }

    // Modificar membresia
    public void modificar(Membresia membresia) throws SQLException {

        String sql = "UPDATE membresia SET estado = ?, duracion_meses = ? WHERE codigo = ?";

        Connection conexion = ConexionBD.conectar();
        PreparedStatement consulta = conexion.prepareStatement(sql);

        consulta.setString(1, membresia.getEstado());
        consulta.setInt(2, membresia.getDuracionMeses());
        consulta.setString(3, membresia.getCodigo());

        consulta.executeUpdate();

        consulta.close();
        conexion.close();
    }

    // Eliminar membresia
    public void eliminar(String codigo) throws SQLException {

        String sql = "DELETE FROM membresia WHERE codigo = ?";

        Connection conexion = ConexionBD.conectar();
        PreparedStatement consulta = conexion.prepareStatement(sql);

        consulta.setString(1, codigo);

        consulta.executeUpdate();

        consulta.close();
        conexion.close();
    }
}
