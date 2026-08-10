package org.example.Views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import org.example.Controller.DashboardController;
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

        // 2. Sección Central (Gráficos y Visualización)
        HBox middleSection = new HBox(20);
        
        // Gráfico de Donut Decorativo
        VBox chart1 = new VBox(15);
        chart1.getStyleClass().add("main-card");
        chart1.setPrefWidth(300);
        Label title1 = new Label("Distribución de Clientes");
        title1.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1f2937;");
        
        Circle donut = new Circle(70, Color.TRANSPARENT);
        donut.setStroke(Color.web("#3b82f6"));
        donut.setStrokeWidth(20);
        donut.getStrokeDashArray().addAll(60d, 10d, 30d, 10d);
        
        StackPane donutWrapper = new StackPane(donut);
        donutWrapper.setPadding(new Insets(20));
        chart1.getChildren().addAll(title1, donutWrapper);
        
        // Gráfico de Barras Decorativo
        VBox chart2 = new VBox(15);
        chart2.getStyleClass().add("main-card");
        HBox.setHgrow(chart2, Priority.ALWAYS);
        BorderPane header2 = new BorderPane();
        Label lbl2 = new Label("Actividad de Proyectos (Semana)");
        lbl2.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1f2937;");
        Label lblView = new Label("Vista: Semanal ▾");
        lblView.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 12px;");
        header2.setLeft(lbl2);
        header2.setRight(lblView);
        
        HBox bars = new HBox(15);
        bars.setAlignment(Pos.BOTTOM_CENTER);
        bars.setPrefHeight(150);
        bars.getChildren().addAll(
            createBar("Lun", 30),
            createBar("Mar", 80),
            createBar("Mié", 50),
            createBar("Jue", 120),
            createBar("Vie", 70),
            createBar("Sáb", 40),
            createBar("Dom", 60)
        );
        chart2.getChildren().addAll(header2, bars);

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
    
    private VBox createBar(String label, int height) {
        VBox col = new VBox(5);
        col.setAlignment(Pos.BOTTOM_CENTER);
        Region bar = new Region();
        bar.setPrefWidth(30);
        bar.setPrefHeight(height);
        bar.setStyle("-fx-background-color: #3b82f6; -fx-background-radius: 4 4 0 0;");
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #6b7280;");
        col.getChildren().addAll(bar, lbl);
        return col;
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
