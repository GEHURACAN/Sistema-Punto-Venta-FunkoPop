/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import conexion.conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class BitacoraDAO {

    private final conexion cn = new conexion();

    public void registrarAcceso(String user, String estado) {
        String sql = "INSERT INTO bitacora_acceso (user, fecha, hora, estado) VALUES (?, CURDATE(), CURTIME(), UPPER(?))";
        try (Connection con = cn.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, estado);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al registrar bitácora: " + e.getMessage());
        }
    }
}