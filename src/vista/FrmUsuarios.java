/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import java.awt.Color;
import javax.swing.*;

public class FrmUsuarios extends JFrame {
    public JTextField txtNombre, txtUsuario, txtPassword;
    public JComboBox<String> cmbRol;
    public JTable tblUsuarios;
    public JButton btnGuardar, btnActualizar, btnEliminar, btnRegresar;

    public FrmUsuarios() {
        setTitle("Gestión de Usuarios");
        setSize(820, 440);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(138, 143, 255));

        JLabel l1 = new JLabel("Nombre:"); l1.setBounds(30, 40, 80, 25); add(l1);
        txtNombre = new JTextField(); txtNombre.setBounds(115, 40, 170, 25); add(txtNombre);

        JLabel l2 = new JLabel("Usuario:"); l2.setBounds(30, 80, 80, 25); add(l2);
        txtUsuario = new JTextField(); txtUsuario.setBounds(115, 80, 170, 25); add(txtUsuario);

        JLabel l3 = new JLabel("Password:"); l3.setBounds(30, 120, 80, 25); add(l3);
        txtPassword = new JTextField(); txtPassword.setBounds(115, 120, 170, 25); add(txtPassword);

        JLabel l4 = new JLabel("Rol:"); l4.setBounds(30, 160, 80, 25); add(l4);
        cmbRol = new JComboBox<>(new String[]{"Administrador", "Consultor"});
        cmbRol.setBounds(115, 160, 170, 25);
        add(cmbRol);

        btnGuardar = new JButton("GUARDAR"); btnGuardar.setBounds(30, 215, 120, 30); add(btnGuardar);
        btnActualizar = new JButton("ACTUALIZAR"); btnActualizar.setBounds(165, 215, 120, 30); add(btnActualizar);
        btnEliminar = new JButton("ELIMINAR"); btnEliminar.setBounds(30, 255, 255, 30); add(btnEliminar);
        btnRegresar = new JButton("<<<"); btnRegresar.setBounds(30, 330, 70, 30); add(btnRegresar);

        tblUsuarios = new JTable();
        JScrollPane scroll = new JScrollPane(tblUsuarios);
        scroll.setBounds(310, 40, 470, 320);
        add(scroll);
    }
}