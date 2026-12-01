/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import dao.BitacoraDAO;
import dao.UsuarioDAO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import modelo.Usuario;
import vista.FrmLogin;
import vista.FrmMenu;
import vista.FrmRegistro;

public class CtrlLogin implements ActionListener {

    private final FrmLogin vista;
    private final UsuarioDAO dao;
    private final BitacoraDAO bitacoraDao = new BitacoraDAO();
    private boolean procesando = false;

    public CtrlLogin(FrmLogin vista, UsuarioDAO dao) {
        this.vista = vista;
        this.dao = dao;

        limpiarListeners(this.vista.btnIngresar);
        limpiarListeners(this.vista.btnRegistrar);
        limpiarListeners(this.vista.btnSalir);

        this.vista.btnIngresar.addActionListener(this);
        this.vista.btnRegistrar.addActionListener(this);
        this.vista.btnSalir.addActionListener(this);
    }

    private void limpiarListeners(JButton boton) {
        for (ActionListener al : boton.getActionListeners()) {
            boton.removeActionListener(al);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnIngresar) {
            iniciarSesion();
        } else if (e.getSource() == vista.btnRegistrar) {
            abrirRegistro();
        } else if (e.getSource() == vista.btnSalir) {
            System.exit(0);
        }
    }

    private void iniciarSesion() {
        if (procesando) return;
        String user = vista.txtUsuario.getText().trim();
        String pass = new String(vista.txtPassword.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Ingresa usuario y contraseña.");
            return;
        }

        procesando = true;
        vista.btnIngresar.setEnabled(false);

        try {
            Usuario u = dao.login(user, pass);
            if (u != null) {
                bitacoraDao.registrarAcceso(u.getUsuario(), "EXITOSO");
                FrmMenu menu = new FrmMenu();
                new CtrlMenu(menu, u.getRol());
                menu.setLocationRelativeTo(null);
                menu.setVisible(true);
                vista.dispose();
            } else {
                bitacoraDao.registrarAcceso(user, "FALLIDO");
                JOptionPane.showMessageDialog(vista, "Usuario o contraseña incorrectos.", "Acceso denegado", JOptionPane.ERROR_MESSAGE);
            }
        } finally {
            procesando = false;
            vista.btnIngresar.setEnabled(true);
        }
    }

    private void abrirRegistro() {
        FrmRegistro fReg = new FrmRegistro();
        fReg.setLocationRelativeTo(vista);

        fReg.btnGuardarRegistro.addActionListener(ev -> {
            String nom = fReg.txtNombre.getText().trim();
            String usr = fReg.txtUsuario.getText().trim();
            String pwd = new String(fReg.txtPassword.getPassword()).trim();
            String rol = fReg.cmbRol.getSelectedItem().toString();

            if (nom.isEmpty() || usr.isEmpty() || pwd.isEmpty()) {
                JOptionPane.showMessageDialog(fReg, "Completa todos los campos.");
                return;
            }

            Usuario nuevo = new Usuario();
            nuevo.setNombre(nom);
            nuevo.setUsuario(usr);
            nuevo.setPassword(pwd);
            nuevo.setRol(rol);

            if (dao.registrarUsuario(nuevo)) {
                bitacoraDao.registrarAcceso(usr, "NUEVO USUARIO CREADO");
                JOptionPane.showMessageDialog(fReg, "Usuario creado correctamente. Ya puedes iniciar sesión.");
                fReg.dispose();
            } else {
                JOptionPane.showMessageDialog(fReg, "No se pudo registrar el usuario (verifica que no esté duplicado).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        fReg.btnCancelar.addActionListener(ev -> fReg.dispose());
        fReg.setVisible(true);
    }
}