package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.*;

public class FrmReportes extends JFrame {
    public JTextField txtFechaInicio;
    public JTextField txtFechaFinal;
    public JComboBox<String> cmbTipoReporte;
    public JButton btnGraficar;
    public JButton btnExportarPdf;
    public JButton btnRegresar;
    public JPanel pnlGrafica;

    public FrmReportes() {
        setTitle("Reportes y Estadísticas - Funko Pop's");
        setSize(1020, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(138, 143, 255));

        JLabel lblIni = new JLabel("INICIO:", SwingConstants.CENTER);
        lblIni.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblIni.setBounds(35, 35, 85, 22);
        add(lblIni);

        JLabel lblGuion1 = new JLabel("---", SwingConstants.CENTER);
        lblGuion1.setBounds(125, 35, 30, 22);
        add(lblGuion1);

        JLabel lblFin = new JLabel("FINAL:", SwingConstants.CENTER);
        lblFin.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblFin.setBounds(160, 35, 85, 22);
        add(lblFin);

        txtFechaInicio = new JTextField("2026-01-01");
        txtFechaInicio.setHorizontalAlignment(SwingConstants.CENTER);
        txtFechaInicio.setBounds(35, 65, 85, 26);
        add(txtFechaInicio);

        JLabel lblGuion2 = new JLabel("---", SwingConstants.CENTER);
        lblGuion2.setBounds(125, 65, 30, 26);
        add(lblGuion2);

        txtFechaFinal = new JTextField("2026-12-31");
        txtFechaFinal.setHorizontalAlignment(SwingConstants.CENTER);
        txtFechaFinal.setBounds(160, 65, 85, 26);
        add(txtFechaFinal);

        JLabel lblRep = new JLabel("REPORTE:", SwingConstants.CENTER);
        lblRep.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblRep.setBounds(35, 115, 210, 22);
        add(lblRep);

        cmbTipoReporte = new JComboBox<>(new String[]{
            "Ventas por producto",
            "Stock por producto",
            "Precio por producto",
            "Artículos por franquicia",
            "Usuarios por rol",
            "Calificación por producto"
        });
        cmbTipoReporte.setBounds(35, 145, 210, 28);
        add(cmbTipoReporte);

        btnGraficar = new JButton("GRAFICAR");
        btnGraficar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnGraficar.setBounds(75, 200, 130, 30);
        add(btnGraficar);

        btnExportarPdf = new JButton("EXPORTAR PDF");
        btnExportarPdf.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnExportarPdf.setBounds(65, 245, 150, 30);
        add(btnExportarPdf);

        btnRegresar = new JButton("<<<");
        btnRegresar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnRegresar.setBounds(25, 405, 70, 30);
        add(btnRegresar);

        pnlGrafica = new JPanel(new BorderLayout());
        pnlGrafica.setBackground(Color.WHITE);
        pnlGrafica.setBounds(275, 25, 710, 415);
        add(pnlGrafica);
    }
}