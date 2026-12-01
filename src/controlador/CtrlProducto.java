/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import dao.ProductoDAO;
import java.awt.Component;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.Producto;
import vista.FrmInventariointer;
import vista.FrmMenu;

public class CtrlProducto implements ActionListener {

    private final Producto modelo;
    private final ProductoDAO dao;
    private final FrmInventariointer vista;
    private final String rolUsuario;
    private int idSeleccionado = -1;
    private byte[] imagenBytesActual = null;

    public CtrlProducto(Producto modelo, ProductoDAO dao, FrmInventariointer vista, String rolUsuario) {
        this.modelo = modelo;
        this.dao = dao;
        this.vista = vista;
        this.rolUsuario = rolUsuario;

        this.vista.btnSeleccionarImagen.addActionListener(this);
        this.vista.btnGuardar.addActionListener(this);
        this.vista.btnActualizar.addActionListener(this);
        this.vista.btnEliminar.addActionListener(this);
        this.vista.btnRegresar.addActionListener(this);

        this.vista.tblProductos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                seleccionarFila();
            }
        });

        listar();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnSeleccionarImagen) {
            seleccionarImagen();
        } else if (e.getSource() == vista.btnGuardar) {
            guardar();
        } else if (e.getSource() == vista.btnActualizar) {
            actualizar();
        } else if (e.getSource() == vista.btnEliminar) {
            eliminar();
        } else if (e.getSource() == vista.btnRegresar) {
            FrmMenu fMenu = new FrmMenu();
            new CtrlMenu(fMenu, rolUsuario);
            fMenu.setLocationRelativeTo(null);
            fMenu.setVisible(true);
            vista.dispose();
        }
    }

    private void seleccionarImagen() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Imágenes (JPG, PNG)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(vista) == JFileChooser.APPROVE_OPTION) {
            File archivo = chooser.getSelectedFile();
            try {
                imagenBytesActual = Files.readAllBytes(archivo.toPath());
                mostrarPrevisualizacion(imagenBytesActual);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(vista, "Error al leer imagen: " + ex.getMessage());
            }
        }
    }

    private void mostrarPrevisualizacion(byte[] bytes) {
        if (bytes != null && bytes.length > 0 && vista.lblImagen != null) {
            int ancho = vista.lblImagen.getWidth() > 0 ? vista.lblImagen.getWidth() : 120;
            int alto = vista.lblImagen.getHeight() > 0 ? vista.lblImagen.getHeight() : 120;
            ImageIcon icon = new ImageIcon(bytes);
            Image img = icon.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
            vista.lblImagen.setIcon(new ImageIcon(img));
        } else if (vista.lblImagen != null) {
            vista.lblImagen.setIcon(null);
        }
    }

    private void guardar() {
        if (!validarCampos()) return;

        modelo.setCodigo(vista.txtCodigo.getText().trim());
        modelo.setNombre(vista.txtNombre.getText().trim());
        modelo.setFranquicia(vista.txtFranquicia.getText().trim());
        modelo.setPrecio(Double.parseDouble(vista.txtPrecio.getText().trim()));
        modelo.setStock(Integer.parseInt(vista.txtStock.getText().trim()));
        modelo.setImagen(imagenBytesActual);

        if (dao.registrarProducto(modelo)) {
            JOptionPane.showMessageDialog(vista, "Producto registrado en Aiven.");
            limpiar();
            listar();
        } else {
            JOptionPane.showMessageDialog(vista, "Error al registrar el producto.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizar() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(vista, "Selecciona un producto de la tabla.");
            return;
        }
        if (!validarCampos()) return;

        modelo.setId(idSeleccionado);
        modelo.setCodigo(vista.txtCodigo.getText().trim());
        modelo.setNombre(vista.txtNombre.getText().trim());
        modelo.setFranquicia(vista.txtFranquicia.getText().trim());
        modelo.setPrecio(Double.parseDouble(vista.txtPrecio.getText().trim()));
        modelo.setStock(Integer.parseInt(vista.txtStock.getText().trim()));
        modelo.setImagen(imagenBytesActual);

        if (dao.actualizarProducto(modelo)) {
            JOptionPane.showMessageDialog(vista, "Producto actualizado correctamente.");
            limpiar();
            listar();
        } else {
            JOptionPane.showMessageDialog(vista, "Error al actualizar producto.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(vista, "Selecciona un producto para eliminar.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(vista, "¿Eliminar este Funko?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && dao.eliminarProducto(idSeleccionado)) {
            JOptionPane.showMessageDialog(vista, "Producto eliminado.");
            limpiar();
            listar();
        }
    }

    public void listar() {
        List<Producto> lista = dao.listarProductos();
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        model.addColumn("ID");
        model.addColumn("CODIGO");
        model.addColumn("NOMBRE");
        model.addColumn("FRANQUICIA");
        model.addColumn("PRECIO");
        model.addColumn("STOCK");
        model.addColumn("IMAGEN");

        vista.tblProductos.setModel(model);
        vista.tblProductos.setRowHeight(65);

        for (Producto p : lista) {
            JLabel lbl = new JLabel();
            if (p.getImagen() != null && p.getImagen().length > 0) {
                ImageIcon icon = new ImageIcon(p.getImagen());
                Image img = icon.getImage().getScaledInstance(55, 55, Image.SCALE_SMOOTH);
                lbl.setIcon(new ImageIcon(img));
            }
            model.addRow(new Object[]{
                p.getId(), p.getCodigo(), p.getNombre(), p.getFranquicia(), p.getPrecio(), p.getStock(), lbl
            });
        }

        vista.tblProductos.getColumnModel().getColumn(6).setCellRenderer(new RenderImagen());
        vista.tblProductos.getColumnModel().getColumn(0).setMinWidth(0);
        vista.tblProductos.getColumnModel().getColumn(0).setMaxWidth(0);
    }

    private void seleccionarFila() {
        int fila = vista.tblProductos.getSelectedRow();
        if (fila != -1) {
            idSeleccionado = Integer.parseInt(vista.tblProductos.getValueAt(fila, 0).toString());
            Producto p = dao.buscarProducto(idSeleccionado);
            if (p != null) {
                vista.txtCodigo.setText(p.getCodigo());
                vista.txtNombre.setText(p.getNombre());
                vista.txtFranquicia.setText(p.getFranquicia());
                vista.txtPrecio.setText(String.valueOf(p.getPrecio()));
                vista.txtStock.setText(String.valueOf(p.getStock()));
                imagenBytesActual = p.getImagen();
                mostrarPrevisualizacion(imagenBytesActual);
            }
        }
    }

    private boolean validarCampos() {
        if (vista.txtCodigo.getText().trim().isEmpty() ||
            vista.txtNombre.getText().trim().isEmpty() ||
            vista.txtFranquicia.getText().trim().isEmpty() ||
            vista.txtPrecio.getText().trim().isEmpty() ||
            vista.txtStock.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Completa todos los campos.");
            return false;
        }
        try {
            Double.parseDouble(vista.txtPrecio.getText().trim());
            Integer.parseInt(vista.txtStock.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "Precio y Stock deben ser numéricos.");
            return false;
        }
        return true;
    }

    private void limpiar() {
        idSeleccionado = -1;
        imagenBytesActual = null;
        vista.txtCodigo.setText("");
        vista.txtNombre.setText("");
        vista.txtFranquicia.setText("");
        vista.txtPrecio.setText("");
        vista.txtStock.setText("");
        if (vista.lblImagen != null) vista.lblImagen.setIcon(null);
    }

    class RenderImagen extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            if (value instanceof JLabel) {
                JLabel lbl = (JLabel) value;
                lbl.setHorizontalAlignment(JLabel.CENTER);
                lbl.setOpaque(true);
                lbl.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                return lbl;
            }
            return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        }
    }
}