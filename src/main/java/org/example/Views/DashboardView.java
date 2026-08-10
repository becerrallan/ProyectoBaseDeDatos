package org.example.Views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import org.example.Controller.DashboardController;
import org.example.Model.DAO.DashboardDAO;
import org.example.Model.DAO.ProyectoDAO;
import org.example.Model.Entity.Proyecto;

import java.util.List;

public class DashboardView extends VBox {

    private final DashboardController dashboardController;
    private final ProyectoDAO proyectoDAO;

    public DashboardView() {
        this.dashboardController = new DashboardController();
        this.proyectoDAO = new ProyectoDAO();

        setSpacing(20);
        setPadding(new Insets(10));

        // Cargar métricas en tiempo real desde la Base de Datos
        int totalClientes = dashboardController.obtenerTotalClientes();
        int totalPropiedades = dashboardController.obtenerTotalPropiedades();
        int totalProyectosProgreso = dashboardController.obtenerTotalProyectosEnProgreso();

        // 1. Tarjetas Superiores de Métricas en Tiempo Real
        HBox topCards = new HBox(20);
        topCards.getChildren().addAll(
            createMetricCard("M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z", "Total Clientes Registrados", String.valueOf(totalClientes), "#eff6ff", "#3b82f6"),
            createMetricCard("M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z", "Propiedades Registradas", String.valueOf(totalPropiedades), "#f0fdf4", "#22c55e"),
            createMetricCard("M20 6h-8l-2-2H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2zm0 12H4V8h16v10z", "Proyectos en Progreso", String.valueOf(totalProyectosProgreso), "#fef3c7", "#f59e0b")
        );

        // 2. Gráficos alimentados únicamente por funciones PostgreSQL
        HBox middleSection = new HBox(20);
        
        VBox chart1 = new VBox(15);
        chart1.getStyleClass().add("main-card");
        chart1.setPrefWidth(430);
        Label title1 = new Label("Distribución de Clientes");
        title1.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1f2937;");

        Node clientesChart = crearGraficoClientes();
        chart1.getChildren().addAll(title1, clientesChart);

        VBox chart2 = new VBox(15);
        chart2.getStyleClass().add("main-card");
        HBox.setHgrow(chart2, Priority.ALWAYS);
        BorderPane header2 = new BorderPane();
        Label lbl2 = new Label("Actividad de Proyectos (Semana actual)");
        lbl2.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1f2937;");
        ComboBox<String> vista = new ComboBox<>();
        vista.getItems().addAll("Semanal", "Mensual");
        vista.setValue("Semanal");
        vista.setPrefWidth(115);
        header2.setLeft(lbl2);
        header2.setRight(vista);

        StackPane actividadWrapper = new StackPane();
        VBox.setVgrow(actividadWrapper, Priority.ALWAYS);
        cargarGraficoActividad(actividadWrapper, "SEMANAL");
        vista.setOnAction(event -> {
            boolean semanal = "Semanal".equals(vista.getValue());
            lbl2.setText(semanal ? "Actividad de Proyectos (Semana actual)"
                    : "Actividad de Proyectos (Últimos 6 meses)");
            cargarGraficoActividad(actividadWrapper, semanal ? "SEMANAL" : "MENSUAL");
        });
        chart2.getChildren().addAll(header2, actividadWrapper);

        middleSection.getChildren().addAll(chart1, chart2);

        // 3. Sección Inferior: Lista de Proyectos Recientes en Tiempo Real
        VBox bottomSection = new VBox(15);
        bottomSection.getStyleClass().add("main-card");
        BorderPane header3 = new BorderPane();
        Label lbl3 = new Label("Proyectos Recientes (Base de Datos)");
        lbl3.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1f2937;");
        
        header3.setLeft(lbl3);
        
        // Encabezado de la Tabla
        HBox tableHeader = new HBox(20);
        tableHeader.setStyle("-fx-border-width: 0 0 1 0; -fx-border-color: #e5e7eb; -fx-padding: 10 0;");
        tableHeader.getChildren().addAll(
            createColHeader("Código", 120),
            createColHeader("Diseñadora", 140),
            createColHeader("Presupuesto", 140),
            createColHeader("Estado", 140),
            createColHeader("Prioridad", 120)
        );
        
        VBox tableRows = new VBox(10);
        List<Proyecto> proyectos = proyectoDAO.listarProyectos();
        
        if (proyectos != null && !proyectos.isEmpty()) {
            int limite = Math.min(proyectos.size(), 5);
            for (int i = 0; i < limite; i++) {
                Proyecto p = proyectos.get(i);
                HBox tableRow = new HBox(20);
                tableRow.setStyle("-fx-padding: 10 0; -fx-border-width: 0 0 1 0; -fx-border-color: #f3f4f6;");
                tableRow.getChildren().addAll(
                    createColData(p.getCodigo(), 120, true),
                    createColData(p.getDisenadoraDocumento() != null ? p.getDisenadoraDocumento() : "N/A", 140, false),
                    createColData(p.getPresupuesto() != null ? "$" + String.format("%,.0f", p.getPresupuesto()) : "$0", 140, false),
                    createBadge(p.getEstado() != null ? p.getEstado().toString() : "Solicitado", "#2563eb", "#eff6ff", 140),
                    createColData(p.getPrioridad() != null ? p.getPrioridad().toString() : "Media", 120, false)
                );
                tableRows.getChildren().add(tableRow);
            }
        } else {
            Label noData = new Label("No hay proyectos registrados en la base de datos.");
            noData.setStyle("-fx-text-fill: #9ca3af; -fx-padding: 15;");
            tableRows.getChildren().add(noData);
        }

        bottomSection.getChildren().addAll(header3, tableHeader, tableRows);

        this.getChildren().addAll(topCards, middleSection, bottomSection);
    }

    private VBox createMetricCard(String svgData, String title, String value, String bgCircleColor, String iconColor) {
        VBox card = new VBox(10);
        card.getStyleClass().add("main-card");
        HBox.setHgrow(card, Priority.ALWAYS);
        
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        
        SVGPath svg = new SVGPath();
        svg.setContent(svgData);
        svg.setFill(Color.web(iconColor));
        svg.setScaleX(1.5);
        svg.setScaleY(1.5);
        
        StackPane iconPane = new StackPane(svg);
        iconPane.setStyle("-fx-background-color: " + bgCircleColor + "; -fx-background-radius: 50; -fx-padding: 15;");
        
        VBox texts = new VBox(5);
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 13px; -fx-font-weight: 500;");
        Label valLbl = new Label(value);
        valLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 26px; -fx-text-fill: #111827;");
        texts.getChildren().addAll(titleLbl, valLbl);
        
        header.getChildren().addAll(iconPane, texts);
        card.getChildren().add(header);
        
        return card;
    }
    
    private Node crearGraficoClientes() {
        String[] colores = {"#173b82", "#1677f2", "#4f86ed", "#9eb0d2", "#cbd2dc", "#071f4d"};
        List<DashboardDAO.DistribucionCliente> distribucion = dashboardController.obtenerDistribucionClientes();

        PieChart chart = new PieChart();
        chart.setLabelsVisible(false);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setStartAngle(0);
        chart.setClockwise(true);
        chart.setPrefSize(250, 250);
        chart.setMinSize(250, 250);
        chart.setMaxSize(250, 250);

        Pane etiquetas = new Pane();
        etiquetas.setMouseTransparent(true);
        etiquetas.setPrefSize(250, 250);
        etiquetas.setMinSize(250, 250);
        etiquetas.setMaxSize(250, 250);

        VBox leyenda = new VBox(12);
        leyenda.setAlignment(Pos.CENTER_LEFT);
        leyenda.setMinWidth(125);

        for (int i = 0; i < distribucion.size(); i++) {
            DashboardDAO.DistribucionCliente item = distribucion.get(i);
            String color = colores[i % colores.length];
            PieChart.Data dato = new PieChart.Data(item.tipo(), item.cantidad());
            final String estilo = "-fx-pie-color: " + color + ";";
            dato.nodeProperty().addListener((observable, anterior, nodo) -> {
                if (nodo != null) nodo.setStyle(estilo);
            });
            chart.getData().add(dato);

            Circle marca = new Circle(6, Color.web(color));
            Label tipo = new Label(item.tipo());
            tipo.setStyle("-fx-text-fill: #374151; -fx-font-size: 12px;");
            HBox fila = new HBox(8, marca, tipo);
            fila.setAlignment(Pos.CENTER_LEFT);
            leyenda.getChildren().add(fila);
        }

        StackPane grafico = new StackPane(chart, etiquetas);
        grafico.setPrefSize(250, 250);
        grafico.setMinSize(250, 250);
        grafico.setMaxSize(250, 250);

        Runnable ubicarCantidades = () -> {
            etiquetas.getChildren().clear();
            double total = distribucion.stream().mapToDouble(DashboardDAO.DistribucionCliente::cantidad).sum();
            if (total <= 0) return;
            double angulo = 0;
            double centroX = etiquetas.getWidth() / 2;
            double centroY = etiquetas.getHeight() / 2;
            double radioTexto = Math.min(etiquetas.getWidth(), etiquetas.getHeight()) * 0.27;
            for (DashboardDAO.DistribucionCliente item : distribucion) {
                double apertura = 360 * item.cantidad() / total;
                double medio = Math.toRadians(angulo + apertura / 2);
                Label cantidad = new Label(String.valueOf(item.cantidad()));
                cantidad.setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;"
                        + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 2, 0, 0, 1);");
                cantidad.applyCss();
                cantidad.autosize();
                cantidad.relocate(
                        centroX + Math.cos(medio) * radioTexto - cantidad.getWidth() / 2,
                        centroY + Math.sin(medio) * radioTexto - cantidad.getHeight() / 2);
                etiquetas.getChildren().add(cantidad);
                angulo += apertura;
            }
        };
        etiquetas.widthProperty().addListener((obs, oldValue, newValue) -> Platform.runLater(ubicarCantidades));
        etiquetas.heightProperty().addListener((obs, oldValue, newValue) -> Platform.runLater(ubicarCantidades));
        Platform.runLater(ubicarCantidades);

        HBox contenido = new HBox(15, grafico, leyenda);
        contenido.setAlignment(Pos.CENTER_LEFT);
        return contenido;
    }

    private void cargarGraficoActividad(StackPane wrapper, String vista) {
        CategoryAxis ejeX = new CategoryAxis();
        NumberAxis ejeY = new NumberAxis();
        ejeY.setLabel("Proyectos solicitados");
        ejeY.setForceZeroInRange(true);
        ejeY.setMinorTickVisible(false);

        BarChart<String, Number> chart = new BarChart<>(ejeX, ejeY);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setCategoryGap(18);
        chart.setBarGap(4);
        chart.setPrefHeight(260);

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        List<DashboardDAO.ActividadProyecto> actividad = dashboardController.obtenerActividadProyectos(vista);
        actividad.stream().sorted(java.util.Comparator.comparingInt(DashboardDAO.ActividadProyecto::orden))
                .forEach(item -> serie.getData().add(new XYChart.Data<>(item.etiqueta(), item.cantidad())));
        chart.getData().add(serie);
        wrapper.getChildren().setAll(chart);
    }
    
    private Label createColHeader(String text, int width) {
        Label lbl = new Label(text);
        lbl.setPrefWidth(width);
        lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #6b7280; -fx-font-size: 12px;");
        return lbl;
    }
    
    private Label createColData(String text, int width, boolean bold) {
        Label lbl = new Label(text);
        lbl.setPrefWidth(width);
        lbl.setStyle("-fx-text-fill: #374151; -fx-font-size: 13px;" + (bold ? " -fx-font-weight: bold;" : ""));
        return lbl;
    }
    
    private HBox createBadge(String text, String color, String bgColor, int width) {
        HBox box = new HBox();
        box.setPrefWidth(width);
        Label badge = new Label(text);
        badge.setStyle("-fx-background-color: " + bgColor + "; -fx-text-fill: " + color + "; -fx-padding: 3 10; -fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: bold;");
        box.getChildren().add(badge);
        return box;
    }
}
