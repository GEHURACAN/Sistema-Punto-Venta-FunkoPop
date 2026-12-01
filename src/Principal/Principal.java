/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Principal;

import controlador.CtrlLogin;
import dao.UsuarioDAO;
import javax.swing.UIManager;
import vista.FrmLogin;

public class Principal {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        FrmLogin login = new FrmLogin();
        new CtrlLogin(login, new UsuarioDAO());
        login.setLocationRelativeTo(null);
        login.setVisible(true);
    }
}
