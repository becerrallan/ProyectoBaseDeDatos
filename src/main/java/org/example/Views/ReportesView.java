package org.example.Views;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.Model.DAO.ReportesDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.time.LocalDate;

public class ReportesView extends JPanel {

    private final ReportesDAO reportesDAO;
    private JComboBox<String> cbTipoReporte;
    private JTable tablaReporte;
    private JLabel lblEstado;
    private JLabel lblTotalRegistros;

    // Campos de parámetros dinámicos
    private JLabel lblFechaInicio;
    private JTextField txtFechaInicio;
    private JLabel lblFechaFin;
    private JTextField txtFechaFin;
    private JLabel lblLimite;
    private JTextField txtLimite;

    public ReportesView() {
        this.reportesDAO = new ReportesDAO();
        initUI();
        actualizarVisibilidadFiltros();
        cargarReporteSeleccionado();
    }

    private void initUI() {
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // 1. Encabezado Superior
        JPanel headerPanel = new JPanel(new BorderLayout(10, 5));
        headerPanel.setOpaque(false);

        JPanel titleContainer = new JPanel(new GridLayout(2, 1, 0, 5));
        titleContainer.setOpaque(false);

        JLabel lblTitle = new JLabel("📈 Centro de Reportes & Analítica");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 26));

        JLabel lblSubtitle = new JLabel("Visualización de objetos avanzados y funciones almacenadas de PostgreSQL.");
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(150, 155, 165));

        titleContainer.add(lblTitle);
        titleContainer.add(lblSubtitle);
        headerPanel.add(titleContainer, BorderLayout.WEST);

        // 2. Tarjetas de Resumen KPI superior
        JPanel kpiPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        kpiPanel.setOpaque(false);

        kpiPanel.add(createKpiCard("📊 Filas Cargadas", lblTotalRegistros = new JLabel("0"), "📋", new Color(52, 152, 219)));
        kpiPanel.add(createKpiCard("⚡ Estado Consulta", lblEstado = new JLabel("Listo"), "🟢", new Color(46, 204, 113)));

        headerPanel.add(kpiPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // 3. Panel Central: Filtros + Tabla de Resultados
        JPanel mainContentPanel = new JPanel(new BorderLayout(15, 15));
        mainContentPanel.setOpaque(false);

        // Barra de Herramientas de Filtros y Selección
        JPanel toolbarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        toolbarPanel.putClientProperty(FlatClientProperties.STYLE, "arc: 12; background: $Table.background");

        JLabel lblCombo = new JLabel("Reporte:");
        lblCombo.setFont(new Font("SansSerif", Font.BOLD, 14));

        String[] opcionesReportes = {
            "💰 Balance Financiero y Rentabilidad por Proyecto",
            "👩‍🎨 Rendimiento y Carga de Trabajo por Diseñadora",
            "🛋️ Valoración de Inventario de Artículos",
            "🏢 Resumen Comercial de Clientes y Propiedades",
            "🔍 Registro de Control de Cambios (Auditoría)"
        };
        cbTipoReporte = new JComboBox<>(opcionesReportes);
        cbTipoReporte.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cbTipoReporte.setPreferredSize(new Dimension(360, 35));
        cbTipoReporte.addActionListener(e -> actualizarVisibilidadFiltros());

        // Controles de Parámetros Dinámicos
        lblFechaInicio = new JLabel("Desde (YYYY-MM-DD):");
        lblFechaInicio.setFont(new Font("SansSerif", Font.BOLD, 12));
        txtFechaInicio = new JTextField(LocalDate.now().minusYears(2).toString());
        txtFechaInicio.setPreferredSize(new Dimension(110, 35));
        txtFechaInicio.setFont(new Font("SansSerif", Font.PLAIN, 13));

        lblFechaFin = new JLabel("Hasta:");
        lblFechaFin.setFont(new Font("SansSerif", Font.BOLD, 12));
        txtFechaFin = new JTextField(LocalDate.now().plusYears(1).toString());
        txtFechaFin.setPreferredSize(new Dimension(110, 35));
        txtFechaFin.setFont(new Font("SansSerif", Font.PLAIN, 13));

        lblLimite = new JLabel("Límite:");
        lblLimite.setFont(new Font("SansSerif", Font.BOLD, 12));
        txtLimite = new JTextField("50");
        txtLimite.setPreferredSize(new Dimension(70, 35));
        txtLimite.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JButton btnGenerar = new JButton("🔄 Generar Reporte");
        btnGenerar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnGenerar.setPreferredSize(new Dimension(170, 35));
        btnGenerar.putClientProperty(FlatClientProperties.STYLE, "background: #2E86C1; foreground: #FFFFFF; boldProminent: true");
        btnGenerar.addActionListener(e -> cargarReporteSeleccionado());

        // Agregar elementos al toolbar
        toolbarPanel.add(lblCombo);
        toolbarPanel.add(cbTipoReporte);

        toolbarPanel.add(lblFechaInicio);
        toolbarPanel.add(txtFechaInicio);
        toolbarPanel.add(lblFechaFin);
        toolbarPanel.add(txtFechaFin);

        toolbarPanel.add(lblLimite);
        toolbarPanel.add(txtLimite);

        toolbarPanel.add(btnGenerar);

        mainContentPanel.add(toolbarPanel, BorderLayout.NORTH);

        // Tabla de Datos
        tablaReporte = new JTable();
        tablaReporte.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tablaReporte.setRowHeight(32);
        tablaReporte.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tablaReporte.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(tablaReporte);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        mainContentPanel.add(scrollPane, BorderLayout.CENTER);
        add(mainContentPanel, BorderLayout.CENTER);
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, String icon, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        card.setPreferredSize(new Dimension(200, 70));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 14; background: $Table.background");

        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("SansSerif", Font.PLAIN, 24));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTitle.setForeground(new Color(150, 155, 165));

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        valueLabel.setForeground(accentColor);

        textPanel.add(lblTitle);
        textPanel.add(valueLabel);

        card.add(lblIcon, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    private void actualizarVisibilidadFiltros() {
        int index = cbTipoReporte.getSelectedIndex();

        // Mostrar u ocultar campos de fecha (Reporte 1: Diseñadoras)
        boolean esReporteDisenadoras = (index == 1);
        lblFechaInicio.setVisible(esReporteDisenadoras);
        txtFechaInicio.setVisible(esReporteDisenadoras);
        lblFechaFin.setVisible(esReporteDisenadoras);
        txtFechaFin.setVisible(esReporteDisenadoras);

        // Mostrar u ocultar campo de límite (Reporte 4: Control Cambios)
        boolean esReporteAuditoria = (index == 4);
        lblLimite.setVisible(esReporteAuditoria);
        txtLimite.setVisible(esReporteAuditoria);

        revalidate();
        repaint();
    }

    private void cargarReporteSeleccionado() {
        int index = cbTipoReporte.getSelectedIndex();
        lblEstado.setText("Consultando...");
        lblEstado.setForeground(new Color(241, 196, 15));

        SwingUtilities.invokeLater(() -> {
            DefaultTableModel model = null;

            try {
                switch (index) {
                    case 0:
                        model = reportesDAO.obtenerReporteBalanceProyectos();
                        break;
                    case 1:
                        Date inicio = Date.valueOf(txtFechaInicio.getText().trim());
                        Date fin = Date.valueOf(txtFechaFin.getText().trim());
                        model = reportesDAO.obtenerReporteRendimientoDisenadoras(inicio, fin);
                        break;
                    case 2:
                        model = reportesDAO.obtenerReporteInventarioArticulos();
                        break;
                    case 3:
                        model = reportesDAO.obtenerReporteClientesPropiedades();
                        break;
                    case 4:
                        int limite = Integer.parseInt(txtLimite.getText().trim());
                        model = reportesDAO.obtenerReporteControlCambios(limite);
                        break;
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Error al procesar los parámetros: " + ex.getMessage() + "\nAsegúrate de ingresar fechas en formato YYYY-MM-DD y números válidos.",
                        "Parámetro Inválido", JOptionPane.ERROR_MESSAGE);
                lblEstado.setText("Error Parámetro");
                lblEstado.setForeground(new Color(231, 76, 60));
                return;
            }

            if (model != null) {
                tablaReporte.setModel(model);
                lblTotalRegistros.setText(String.valueOf(model.getRowCount()));
                lblEstado.setText("Exitoso");
                lblEstado.setForeground(new Color(46, 204, 113));
                personalizarFormatoTabla();
            } else {
                lblEstado.setText("Error en BD");
                lblEstado.setForeground(new Color(231, 76, 60));
            }
        });
    }

    private void personalizarFormatoTabla() {
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        for (int i = 0; i < tablaReporte.getColumnCount(); i++) {
            if (i == 0 || tablaReporte.getColumnName(i).contains("Estado") || tablaReporte.getColumnName(i).contains("Documento")) {
                tablaReporte.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
    }
}
