/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import java.awt.Color;
import java.awt.Font;
import javax.swing.*;

public class FrmRegistro extends JFrame {
    public JTextField txtNombre;
    public JTextField txtUsuario;
    public JPasswordField txtPassword;
    public JComboBox<String> cmbRol;
    public JButton btnGuardarRegistro;
    public JButton btnCancelar;

    public FrmRegistro() {
        setTitle("Registro de Nuevo Usuario");
        setSize(400, 340);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(138, 143, 255));

        JLabel lblTit = new JLabel("CREAR CUENTA DE USUARIO", SwingConstants.CENTER);
        lblTit.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTit.setBounds(30, 18, 330, 28);
        add(lblTit);

        JLabel l1 = new JLabel("Nombre:");
        l1.setBounds(40, 65, 90, 25);
        add(l1);
        txtNombre = new JTextField();
        txtNombre.setBounds(140, 65, 200, 26);
        add(txtNombre);

        JLabel l2 = new JLabel("Usuario:");
        l2.setBounds(40, 105, 90, 25);
        add(l2);
        txtUsuario = new JTextField();
        txtUsuario.setBounds(140, 105, 200, 26);
        add(txtUsuario);

        JLabel l3 = new JLabel("Contraseña:");
        l3.setBounds(40, 145, 90, 25);
        add(l3);
        txtPassword = new JPasswordField();
        txtPassword.setBounds(140, 145, 200, 26);
        add(txtPassword);

        JLabel l4 = new JLabel("Rol:");
        l4.setBounds(40, 185, 90, 25);
        add(l4);
        cmbRol = new JComboBox<>(new String[]{"Consultor", "Admin"});
        cmbRol.setBounds(140, 185, 200, 26);
        add(cmbRol);

        btnGuardarRegistro = new JButton("GUARDAR");
        btnGuardarRegistro.setBounds(65, 240, 120, 32);
        add(btnGuardarRegistro);

        btnCancelar = new JButton("CANCELAR");
        btnCancelar.setBounds(205, 240, 120, 32);
        add(btnCancelar);
    }
}