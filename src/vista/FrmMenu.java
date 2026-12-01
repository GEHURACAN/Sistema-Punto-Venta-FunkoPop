package vista;

import java.awt.Color;
import java.awt.Font;
import javax.swing.*;

public class FrmMenu extends JFrame {
    public JButton btnInventario;
    public JButton btnVentas;
    public JButton btnUsuarios;
    public JButton btnReportes;
    public JButton btnBitacora;
    public JButton btnSalir;

    public FrmMenu() {
        setTitle("Menú Principal - Funko Pop's");
        setSize(520, 330);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(138, 143, 255));

        btnInventario = new JButton("INVENTARIO");
        btnInventario.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnInventario.setBounds(45, 45, 200, 42);
        add(btnInventario);

        btnVentas = new JButton("PUNTO DE VENTA");
        btnVentas.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnVentas.setBounds(265, 45, 200, 42);
        add(btnVentas);

        btnUsuarios = new JButton("USUARIOS");
        btnUsuarios.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnUsuarios.setBounds(45, 105, 200, 42);
        add(btnUsuarios);

        btnReportes = new JButton("REPORTES");
        btnReportes.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnReportes.setBounds(265, 105, 200, 42);
        add(btnReportes);

        btnBitacora = new JButton("BITÁCORA DE ACCESOS");
        btnBitacora.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnBitacora.setBounds(45, 165, 420, 38);
        add(btnBitacora);

        btnSalir = new JButton("SALIR");
        btnSalir.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnSalir.setBounds(45, 220, 420, 38);
        add(btnSalir);
    }
}