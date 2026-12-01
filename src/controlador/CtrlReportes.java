package controlador;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import conexion.conexion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.imageio.ImageIO;
import javax.swing.JOptionPane;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import vista.FrmMenu;
import vista.FrmReportes;

public class CtrlReportes implements ActionListener {

    private final FrmReportes vista;
    private final String rolUsuario;
    private final conexion cn = new conexion();
    private JFreeChart graficaActual = null;

    public CtrlReportes(FrmReportes vista, String rolUsuario) {
        this.vista = vista;
        this.rolUsuario = rolUsuario;

        this.vista.btnGraficar.addActionListener(this);
        this.vista.btnExportarPdf.addActionListener(this);
        this.vista.btnRegresar.addActionListener(this);

        generarGraficaSeleccionada();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnGraficar) {
            generarGraficaSeleccionada();
        } else if (e.getSource() == vista.btnExportarPdf) {
            exportarGraficaPDF();
        } else if (e.getSource() == vista.btnRegresar) {
            FrmMenu fMenu = new FrmMenu();
            new CtrlMenu(fMenu, rolUsuario);
            fMenu.setLocationRelativeTo(null);
            fMenu.setVisible(true);
            vista.dispose();
        }
    }

    private void generarGraficaSeleccionada() {
        String opcion = vista.cmbTipoReporte.getSelectedItem().toString();
        String inicio = vista.txtFechaInicio.getText().trim();
        String fin = vista.txtFechaFinal.getText().trim();

        switch (opcion) {
            case "Ventas por producto":
                graficarVentas(inicio, fin);
                break;
            case "Stock por producto":
                graficarStock();
                break;
            case "Precio por producto":
                graficarPrecio();
                break;
            case "Artículos por franquicia":
                graficarFranquicia();
                break;
            case "Usuarios por rol":
                graficarUsuariosRol();
                break;
            case "Calificación por producto":
                graficarCalificaciones();
                break;
        }
    }

    private void graficarVentas(String inicio, String fin) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        String sql = "SELECT p.nombre, COALESCE(SUM(v.cantidad), 0) AS total "
                   + "FROM ventas v INNER JOIN productos p ON v.id_producto = p.id "
                   + "WHERE v.fecha BETWEEN ? AND ? "
                   + "GROUP BY p.id, p.nombre ORDER BY total DESC LIMIT 10";
        try (Connection con = cn.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, inicio);
            ps.setString(2, fin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int cant = rs.getInt("total");
                    String etiqueta = rs.getString("nombre") + " (" + cant + " vendidos)";
                    dataset.addValue(cant, "Ventas", etiqueta);
                }
            }
        } catch (Exception e) {
            System.err.println("Error gráfica ventas: " + e.getMessage());
        }
        mostrarBarras("Ventas por Producto", "Productos", "Cantidad Vendida", dataset);
    }

    private void graficarStock() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        String sql = "SELECT nombre, stock FROM productos ORDER BY stock DESC LIMIT 10";
        try (Connection con = cn.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int st = rs.getInt("stock");
                String etiqueta = rs.getString("nombre") + " (" + st + " en stock)";
                dataset.addValue(st, "Stock", etiqueta);
            }
        } catch (Exception e) {
            System.err.println("Error gráfica stock: " + e.getMessage());
        }
        mostrarBarras("Stock Actual de Inventario", "Productos", "Unidades en Almacén", dataset);
    }

    private void graficarPrecio() {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        String sql = "SELECT nombre, precio FROM productos ORDER BY precio DESC LIMIT 10";
        try (Connection con = cn.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                dataset.setValue(rs.getString("nombre"), rs.getDouble("precio"));
            }
        } catch (Exception e) {
            System.err.println("Error gráfica precio: " + e.getMessage());
        }
        mostrarPastel("Distribución de Precios por Producto", dataset);
    }

    private void graficarFranquicia() {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        String sql = "SELECT franquicia, COUNT(*) AS cant FROM productos GROUP BY franquicia";
        try (Connection con = cn.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                dataset.setValue(rs.getString("franquicia"), rs.getInt("cant"));
            }
        } catch (Exception e) {
            System.err.println("Error gráfica franquicia: " + e.getMessage());
        }
        mostrarPastel("Artículos por Franquicia", dataset);
    }

    private void graficarUsuariosRol() {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        String sql = "SELECT rol, COUNT(*) AS cant FROM usuarios GROUP BY rol";
        try (Connection con = cn.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                dataset.setValue(rs.getString("rol"), rs.getInt("cant"));
            }
        } catch (Exception e) {
            System.err.println("Error gráfica usuarios: " + e.getMessage());
        }
        mostrarPastel("Distribución de Usuarios por Rol", dataset);
    }

    private void graficarCalificaciones() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        String sql = "SELECT p.nombre, ROUND(AVG(c.calificacion), 1) AS prom "
                   + "FROM calificaciones c INNER JOIN productos p ON c.id_producto = p.id "
                   + "GROUP BY p.id, p.nombre ORDER BY prom DESC LIMIT 10";
        try (Connection con = cn.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                double prom = rs.getDouble("prom");
                String etiqueta = rs.getString("nombre") + " (" + prom + " pts)";
                dataset.addValue(prom, "Estrellas", etiqueta);
            }
        } catch (Exception e) {
            System.err.println("Error gráfica calificaciones: " + e.getMessage());
        }
        mostrarBarras("Índice de Satisfacción (Feedback de Clientes)", "Productos", "Estrellas (1 - 5)", dataset);
    }

    private void mostrarBarras(String titulo, String ejeX, String ejeY, DefaultCategoryDataset dataset) {
        JFreeChart chart = ChartFactory.createBarChart(
                titulo, ejeX, ejeY, dataset, PlotOrientation.VERTICAL, false, true, false);
        chart.setBackgroundPaint(Color.WHITE);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(new Color(245, 245, 245));
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        BarRenderer renderer = new BarRenderer() {
            private final Color[] paleta = {
                new Color(165, 65, 205),
                new Color(40, 175, 235),
                new Color(55, 215, 130)
            };
            @Override
            public java.awt.Paint getItemPaint(int row, int column) {
                return paleta[column % paleta.length];
            }
        };
        renderer.setMaximumBarWidth(0.20);
        plot.setRenderer(renderer);

        renderizarEnPanel(chart);
    }

    private void mostrarPastel(String titulo, DefaultPieDataset<String> dataset) {
        JFreeChart chart = ChartFactory.createPieChart(titulo, dataset, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);

        @SuppressWarnings("unchecked")
        PiePlot<String> plot = (PiePlot<String>) chart.getPlot();
        plot.setBackgroundPaint(new Color(240, 240, 240));
        plot.setLabelBackgroundPaint(new Color(142, 68, 173));
        plot.setLabelPaint(Color.WHITE);
        plot.setLabelFont(new Font("SansSerif", Font.BOLD, 11));
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0}\n{2}"));

        renderizarEnPanel(chart);
    }

    private void renderizarEnPanel(JFreeChart chart) {
        this.graficaActual = chart;
        vista.pnlGrafica.removeAll();
        ChartPanel chartPanel = new ChartPanel(chart);
        vista.pnlGrafica.add(chartPanel, BorderLayout.CENTER);
        vista.pnlGrafica.revalidate();
        vista.pnlGrafica.repaint();
    }

    private void exportarGraficaPDF() {
        if (graficaActual == null) return;
        try {
            File carpetaDescargas = new File(System.getProperty("user.home"), "Downloads");
            if (!carpetaDescargas.exists()) carpetaDescargas = new File(System.getProperty("user.home"));
            File archivoPdf = new File(carpetaDescargas, "Reporte_Funko_" + System.currentTimeMillis() + ".pdf");

            Document doc = new Document(PageSize.LETTER);
            PdfWriter.getInstance(doc, new FileOutputStream(archivoPdf));
            doc.open();

            Paragraph encabezado = new Paragraph(
                    "REPORTE DE RENDIMIENTO - FUNKO POP'S\nFecha: "
                    + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()) + "\n\n",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14));
            encabezado.setAlignment(Element.ALIGN_CENTER);
            doc.add(encabezado);

            BufferedImage img = graficaActual.createBufferedImage(650, 380);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(img, "png", baos);
            com.itextpdf.text.Image pdfImg = com.itextpdf.text.Image.getInstance(baos.toByteArray());
            pdfImg.scaleToFit(520, 320);
            pdfImg.setAlignment(Element.ALIGN_CENTER);
            doc.add(pdfImg);

            doc.close();

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(archivoPdf);
            }
            JOptionPane.showMessageDialog(vista, "Reporte exportado en:\n" + archivoPdf.getAbsolutePath());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(vista, "Error al exportar PDF: " + e.getMessage());
        }
    }
}