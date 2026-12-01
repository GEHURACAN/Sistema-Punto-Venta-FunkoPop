package vista;

import java.awt.Color;
import java.awt.Font;
import javax.swing.*;

public class FrmCoonsultor extends JFrame {
    public JTextField txtCodigo, txtNombre, txtFranquicia, txtPrecio, txtStock;
    public JLabel lblImagen, lblTotal;
    public JTable tblProductos;
    public JButton btnCompra, btnRegresar;

    public FrmCoonsultor() {
        setTitle("Punto de Venta - Consultor");
        setSize(1060, 580);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(138, 143, 255));

        String[] etiquetas = {"Codigo:", "Nombre:", "Franquicia:", "Precio:", "Stock:"};
        JTextField[] campos = new JTextField[5];
        for (int i = 0; i < etiquetas.length; i++) {
            JLabel lbl = new JLabel(etiquetas[i]);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
            lbl.setBounds(35, 35 + (i * 38), 85, 25);
            add(lbl);

            campos[i] = new JTextField();
            campos[i].setEditable(false);
            campos[i].setBackground(new Color(235, 235, 235));
            campos[i].setBounds(125, 35 + (i * 38), 165, 25);
            add(campos[i]);
        }
        txtCodigo = campos[0];
        txtNombre = campos[1];
        txtFranquicia = campos[2];
        txtPrecio = campos[3];
        txtStock = campos[4];

        JLabel lblImgTit = new JLabel("IMAGEN:");
        lblImgTit.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblImgTit.setBounds(35, 230, 80, 25);
        add(lblImgTit);

        lblImagen = new JLabel("", SwingConstants.CENTER);
        lblImagen.setBounds(115, 230, 150, 150);
        add(lblImagen);

        btnCompra = new JButton("COMPRA");
        btnCompra.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCompra.setBounds(35, 420, 255, 32);
        add(btnCompra);

        btnRegresar = new JButton("<<<");
        btnRegresar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnRegresar.setBounds(35, 475, 75, 30);
        add(btnRegresar);

        tblProductos = new JTable();
        JScrollPane scroll = new JScrollPane(tblProductos);
        scroll.setBounds(315, 35, 710, 415);
        add(scroll);

        lblTotal = new JLabel("Total: $0.00");
        lblTotal.setFont(new Font("SansSerif", Font.PLAIN, 18));
        lblTotal.setBounds(315, 465, 300, 30);
        add(lblTotal);
    }
}