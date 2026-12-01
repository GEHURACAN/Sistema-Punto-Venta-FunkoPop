/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import conexion.conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class VentaDAO {

    private final conexion cn = new conexion();

    public boolean registrarVenta(int idProducto, String nombreProducto, String franquicia, int cantidad, double precioUnitario) {
        String sql = "INSERT INTO ventas (id_producto, nombre_producto, franquicia, cantidad, precio_unitario, total) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = cn.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            ps.setString(2, nombreProducto);
            ps.setString(3, franquicia);
            ps.setInt(4, cantidad);
            ps.setDouble(5, precioUnitario);
            ps.setDouble(6, precioUnitario * cantidad);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al registrar venta: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarCalificacion(int idProducto, String nombreProducto, int calificacion) {
        String sql = "INSERT INTO calificaciones (id_producto, nombre_producto, calificacion) VALUES (?, ?, ?)";
        try (Connection con = cn.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            ps.setString(2, nombreProducto);
            ps.setInt(3, calificacion);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al registrar calificación: " + e.getMessage());
            return false;
        }
    }
}
