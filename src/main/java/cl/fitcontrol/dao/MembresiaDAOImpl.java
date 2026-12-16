
package cl.fitcontrol.dao;

import cl.fitcontrol.modelo.Membresia;
import cl.fitcontrol.modelo.MembresiaBasica;
import cl.fitcontrol.modelo.MembresiaPremium;
import cl.fitcontrol.modelo.Socio;
import cl.fitcontrol.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;

public class MembresiaDAOImpl implements MembresiaDAO {

    @Override
    public void registrar(Membresia membresia) throws SQLException {

        String sql = "INSERT INTO membresia " +
                "(codigo, fecha_inicio, duracion_meses, estado, tipo, " +
                "clases_grupales, clases_personalizadas, " +
                "acceso_maquinas, asesoria_nutricional, id_socio) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, " +
                "(SELECT id_socio FROM socio WHERE rut = ?))";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setString(1, membresia.getCodigo());
            consulta.setDate(2, Date.valueOf(membresia.getFechaInicio()));
            consulta.setInt(3, membresia.getDuracionMeses());
            consulta.setString(4, membresia.getEstado());

            if (membresia instanceof MembresiaBasica) {

                MembresiaBasica basica = (MembresiaBasica) membresia;

                consulta.setString(5, "Basica");
                consulta.setInt(6, basica.getClasesGrupales());
                consulta.setInt(7, 0);
                consulta.setBoolean(8, basica.isAccesoMaquinas());
                consulta.setBoolean(9, false);

            } else if (membresia instanceof MembresiaPremium) {

                MembresiaPremium premium = (MembresiaPremium) membresia;

                consulta.setString(5, "Premium");
                consulta.setInt(6, 0);
                consulta.setInt(7, premium.getClasesPersonalizadas());
                consulta.setBoolean(8, false);
                consulta.setBoolean(9, premium.isAsesoriaNutricional());

            } else {
                throw new SQLException("Tipo de membresia no valido");
            }

            consulta.setString(10, membresia.getSocio().getRut());

            consulta.executeUpdate();
        }
    }

    @Override
    public ArrayList<Membresia> listar() throws SQLException {

        ArrayList<Membresia> lista = new ArrayList<>();

        String sql = "SELECT m.*, s.rut, s.nombre, s.telefono, s.correo " +
                "FROM membresia m INNER JOIN socio s " +
                "ON m.id_socio = s.id_socio";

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

                Membresia membresia;

                if ("Basica".equals(resultado.getString("tipo"))) {

                    membresia = new MembresiaBasica(
                            resultado.getString("codigo"),
                            resultado.getDate("fecha_inicio").toLocalDate(),
                            resultado.getInt("duracion_meses"),
                            socio,
                            resultado.getInt("clases_grupales"),
                            resultado.getBoolean("acceso_maquinas")
                    );

                } else {

                    membresia = new MembresiaPremium(
                            resultado.getString("codigo"),
                            resultado.getDate("fecha_inicio").toLocalDate(),
                            resultado.getInt("duracion_meses"),
                            socio,
                            resultado.getInt("clases_personalizadas"),
                            resultado.getBoolean("asesoria_nutricional")
                    );
                }

                membresia.setEstado(resultado.getString("estado"));

                lista.add(membresia);
            }
        }

        return lista;
    }

    @Override
    public void modificar(Membresia membresia) throws SQLException {

        String sql = "UPDATE membresia SET estado = ?, " +
                "duracion_meses = ?, clases_grupales = ?, " +
                "clases_personalizadas = ?, acceso_maquinas = ?, " +
                "asesoria_nutricional = ? WHERE codigo = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setString(1, membresia.getEstado());
            consulta.setInt(2, membresia.getDuracionMeses());

            if (membresia instanceof MembresiaBasica) {

                MembresiaBasica basica = (MembresiaBasica) membresia;

                consulta.setInt(3, basica.getClasesGrupales());
                consulta.setInt(4, 0);
                consulta.setBoolean(5, basica.isAccesoMaquinas());
                consulta.setBoolean(6, false);

            } else if (membresia instanceof MembresiaPremium) {

                MembresiaPremium premium = (MembresiaPremium) membresia;

                consulta.setInt(3, 0);
                consulta.setInt(4, premium.getClasesPersonalizadas());
                consulta.setBoolean(5, false);
                consulta.setBoolean(6, premium.isAsesoriaNutricional());

            } else {
                throw new SQLException("Tipo de membresia no valido");
            }

            consulta.setString(7, membresia.getCodigo());

            consulta.executeUpdate();
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {

        String sql = "DELETE FROM membresia WHERE codigo = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setString(1, codigo);
            consulta.executeUpdate();
        }
    }
}
