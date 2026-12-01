/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import java.awt.Color;
import javax.swing.*;

public class FrmInventariointer extends JFrame {
    public JTextField txtCodigo, txtNombre, txtFranquicia, txtPrecio, txtStock;
    public JLabel lblImagen;
    public JTable tblProductos;
    public JButton btnSeleccionarImagen, btnGuardar, btnActualizar, btnEliminar, btnRegresar;

    public FrmInventariointer() {
        setTitle("Inventario - Funko Pop's");
        setSize(980, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(138, 143, 255));

        String[] etiquetas = {"Código:", "Nombre:", "Franquicia:", "Precio ($):", "Stock:"};
        JTextField[] campos = new JTextField[5];
        for (int i = 0; i < etiquetas.length; i++) {
            JLabel lbl = new JLabel(etiquetas[i]);
            lbl.setBounds(30, 30 + (i * 40), 90, 25);
            add(lbl);
            campos[i] = new JTextField();
            campos[i].setBounds(125, 30 + (i * 40), 170, 25);
            add(campos[i]);
        }
        txtCodigo = campos[0];
        txtNombre = campos[1];
        txtFranquicia = campos[2];
        txtPrecio = campos[3];
        txtStock = campos[4];

        lblImagen = new JLabel("", SwingConstants.CENTER);
        lblImagen.setBorder(BorderFactory.createLineBorder(Color.WHITE));
        lblImagen.setBounds(105, 240, 120, 120);
        add(lblImagen);

        btnSeleccionarImagen = new JButton("SELECCIONAR IMAGEN");
        btnSeleccionarImagen.setBounds(55, 375, 220, 28);
        add(btnSeleccionarImagen);

        btnGuardar = new JButton("GUARDAR");
        btnGuardar.setBounds(55, 412, 105, 28);
        add(btnGuardar);

        btnActualizar = new JButton("ACTUALIZAR");
        btnActualizar.setBounds(170, 412, 105, 28);
        add(btnActualizar);

        btnEliminar = new JButton("ELIMINAR");
        btnEliminar.setBounds(55, 448, 220, 28);
        add(btnEliminar);

        btnRegresar = new JButton("<<<");
        btnRegresar.setBounds(55, 485, 70, 28);
        add(btnRegresar);

        tblProductos = new JTable();
        JScrollPane scroll = new JScrollPane(tblProductos);
        scroll.setBounds(320, 30, 620, 480);
        add(scroll);
    }
}