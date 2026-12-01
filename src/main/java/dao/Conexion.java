/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author lupis
 */
public class Conexion {
    private static final String URL = "jdbc:mysql://localhost:3306/portfolio_db";
    private static final String USER = "javauser";
    private static final String PASSWORD = "123456";

    public static Connection getConexion() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); 
            con = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Conexión exitosa a la base de datos");
        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        } catch (ClassNotFoundException ex) {
            System.getLogger(Conexion.class.getName())
                    .log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return con;
    }
}
