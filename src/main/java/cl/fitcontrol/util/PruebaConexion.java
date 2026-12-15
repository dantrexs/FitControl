package cl.fitcontrol.util;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {

        try {
            Connection conexion = ConexionBD.conectar();

            System.out.println("Conexion exitosa con MySQL");

            conexion.close();

        } catch (SQLException e) {
            System.out.println("Error al conectar con MySQL");
            System.out.println(e.getMessage());
        }
    }
}
