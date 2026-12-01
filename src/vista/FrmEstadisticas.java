/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import java.awt.Color;
import javax.swing.*;

public class FrmEstadisticas extends JFrame {
    public JTable tblVentas, tblCalificaciones, tblBitacora;
    public JButton btnRegresar;

    public FrmEstadisticas() {
        setTitle("Estadísticas y Bitácora");
        setSize(900, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(138, 143, 255));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBounds(30, 25, 825, 400);

        tblVentas = new JTable();
        tabs.addTab("Ventas por Producto", new JScrollPane(tblVentas));

        tblCalificaciones = new JTable();
        tabs.addTab("Calificaciones", new JScrollPane(tblCalificaciones));

        tblBitacora = new JTable();
        tabs.addTab("Bitácora de Accesos", new JScrollPane(tblBitacora));

        add(tabs);

        btnRegresar = new JButton("<<<");
        btnRegresar.setBounds(30, 435, 80, 30);
        add(btnRegresar);
    }
}