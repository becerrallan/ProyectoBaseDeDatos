package org.example.Views;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.example.Model.DAO.ReportesDAO;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

public class ReportesView extends VBox {

    private final ReportesDAO reportesDAO;
    private ComboBox<String> cbTipoReporte;
    private TableView<List<Object>> tablaReporte;
    private Label lblEstado;
    private Label lblTotalRegistros;

    // Campos de parámetros dinámicos
    private DatePicker dpFechaInicio;
    private DatePicker dpFechaFin;
    private TextField txtLimite;
    private HBox filtrosBox;

    public ReportesView() {
        this.reportesDAO = new ReportesDAO();
        initUI();
        actualizarVisibilidadFiltros();
        cargarReporteSeleccionado();
    }

    private void initUI() {
        setSpacing(20);
        setPadding(new Insets(20));
        getStyleClass().add("root");

        // 1. Encabezado Superior (Título + KPIs)
        BorderPane headerPanel = new BorderPane();
        
        VBox titleContainer = new VBox(5);
        Label lblTitle = new Label("📈 Centro de Reportes & Analítica");
        lblTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1f2937;");
        Label lblSubtitle = new Label("Visualización de objetos avanzados y funciones almacenadas de PostgreSQL.");
        lblSubtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #6b7280;");
        titleContainer.getChildren().addAll(lblTitle, lblSubtitle);
        headerPanel.setLeft(titleContainer);

        HBox kpiPanel = new HBox(15);
        kpiPanel.setAlignment(Pos.CENTER_RIGHT);
        lblTotalRegistros = new Label("0");
        kpiPanel.getChildren().add(createKpiCard("📊 Filas Cargadas", lblTotalRegistros, "#387BFF"));
        lblEstado = new Label("Listo");
        kpiPanel.getChildren().add(createKpiCard("⚡ Estado Consulta", lblEstado, "#10b981"));
        headerPanel.setRight(kpiPanel);

        // 2. Panel Central: Filtros + Tabla de Resultados
        VBox mainContentPanel = new VBox(15);
        mainContentPanel.getStyleClass().add("main-card");
        VBox.setVgrow(mainContentPanel, Priority.ALWAYS);

        // Barra de Herramientas de Filtros y Selección
        HBox toolbarPanel = new HBox(15);
        toolbarPanel.setAlignment(Pos.CENTER_LEFT);

        Label lblCombo = new Label("Reporte:");
        lblCombo.setStyle("-fx-font-weight: bold;");

        String[] opcionesReportes = {
            "💰 Balance Financiero y Rentabilidad por Proyecto",
            "👩‍🎨 Rendimiento y Carga de Trabajo por Diseñadora",
            "🛋️ Valoración de Inventario de Artículos",
            "🏢 Resumen Comercial de Clientes y Propiedades",
            "🔍 Registro de Control de Cambios (Auditoría)"
        };
        cbTipoReporte = new ComboBox<>(FXCollections.observableArrayList(opcionesReportes));
        cbTipoReporte.getSelectionModel().selectFirst();
        cbTipoReporte.setPrefWidth(350);
        cbTipoReporte.setStyle("-fx-background-radius: 5; -fx-border-color: #e5e7eb; -fx-border-radius: 5; -fx-background-color: #ffffff;");
        cbTipoReporte.setOnAction(e -> actualizarVisibilidadFiltros());

        filtrosBox = new HBox(10);
        filtrosBox.setAlignment(Pos.CENTER_LEFT);

        Label lblFechaInicio = new Label("Desde:");
        lblFechaInicio.setStyle("-fx-font-weight: bold;");
        dpFechaInicio = new DatePicker(LocalDate.now().minusYears(2));
        dpFechaInicio.setPrefWidth(120);

        Label lblFechaFin = new Label("Hasta:");
        lblFechaFin.setStyle("-fx-font-weight: bold;");
        dpFechaFin = new DatePicker(LocalDate.now().plusYears(1));
        dpFechaFin.setPrefWidth(120);

        Label lblLimite = new Label("Límite:");
        lblLimite.setStyle("-fx-font-weight: bold;");
        txtLimite = new TextField("50");
        txtLimite.setPrefWidth(60);
        UIValidationUtils.ejemplo(txtLimite, "Ej.: 50");
        UIValidationUtils.soloEnteros(txtLimite, 4);

        filtrosBox.getChildren().addAll(lblFechaInicio, dpFechaInicio, lblFechaFin, dpFechaFin, lblLimite, txtLimite);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnGenerar = new Button("Generar Reporte");
        btnGenerar.getStyleClass().add("btn-primary");
        btnGenerar.setOnAction(e -> cargarReporteSeleccionado());

        toolbarPanel.getChildren().addAll(lblCombo, cbTipoReporte, filtrosBox, spacer, btnGenerar);

        // Tabla Dinámica
        tablaReporte = new TableView<>();
        tablaReporte.getStyleClass().add("table-view");
        VBox.setVgrow(tablaReporte, Priority.ALWAYS);

        mainContentPanel.getChildren().addAll(toolbarPanel, tablaReporte);

        this.getChildren().addAll(headerPanel, mainContentPanel);
    }

    private VBox createKpiCard(String title, Label valueLabel, String colorHex) {
        VBox card = new VBox(5);
        card.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e5e7eb; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 20;");
        card.setAlignment(Pos.CENTER_LEFT);
        
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 12px;");
        
        valueLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: " + colorHex + ";");
        
        card.getChildren().addAll(titleLbl, valueLabel);
        return card;
    }

    private void actualizarVisibilidadFiltros() {
        int index = cbTipoReporte.getSelectionModel().getSelectedIndex();
        filtrosBox.getChildren().clear();

        if (index == 1) {
            // Rendimiento Diseñadoras (Requiere fechas)
            filtrosBox.getChildren().addAll(
                new Label("Desde:"), dpFechaInicio,
                new Label("Hasta:"), dpFechaFin
            );
        } else if (index == 4) {
            // Control Cambios (Requiere límite)
            filtrosBox.getChildren().addAll(
                new Label("Límite:"), txtLimite
            );
        }
        // Otros reportes no requieren parámetros extra.
    }

    private void cargarReporteSeleccionado() {
        int index = cbTipoReporte.getSelectionModel().getSelectedIndex();
        if (index == 1 && (dpFechaInicio.getValue() == null || dpFechaFin.getValue() == null)) {
            UIValidationUtils.advertencia("Seleccione las dos fechas del reporte.");
            return;
        }
        if (index == 1 && dpFechaFin.getValue().isBefore(dpFechaInicio.getValue())) {
            UIValidationUtils.advertencia("La fecha final no puede ser anterior a la fecha inicial.");
            return;
        }
        if (index == 4 && UIValidationUtils.enteroEnRango(txtLimite.getText(), 1, 1000) == null) {
            UIValidationUtils.advertencia("El límite debe ser un número entre 1 y 1000.");
            return;
        }

        lblEstado.setText("Cargando...");
        lblEstado.setTextFill(Color.ORANGE);
        
        ReportesDAO.ReportResult result = null;

        try {
            switch (index) {
                case 0:
                    result = reportesDAO.obtenerReporteBalanceProyectos();
                    break;
                case 1:
                    Date fechaInicio = Date.valueOf(dpFechaInicio.getValue());
                    Date fechaFin = Date.valueOf(dpFechaFin.getValue());
                    result = reportesDAO.obtenerReporteRendimientoDisenadoras(fechaInicio, fechaFin);
                    break;
                case 2:
                    result = reportesDAO.obtenerReporteInventarioArticulos();
                    break;
                case 3:
                    result = reportesDAO.obtenerReporteClientesPropiedades();
                    break;
                case 4:
                    int limite = Integer.parseInt(txtLimite.getText().trim());
                    result = reportesDAO.obtenerReporteControlCambios(limite);
                    break;
            }

            if (result != null) {
                poblarTabla(result);
                lblEstado.setText("Completado");
                lblEstado.setTextFill(Color.web("#10b981"));
                lblTotalRegistros.setText(String.valueOf(result.data.size()));
            }

        } catch (Exception ex) {
            lblEstado.setText("Error");
            lblEstado.setTextFill(Color.RED);
            ex.printStackTrace();
            UIValidationUtils.error("No se pudo generar el reporte: " + ex.getMessage());
        }
    }

    private void poblarTabla(ReportesDAO.ReportResult result) {
        tablaReporte.getColumns().clear();
        
        for (int i = 0; i < result.columns.size(); i++) {
            final int colIndex = i;
            TableColumn<List<Object>, String> col = new TableColumn<>(result.columns.get(i));
            col.setCellValueFactory(data -> {
                List<Object> rowValue = data.getValue();
                if (colIndex < rowValue.size() && rowValue.get(colIndex) != null) {
                    Object value = rowValue.get(colIndex);
                    String columnName = result.columns.get(colIndex).toLowerCase();
                    if (esColumnaMonetaria(columnName) && value instanceof Number) {
                        return new SimpleStringProperty(UIValidationUtils.formatearMoneda(value));
                    }
                    if (esColumnaFecha(columnName)) {
                        return new SimpleStringProperty(UIValidationUtils.formatearFecha(value));
                    }
                    return new SimpleStringProperty(value.toString());
                } else {
                    return new SimpleStringProperty("");
                }
            });
            tablaReporte.getColumns().add(col);
        }
        
        ObservableList<List<Object>> data = FXCollections.observableArrayList(result.data);
        tablaReporte.setItems(data);
    }

    private boolean esColumnaMonetaria(String nombre) {
        return nombre.contains("monto") || nombre.contains("costo") || nombre.contains("presupuesto")
                || nombre.contains("saldo") || nombre.contains("valor") || nombre.contains("recaudado");
    }

    private boolean esColumnaFecha(String nombre) {
        return nombre.contains("fecha") || nombre.endsWith("_desde") || nombre.endsWith("_hasta");
    }
}
