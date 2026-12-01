/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import conexion.conexion;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;
import vista.FrmEstadisticas;
import vista.FrmMenu;

public class CtrlEstadisticas implements ActionListener {

    private final FrmEstadisticas vista;
    private final String rolUsuario;
    private final conexion cn = new conexion();

    public CtrlEstadisticas(FrmEstadisticas vista, String rolUsuario) {
        this.vista = vista;
        this.rolUsuario = rolUsuario;
        this.vista.btnRegresar.addActionListener(this);

        cargarVentas();
        cargarCalificaciones();
        cargarBitacora();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnRegresar) {
            FrmMenu fMenu = new FrmMenu();
            new CtrlMenu(fMenu, rolUsuario);
            fMenu.setLocationRelativeTo(null);
            fMenu.setVisible(true);
            vista.dispose();
        }
    }

    private void cargarVentas() {
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("PRODUCTO");
        model.addColumn("FRANQUICIA");
        model.addColumn("UNIDADES VENDIDAS");
        model.addColumn("INGRESO TOTAL ($)");

        String sql = "SELECT nombre_producto, franquicia, SUM(cantidad) AS total_cant, SUM(total) AS total_dinero "
                   + "FROM ventas GROUP BY nombre_producto, franquicia ORDER BY total_cant DESC";
        try (Connection con = cn.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("nombre_producto"),
                    rs.getString("franquicia"),
                    rs.getInt("total_cant"),
                    String.format("$%.2f", rs.getDouble("total_dinero"))
                });
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar estadísticas de ventas: " + e.getMessage());
        }
        if (vista.tblVentas != null) vista.tblVentas.setModel(model);
    }

    private void cargarCalificaciones() {
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("PRODUCTO");
        model.addColumn("PROMEDIO (1-5)");
        model.addColumn("VOTOS");

        String sql = "SELECT nombre_producto, AVG(calificacion) AS prom, COUNT(*) AS votos "
                   + "FROM calificaciones GROUP BY nombre_producto ORDER BY prom DESC";
        try (Connection con = cn.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("nombre_producto"),
                    String.format("%.1f ★", rs.getDouble("prom")),
                    rs.getInt("votos")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar calificaciones: " + e.getMessage());
        }
        if (vista.tblCalificaciones != null) vista.tblCalificaciones.setModel(model);
    }

    private void cargarBitacora() {
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("USUARIO");
        model.addColumn("ROL");
        model.addColumn("FECHA Y HORA");

        String sql = "SELECT usuario, rol, fecha FROM bitacora ORDER BY id DESC LIMIT 50";
        try (Connection con = cn.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("usuario"),
                    rs.getString("rol"),
                    rs.getString("fecha")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar bitácora: " + e.getMessage());
        }
        if (vista.tblBitacora != null) vista.tblBitacora.setModel(model);
    }
}
