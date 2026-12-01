/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import dao.UsuarioDAO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Usuario;
import vista.FrmMenu;
import vista.FrmUsuarios;

public class CtrlUsuario implements ActionListener {

    private final FrmUsuarios vista;
    private final UsuarioDAO dao;
    private final String rolUsuario;
    private int idSeleccionado = -1;

    public CtrlUsuario(FrmUsuarios vista, UsuarioDAO dao, String rolUsuario) {
        this.vista = vista;
        this.dao = dao;
        this.rolUsuario = rolUsuario;

        this.vista.btnGuardar.addActionListener(this);
        this.vista.btnActualizar.addActionListener(this);
        this.vista.btnEliminar.addActionListener(this);
        this.vista.btnRegresar.addActionListener(this);

        this.vista.tblUsuarios.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = vista.tblUsuarios.getSelectedRow();
                if (fila != -1) {
                    idSeleccionado = Integer.parseInt(vista.tblUsuarios.getValueAt(fila, 0).toString());
                    vista.txtNombre.setText(vista.tblUsuarios.getValueAt(fila, 1).toString());
                    vista.txtUsuario.setText(vista.tblUsuarios.getValueAt(fila, 2).toString());
                    vista.txtPassword.setText(vista.tblUsuarios.getValueAt(fila, 3).toString());
                    vista.cmbRol.setSelectedItem(vista.tblUsuarios.getValueAt(fila, 4).toString());
                }
            }
        });

        listar();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnGuardar) {
            Usuario u = capturarDatos();
            if (u != null && dao.registrarUsuario(u)) {
                JOptionPane.showMessageDialog(vista, "Usuario registrado.");
                limpiar();
                listar();
            }
        } else if (e.getSource() == vista.btnActualizar) {
            if (idSeleccionado == -1) return;
            Usuario u = capturarDatos();
            if (u != null) {
                u.setId(idSeleccionado);
                if (dao.actualizarUsuario(u)) {
                    JOptionPane.showMessageDialog(vista, "Usuario actualizado.");
                    limpiar();
                    listar();
                }
            }
        } else if (e.getSource() == vista.btnEliminar) {
            if (idSeleccionado != -1 && dao.eliminarUsuario(idSeleccionado)) {
                JOptionPane.showMessageDialog(vista, "Usuario eliminado.");
                limpiar();
                listar();
            }
        } else if (e.getSource() == vista.btnRegresar) {
            FrmMenu fMenu = new FrmMenu();
            new CtrlMenu(fMenu, rolUsuario);
            fMenu.setLocationRelativeTo(null);
            fMenu.setVisible(true);
            vista.dispose();
        }
    }

    private Usuario capturarDatos() {
        String nom = vista.txtNombre.getText().trim();
        String usr = vista.txtUsuario.getText().trim();
        String pwd = vista.txtPassword.getText().trim();
        if (nom.isEmpty() || usr.isEmpty() || pwd.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Completa todos los campos.");
            return null;
        }
        Usuario u = new Usuario();
        u.setNombre(nom);
        u.setUsuario(usr);
        u.setPassword(pwd);
        u.setRol(vista.cmbRol.getSelectedItem().toString());
        return u;
    }

    private void listar() {
        List<Usuario> lista = dao.listarUsuarios();
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        model.addColumn("ID");
        model.addColumn("NOMBRE");
        model.addColumn("USUARIO");
        model.addColumn("PASSWORD");
        model.addColumn("ROL");

        for (Usuario u : lista) {
            model.addRow(new Object[]{u.getId(), u.getNombre(), u.getUsuario(), u.getPassword(), u.getRol()});
        }
        vista.tblUsuarios.setModel(model);
    }

    private void limpiar() {
        idSeleccionado = -1;
        vista.txtNombre.setText("");
        vista.txtUsuario.setText("");
        vista.txtPassword.setText("");
    }
}