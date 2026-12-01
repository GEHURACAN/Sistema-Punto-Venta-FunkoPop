package controlador;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import dao.ProductoDAO;
import dao.VentaDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.mail.*;
import javax.mail.internet.*;
import javax.mail.util.ByteArrayDataSource;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.Producto;
import vista.FrmCoonsultor;
import vista.FrmMenu;

public class CtrlConsultor implements ActionListener {

    private final Producto modelo;
    private final ProductoDAO dao;
    private final VentaDAO ventaDao = new VentaDAO();
    private final FrmCoonsultor vista;
    private final String rolUsuario;

    private final String GMAIL_USER = "velasco565656@gmail.com";
    private final String GMAIL_PASS = "uxbvybswkglhdusb";

    private List<Producto> listaProductos = new ArrayList<>();
    private final Map<Integer, Integer> cantidadesCompra = new HashMap<>();

    public CtrlConsultor(Producto modelo, ProductoDAO dao, FrmCoonsultor vista, String rolUsuario) {
        this.modelo = modelo;
        this.dao = dao;
        this.vista = vista;
        this.rolUsuario = rolUsuario;

        this.vista.btnCompra.addActionListener(this);
        this.vista.btnRegresar.addActionListener(this);

        this.vista.tblProductos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = vista.tblProductos.rowAtPoint(e.getPoint());
                int col = vista.tblProductos.columnAtPoint(e.getPoint());
                if (fila < 0) return;

                mostrarDetalleIzquierdo(fila);

                // Columna 7 corresponde a "COMPRA (+/-)"
                if (col == 7) {
                    java.awt.Rectangle cellRect = vista.tblProductos.getCellRect(fila, col, false);
                    int clickX = e.getX() - cellRect.x;
                    int anchoCelda = cellRect.width;

                    int idProd = Integer.parseInt(vista.tblProductos.getValueAt(fila, 0).toString());
                    int stock = Integer.parseInt(vista.tblProductos.getValueAt(fila, 5).toString());
                    int actual = cantidadesCompra.getOrDefault(idProd, 0);

                    if (clickX < anchoCelda / 3) {
                        // Clic en [-]
                        if (actual > 0) {
                            cantidadesCompra.put(idProd, actual - 1);
                            vista.tblProductos.setValueAt(actual - 1, fila, 7);
                            actualizarTotal();
                        }
                    } else if (clickX > (anchoCelda * 2) / 3) {
                        // Clic en [+]
                        if (stock > 0 && actual < stock) {
                            cantidadesCompra.put(idProd, actual + 1);
                            vista.tblProductos.setValueAt(actual + 1, fila, 7);
                            actualizarTotal();
                        } else if (stock == 0) {
                            JOptionPane.showMessageDialog(vista, "Producto agotado (Stock = 0).");
                        } else {
                            JOptionPane.showMessageDialog(vista, "No puedes superar el stock disponible (" + stock + ").");
                        }
                    }
                }
            }
        });

        cargarTabla();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnCompra) {
            realizarCompraMasiva();
        } else if (e.getSource() == vista.btnRegresar) {
            FrmMenu fMenu = new FrmMenu();
            new CtrlMenu(fMenu, rolUsuario);
            fMenu.setLocationRelativeTo(null);
            fMenu.setVisible(true);
            vista.dispose();
        }
    }

    private void cargarTabla() {
        listaProductos = dao.listarProductos();
        cantidadesCompra.clear();

        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        model.addColumn("ID");
        model.addColumn("CÓDIGO");
        model.addColumn("NOMBRE");
        model.addColumn("FRANQUICIA");
        model.addColumn("PRECIO");
        model.addColumn("STOCK");
        model.addColumn("IMAGEN");
        model.addColumn("COMPRA (+/-)");

        vista.tblProductos.setModel(model);
        vista.tblProductos.setRowHeight(68);

        for (Producto p : listaProductos) {
            cantidadesCompra.put(p.getId(), 0);
            JLabel lblImg = new JLabel();
            if (p.getImagen() != null && p.getImagen().length > 0) {
                ImageIcon icon = new ImageIcon(p.getImagen());
                Image img = icon.getImage().getScaledInstance(55, 55, Image.SCALE_SMOOTH);
                lblImg.setIcon(new ImageIcon(img));
            }
            model.addRow(new Object[]{
                p.getId(), p.getCodigo(), p.getNombre(), p.getFranquicia(),
                p.getPrecio(), p.getStock(), lblImg, 0
            });
        }

        // Ocultar columna ID
        vista.tblProductos.getColumnModel().getColumn(0).setMinWidth(0);
        vista.tblProductos.getColumnModel().getColumn(0).setMaxWidth(0);

        // Renderizadores personalizados
        vista.tblProductos.getColumnModel().getColumn(6).setCellRenderer(new RenderImagen());
        vista.tblProductos.getColumnModel().getColumn(7).setCellRenderer(new RenderCarrito());
        vista.tblProductos.getColumnModel().getColumn(7).setPreferredWidth(130);

        actualizarTotal();
    }

    private void mostrarDetalleIzquierdo(int fila) {
        int id = Integer.parseInt(vista.tblProductos.getValueAt(fila, 0).toString());
        for (Producto p : listaProductos) {
            if (p.getId() == id) {
                vista.txtCodigo.setText(p.getCodigo());
                vista.txtNombre.setText(p.getNombre());
                vista.txtFranquicia.setText(p.getFranquicia());
                vista.txtPrecio.setText(String.valueOf(p.getPrecio()));
                vista.txtStock.setText(String.valueOf(p.getStock()));

                if (p.getImagen() != null && p.getImagen().length > 0) {
                    ImageIcon icon = new ImageIcon(p.getImagen());
                    Image img = icon.getImage().getScaledInstance(145, 145, Image.SCALE_SMOOTH);
                    vista.lblImagen.setIcon(new ImageIcon(img));
                } else {
                    vista.lblImagen.setIcon(null);
                }
                break;
            }
        }
    }

    private void actualizarTotal() {
        double total = 0;
        for (Producto p : listaProductos) {
            int cant = cantidadesCompra.getOrDefault(p.getId(), 0);
            total += p.getPrecio() * cant;
        }
        vista.lblTotal.setText(String.format("Total: $%.2f", total));
    }

    private void realizarCompraMasiva() {
        List<ItemComprado> comprados = new ArrayList<>();
        double totalPagar = 0;

        for (Producto p : listaProductos) {
            int cant = cantidadesCompra.getOrDefault(p.getId(), 0);
            if (cant > 0) {
                comprados.add(new ItemComprado(p, cant));
                totalPagar += p.getPrecio() * cant;
            }
        }

        if (comprados.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Selecciona al menos 1 producto con el botón [+].");
            return;
        }

        // Descontar stock y registrar ventas en Aiven
        for (ItemComprado item : comprados) {
            Producto p = item.producto;
            ventaDao.registrarVenta(p.getId(), p.getNombre(), p.getFranquicia(), item.cantidad, p.getPrecio());
            dao.reducirStock(p.getId(), item.cantidad);
        }

        mostrarVentanaTicket(comprados, totalPagar);
        cargarTabla();
        limpiarPanelIzquierdo();
    }

    private void limpiarPanelIzquierdo() {
        vista.txtCodigo.setText("");
        vista.txtNombre.setText("");
        vista.txtFranquicia.setText("");
        vista.txtPrecio.setText("");
        vista.txtStock.setText("");
        vista.lblImagen.setIcon(null);
    }

    private void mostrarVentanaTicket(List<ItemComprado> comprados, double total) {
        JDialog dlgTicket = new JDialog(vista, "Ticket de Venta", true);
        dlgTicket.setSize(410, 460);
        dlgTicket.setLayout(new BorderLayout(10, 10));
        dlgTicket.setLocationRelativeTo(vista);

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("          TICKET DE VENTA FUNKO         \n");
        sb.append("========================================\n");
        sb.append("Fecha: ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date())).append("\n");
        sb.append("----------------------------------------\n");
        for (ItemComprado item : comprados) {
            Producto p = item.producto;
            double sub = p.getPrecio() * item.cantidad;
            sb.append(String.format("Producto  : %s\n", p.getNombre()));
            sb.append(String.format("Franquicia: %s\n", p.getFranquicia()));
            sb.append(String.format("Cantidad  : x%d\n", item.cantidad));
            sb.append(String.format("Subtotal  : $%.2f\n", sub));
            sb.append("----------------------------------------\n");
        }
        sb.append("========================================\n");
        sb.append(String.format("TOTAL A PAGAR:          $%.2f\n", total));
        sb.append("========================================\n");
        sb.append("         Gracias por su compra!         \n");
        sb.append("========================================\n");

        JTextArea txtTicket = new JTextArea(sb.toString());
        txtTicket.setEditable(false);
        txtTicket.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtTicket.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        dlgTicket.add(new JScrollPane(txtTicket), BorderLayout.CENTER);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        JButton btnGuardarPdf = new JButton("Guardar PDF");
        btnGuardarPdf.setBackground(new Color(25, 135, 225));
        btnGuardarPdf.setForeground(Color.WHITE);

        JButton btnEnviarCorreo = new JButton("Enviar Correo");
        btnEnviarCorreo.setBackground(new Color(245, 155, 15));
        btnEnviarCorreo.setForeground(Color.WHITE);

        JButton btnOk = new JButton("OK");
        btnOk.setBackground(new Color(92, 184, 92));
        btnOk.setForeground(Color.WHITE);

        btnGuardarPdf.addActionListener(ev -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("Ticket_Funko_" + System.currentTimeMillis() + ".pdf"));
            if (chooser.showSaveDialog(dlgTicket) == JFileChooser.APPROVE_OPTION) {
                try {
                    byte[] pdfBytes = generarTicketPDF(comprados, total);
                    try (FileOutputStream fos = new FileOutputStream(chooser.getSelectedFile())) {
                        fos.write(pdfBytes);
                    }
                    JOptionPane.showMessageDialog(dlgTicket, "Ticket PDF guardado correctamente.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlgTicket, "Error al guardar PDF: " + ex.getMessage());
                }
            }
        });

        btnEnviarCorreo.addActionListener(ev -> {
            String correo = JOptionPane.showInputDialog(dlgTicket, "Ingresa el correo electrónico del cliente:");
            if (correo != null && !correo.trim().isEmpty()) {
                try {
                    byte[] pdfBytes = generarTicketPDF(comprados, total);
                    enviarTicketCorreo(correo.trim(), pdfBytes, "Ticket_Funko.pdf");
                    JOptionPane.showMessageDialog(dlgTicket, "Ticket enviado por correo a: " + correo.trim());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlgTicket, "Error al enviar correo: " + ex.getMessage());
                }
            }
        });

        btnOk.addActionListener(ev -> {
            dlgTicket.dispose();
            mostrarVentanaCalificar(comprados);
        });

        pnlBotones.add(btnGuardarPdf);
        pnlBotones.add(btnEnviarCorreo);
        pnlBotones.add(btnOk);
        dlgTicket.add(pnlBotones, BorderLayout.SOUTH);

        dlgTicket.setVisible(true);
    }

    private void mostrarVentanaCalificar(List<ItemComprado> comprados) {
        JDialog dlgCal = new JDialog(vista, "Calificar Productos Comprados", true);
        dlgCal.setSize(460, 180 + (comprados.size() * 65));
        dlgCal.setLayout(new BorderLayout(10, 10));
        dlgCal.setLocationRelativeTo(vista);

        JLabel lblTit = new JLabel("¿Qué calificación le das a cada producto? (1 al 5)", SwingConstants.CENTER);
        lblTit.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTit.setBorder(BorderFactory.createEmptyBorder(12, 10, 8, 10));
        dlgCal.add(lblTit, BorderLayout.NORTH);

        JPanel pnlLista = new JPanel(new GridLayout(comprados.size(), 1, 8, 8));
        pnlLista.setBackground(Color.WHITE);
        pnlLista.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        Map<Producto, JComboBox<String>> combos = new HashMap<>();
        for (ItemComprado item : comprados) {
            Producto p = item.producto;
            JPanel fila = new JPanel(new BorderLayout(10, 5));
            fila.setBackground(Color.WHITE);

            JLabel lblProd = new JLabel(p.getNombre());
            lblProd.setFont(new Font("SansSerif", Font.BOLD, 13));
            if (p.getImagen() != null && p.getImagen().length > 0) {
                ImageIcon icon = new ImageIcon(p.getImagen());
                Image img = icon.getImage().getScaledInstance(45, 45, Image.SCALE_SMOOTH);
                lblProd.setIcon(new ImageIcon(img));
            }

            JComboBox<String> cmb = new JComboBox<>(new String[]{"5", "4", "3", "2", "1"});
            cmb.setPreferredSize(new Dimension(65, 28));
            combos.put(p, cmb);

            fila.add(lblProd, BorderLayout.CENTER);
            fila.add(cmb, BorderLayout.EAST);
            pnlLista.add(fila);
        }

        dlgCal.add(new JScrollPane(pnlLista), BorderLayout.CENTER);

        JButton btnCalificar = new JButton("Calificar");
        btnCalificar.setBackground(new Color(142, 68, 173));
        btnCalificar.setForeground(Color.WHITE);
        btnCalificar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnCalificar.addActionListener(ev -> {
            for (Map.Entry<Producto, JComboBox<String>> entry : combos.entrySet()) {
                Producto p = entry.getKey();
                int estrellas = Integer.parseInt(entry.getValue().getSelectedItem().toString());
                ventaDao.registrarCalificacion(p.getId(), p.getNombre(), estrellas);
            }
            JOptionPane.showMessageDialog(dlgCal, "¡Gracias por evaluar tu compra!");
            dlgCal.dispose();
        });

        JPanel pnlSur = new JPanel();
        pnlSur.add(btnCalificar);
        dlgCal.add(pnlSur, BorderLayout.SOUTH);

        dlgCal.setVisible(true);
    }

    private byte[] generarTicketPDF(List<ItemComprado> items, double total) throws Exception {
        Document doc = new Document(PageSize.LETTER);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter.getInstance(doc, baos);
        doc.open();

        com.itextpdf.text.Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        com.itextpdf.text.Font fontSub = FontFactory.getFont(FontFactory.HELVETICA, 11);
        com.itextpdf.text.Font fontBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);

        Paragraph titulo = new Paragraph("TICKET DE COMPRA - FUNKO POP'S", fontTitulo);
        titulo.setAlignment(Element.ALIGN_CENTER);
        doc.add(titulo);

        Paragraph fecha = new Paragraph("Fecha: " + new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()) + "\n\n", fontSub);
        fecha.setAlignment(Element.ALIGN_CENTER);
        doc.add(fecha);

        PdfPTable tabla = new PdfPTable(5);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{1.5f, 3.5f, 1.2f, 1.8f, 2f});

        for (String h : new String[]{"Foto", "Producto", "Cant.", "P. Unit.", "Subtotal"}) {
            PdfPCell cell = new PdfPCell(new Phrase(h, fontBold));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(6);
            tabla.addCell(cell);
        }

        for (ItemComprado item : items) {
            Producto p = item.producto;
            PdfPCell imgCell = new PdfPCell();
            imgCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            imgCell.setPadding(4);
            if (p.getImagen() != null && p.getImagen().length > 0) {
                try {
                    com.itextpdf.text.Image pdfImg = com.itextpdf.text.Image.getInstance(p.getImagen());
                    pdfImg.scaleToFit(45, 45);
                    imgCell.addElement(pdfImg);
                } catch (Exception ignored) {}
            }
            tabla.addCell(imgCell);
            tabla.addCell(new Phrase(p.getNombre() + " (" + p.getFranquicia() + ")", fontSub));
            tabla.addCell(new Phrase(String.valueOf(item.cantidad), fontSub));
            tabla.addCell(new Phrase(String.format("$%.2f", p.getPrecio()), fontSub));
            tabla.addCell(new Phrase(String.format("$%.2f", p.getPrecio() * item.cantidad), fontSub));
        }

        doc.add(tabla);

        Paragraph pTotal = new Paragraph(String.format("\nTOTAL PAGADO: $%.2f MXN", total), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14));
        pTotal.setAlignment(Element.ALIGN_RIGHT);
        doc.add(pTotal);

        doc.close();
        return baos.toByteArray();
    }

    private void enviarTicketCorreo(String destinatario, byte[] pdfBytes, String nombreArchivo) throws Exception {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.ssl.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "465");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(GMAIL_USER, GMAIL_PASS);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(GMAIL_USER));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
        message.setSubject("Tu Ticket de Compra - Funko Pop's");

        MimeBodyPart textoPart = new MimeBodyPart();
        textoPart.setText("¡Gracias por tu compra! Adjuntamos tu ticket en formato PDF.");

        MimeBodyPart adjuntoPart = new MimeBodyPart();
        DataSource source = new ByteArrayDataSource(pdfBytes, "application/pdf");
        adjuntoPart.setDataHandler(new DataHandler(source));
        adjuntoPart.setFileName(nombreArchivo);

        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(textoPart);
        multipart.addBodyPart(adjuntoPart);
        message.setContent(multipart);

        Transport.send(message);
    }

    private static class ItemComprado {
        Producto producto;
        int cantidad;
        ItemComprado(Producto producto, int cantidad) {
            this.producto = producto;
            this.cantidad = cantidad;
        }
    }

    private static class RenderImagen extends DefaultTableCellRenderer {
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

    private static class RenderCarrito extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JPanel panel = new JPanel(new GridLayout(1, 3, 4, 0));
            panel.setBorder(BorderFactory.createEmptyBorder(14, 6, 14, 6));
            panel.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);

            JLabel btnMenos = new JLabel("-", SwingConstants.CENTER);
            btnMenos.setOpaque(true);
            btnMenos.setBackground(new Color(220, 75, 65));
            btnMenos.setForeground(Color.WHITE);
            btnMenos.setFont(new Font("SansSerif", Font.BOLD, 16));

            JLabel lblCant = new JLabel(String.valueOf(value), SwingConstants.CENTER);
            lblCant.setFont(new Font("SansSerif", Font.BOLD, 15));

            JLabel btnMas = new JLabel("+", SwingConstants.CENTER);
            btnMas.setOpaque(true);
            btnMas.setBackground(new Color(85, 175, 85));
            btnMas.setForeground(Color.WHITE);
            btnMas.setFont(new Font("SansSerif", Font.BOLD, 16));

            panel.add(btnMenos);
            panel.add(lblCant);
            panel.add(btnMas);
            return panel;
        }
    }
}