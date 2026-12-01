/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    private static final String URL =
            "jdbc:mysql://localhost:3306/mercadolibre_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "javauser";
    private static final String PASSWORD = "123456";

    public static Connection getConexion() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.err.println("No se encontró el driver de MySQL: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Error de conexión a MySQL: " + e.getMessage());
        }
        return null;
    }

    // Prueba rápida: ejecuta este archivo con Shift + F6 en NetBeans
    public static void main(String[] args) {
        try (Connection con = getConexion()) {
            if (con != null && !con.isClosed()) {
                System.out.println("Conexión exitosa a mercadolibre_db");
            }
        } catch (SQLException e) {
            System.err.println("Fallo al verificar la conexión: " + e.getMessage());
        }
    }
}