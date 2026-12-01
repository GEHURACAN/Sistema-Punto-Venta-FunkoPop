/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import java.awt.Color;
import java.awt.Font;
import javax.swing.*;

public class FrmLogin extends JFrame {
    public JTextField txtUsuario;
    public JPasswordField txtPassword;
    public JButton btnIngresar;
    public JButton btnRegistrar;
    public JButton btnSalir;

    public FrmLogin() {
        setTitle("Inicio de Sesión - Funko Pop's");
        setSize(420, 390);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(142, 142, 142));

        JPanel pnlHeader = new JPanel();
        pnlHeader.setBackground(new Color(138, 143, 255));
        pnlHeader.setBounds(0, 0, 420, 65);
        pnlHeader.setLayout(null);
        JLabel lblTitulo = new JLabel("FUNKO POP'S - ACCESO", SwingConstants.CENTER);
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblTitulo.setBounds(0, 18, 410, 28);
        pnlHeader.add(lblTitulo);
        add(pnlHeader);

        JLabel lblU = new JLabel("USER:", SwingConstants.RIGHT);
        lblU.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblU.setBounds(45, 95, 100, 25);
        add(lblU);

        txtUsuario = new JTextField();
        txtUsuario.setBounds(160, 95, 195, 26);
        add(txtUsuario);

        JLabel lblP = new JLabel("PASSWORD:", SwingConstants.RIGHT);
        lblP.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblP.setBounds(45, 140, 100, 25);
        add(lblP);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(160, 140, 195, 26);
        add(txtPassword);

        btnIngresar = new JButton("INGRESAR");
        btnIngresar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnIngresar.setBounds(45, 195, 315, 32);
        add(btnIngresar);

        btnRegistrar = new JButton("REGISTRAR");
        btnRegistrar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnRegistrar.setBounds(45, 240, 315, 32);
        add(btnRegistrar);

        btnSalir = new JButton("SALIR");
        btnSalir.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnSalir.setBounds(45, 285, 315, 32);
        add(btnSalir);
    }
}