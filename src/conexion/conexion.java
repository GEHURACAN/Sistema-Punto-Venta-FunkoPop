/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class conexion {

    private static final String HOST = "bd-funkos-tesoem-proyecto-funkos.a.aivencloud.com";
    private static final String PUERTO = "13253";
    private static final String BASE_DATOS = "pop_funkos";
    private static final String USUARIO = "avnadmin";
    private static final String PASSWORD = "TU_CONTRASEÑA_AQUI";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BASE_DATOS
            + "?sslMode=REQUIRED&useTimezone=true&serverTimezone=America/Mexico_City&allowPublicKeyRetrieval=true";

    public static Connection getConexion() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, USUARIO, PASSWORD);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "Error: No se encontró el driver mysql-connector-j.\n" + e.getMessage());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error de conexión a Aiven (" + BASE_DATOS + "):\n" + e.getMessage());
        }
        return con;
    }

    // Método opcional por si alguna de tus clases DAO llama a conectar() en lugar de getConexion()
    public Connection conectar() {
        return getConexion();
    }
}