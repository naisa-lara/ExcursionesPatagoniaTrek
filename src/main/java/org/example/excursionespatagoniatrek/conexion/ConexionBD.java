package org.example.excursionespatagoniatrek.conexion;

import org.example.excursionespatagoniatrek.exception.AccesoDatosException;

import java.rmi.AccessException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL= "jdbc:mysql://localhost:3306/patagonia_trek";
    private static final String USUARIO = "";
    private static final String CLAVE = "";

    public static Connection obtener() {
        try {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e) {
            throw new AccesoDatosException(
                    "No se pudo conectar a MySQL, revise que XAMPP este encendido y que exista la base de patagonia_trek.",e);
        }
    }

    public static void cerrar(Connection conexion){
        if(conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.out.println("No se pudo cerrar la conexion: " + e.getMessage());

            }
        }
    }
}
