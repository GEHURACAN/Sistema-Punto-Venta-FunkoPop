package vista;

import java.awt.Color;
import javax.swing.*;

public class Bitacora_Acceso extends JFrame {
    public JTable tblBitacora;
    public JButton btnRegresar;

    public Bitacora_Acceso() {
        setTitle("Bitácora de Accesos");
        setSize(820, 440);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(138, 143, 255));

        tblBitacora = new JTable();
        JScrollPane scroll = new JScrollPane(tblBitacora);
        scroll.setBounds(45, 35, 715, 295);
        add(scroll);

        btnRegresar = new JButton("<<<");
        btnRegresar.setBounds(45, 348, 70, 28);
        add(btnRegresar);
    }
}