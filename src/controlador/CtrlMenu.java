package controlador;

import dao.ProductoDAO;
import dao.UsuarioDAO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;
import modelo.Producto;
import vista.Bitacora_Acceso;
import vista.FrmCoonsultor;
import vista.FrmInventariointer;
import vista.FrmLogin;
import vista.FrmMenu;
import vista.FrmReportes;
import vista.FrmUsuarios;

public class CtrlMenu implements ActionListener {

    private final FrmMenu vista;
    private final String rolUsuario;

    public CtrlMenu(FrmMenu vista, String rolUsuario) {
        this.vista = vista;
        this.rolUsuario = rolUsuario;

        this.vista.btnInventario.addActionListener(this);
        this.vista.btnVentas.addActionListener(this);
        this.vista.btnUsuarios.addActionListener(this);
        this.vista.btnReportes.addActionListener(this);
        this.vista.btnBitacora.addActionListener(this);
        this.vista.btnSalir.addActionListener(this);
    }

    private boolean esAdmin() {
        return rolUsuario != null && (rolUsuario.equalsIgnoreCase("Admin") || rolUsuario.equalsIgnoreCase("Administrador"));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnInventario) {
            if (!esAdmin()) {
                JOptionPane.showMessageDialog(vista, "Acceso denegado. Solo Admin puede gestionar inventario.");
                return;
            }
            FrmInventariointer fInv = new FrmInventariointer();
            new CtrlProducto(new Producto(), new ProductoDAO(), fInv, rolUsuario);
            fInv.setLocationRelativeTo(null);
            fInv.setVisible(true);
            vista.dispose();
        } else if (e.getSource() == vista.btnVentas) {
            FrmCoonsultor fCons = new FrmCoonsultor();
            new CtrlConsultor(new Producto(), new ProductoDAO(), fCons, rolUsuario);
            fCons.setLocationRelativeTo(null);
            fCons.setVisible(true);
            vista.dispose();
        } else if (e.getSource() == vista.btnUsuarios) {
            if (!esAdmin()) {
                JOptionPane.showMessageDialog(vista, "Acceso denegado. Solo Admin puede gestionar usuarios.");
                return;
            }
            FrmUsuarios fUser = new FrmUsuarios();
            new CtrlUsuario(fUser, new UsuarioDAO(), rolUsuario);
            fUser.setLocationRelativeTo(null);
            fUser.setVisible(true);
            vista.dispose();
        } else if (e.getSource() == vista.btnReportes) {
            if (!esAdmin()) {
                JOptionPane.showMessageDialog(vista, "Acceso denegado. Solo Admin puede ver reportes.");
                return;
            }
            FrmReportes fRep = new FrmReportes();
            new CtrlReportes(fRep, rolUsuario);
            fRep.setLocationRelativeTo(null);
            fRep.setVisible(true);
            vista.dispose();
        } else if (e.getSource() == vista.btnBitacora) {
            if (!esAdmin()) {
                JOptionPane.showMessageDialog(vista, "Acceso denegado. Solo Admin puede ver la bitácora.");
                return;
            }
            Bitacora_Acceso fBit = new Bitacora_Acceso();
            new CtrlBitacora(fBit, rolUsuario);
            fBit.setLocationRelativeTo(null);
            fBit.setVisible(true);
            vista.dispose();
        } else if (e.getSource() == vista.btnSalir) {
            FrmLogin fLogin = new FrmLogin();
            new CtrlLogin(fLogin, new UsuarioDAO());
            fLogin.setLocationRelativeTo(null);
            fLogin.setVisible(true);
            vista.dispose();
        }
    }
}