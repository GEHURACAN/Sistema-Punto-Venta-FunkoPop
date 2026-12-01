package controlador;

import conexion.conexion;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;
import vista.Bitacora_Acceso;
import vista.FrmMenu;

public class CtrlBitacora implements ActionListener {

    private final Bitacora_Acceso vista;
    private final String rolUsuario;
    private final conexion cn = new conexion();

    public CtrlBitacora(Bitacora_Acceso vista, String rolUsuario) {
        this.vista = vista;
        this.rolUsuario = rolUsuario;
        this.vista.btnRegresar.addActionListener(this);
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

    private void cargarBitacora() {
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        model.addColumn("ID");
        model.addColumn("USER");
        model.addColumn("FECHA");
        model.addColumn("HORA");
        model.addColumn("ESTADO");

        String sql = "SELECT id_acceso, user, fecha, hora, estado FROM bitacora_acceso ORDER BY id_acceso DESC";
        try (Connection con = cn.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id_acceso"),
                    rs.getString("user"),
                    rs.getString("fecha"),
                    rs.getString("hora"),
                    rs.getString("estado")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar bitácora: " + e.getMessage());
        }
        vista.tblBitacora.setModel(model);
    }
}