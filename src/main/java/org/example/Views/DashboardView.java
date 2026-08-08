package org.example.Views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class DashboardView extends VBox {

    public DashboardView() {
        setSpacing(20);
        setPadding(new Insets(10));

        // Top Metrics Cards
        HBox topCards = new HBox(20);
        topCards.getChildren().addAll(
            createMetricCard("👥", "Total Clientes", "2"),
            createMetricCard("🏠", "Propiedades Activas", "1"),
            createMetricCard("💼", "Proyectos en Progreso", "1")
        );

        // Middle Section (Charts)
        HBox middleSection = new HBox(20);
        
        // Donut Chart placeholder
        VBox chart1 = new VBox(15);
        chart1.getStyleClass().add("main-card");
        chart1.setPrefWidth(300);
        chart1.getChildren().add(new Label("Tipos de Clientes"));
        ((Label)chart1.getChildren().get(0)).setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        Circle donut = new Circle(70, Color.TRANSPARENT);
        donut.setStroke(Color.web("#387BFF"));
        donut.setStrokeWidth(20);
        donut.getStrokeDashArray().addAll(60d, 10d, 30d, 10d); // Fake segments
        StackPane donutWrapper = new StackPane(donut);
        donutWrapper.setPadding(new Insets(20));
        chart1.getChildren().add(donutWrapper);
        
        // Bar Chart placeholder
        VBox chart2 = new VBox(15);
        chart2.getStyleClass().add("main-card");
        HBox.setHgrow(chart2, Priority.ALWAYS);
        BorderPane header2 = new BorderPane();
        Label lbl2 = new Label("Actividad de Proyectos (Semana)");
        lbl2.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        Label lblView = new Label("View: Week ▾");
        header2.setLeft(lbl2);
        header2.setRight(lblView);
        
        HBox bars = new HBox(15);
        bars.setAlignment(Pos.BOTTOM_CENTER);
        bars.setPrefHeight(150);
        bars.getChildren().addAll(
            createBar("Mon", 30),
            createBar("Tue", 80),
            createBar("Wed", 50),
            createBar("Thu", 120),
            createBar("Fri", 70),
            createBar("Sat", 40),
            createBar("Sun", 60)
        );
        chart2.getChildren().addAll(header2, bars);

        middleSection.getChildren().addAll(chart1, chart2);

        // Bottom Section (Recent Projects Table)
        VBox bottomSection = new VBox(15);
        bottomSection.getStyleClass().add("main-card");
        BorderPane header3 = new BorderPane();
        Label lbl3 = new Label("Proyectos Recientes");
        lbl3.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        HBox filters = new HBox(15);
        Label f1 = new Label("Nuevos");
        f1.setStyle("-fx-font-weight: bold; -fx-border-width: 0 0 2 0; -fx-border-color: #387BFF;");
        Label f2 = new Label("Completados");
        f2.setStyle("-fx-text-fill: #9ca3af;");
        Label f3 = new Label("Cancelados");
        f3.setStyle("-fx-text-fill: #9ca3af;");
        filters.getChildren().addAll(f1, f2, f3);
        header3.setLeft(lbl3);
        header3.setRight(filters);
        
        // Fake table header
        HBox tableHeader = new HBox(20);
        tableHeader.setStyle("-fx-border-width: 0 0 1 0; -fx-border-color: #e5e7eb; -fx-padding: 10 0;");
        tableHeader.getChildren().addAll(
            createColHeader("Código", 100),
            createColHeader("Diseñadora", 150),
            createColHeader("Presupuesto", 150),
            createColHeader("Estado", 150),
            createColHeader("Prioridad", 100)
        );
        
        // Fake table row
        HBox tableRow = new HBox(20);
        tableRow.setStyle("-fx-padding: 15 0;");
        tableRow.getChildren().addAll(
            createColData("PRJ-001", 100, true),
            createColData("DIS-001", 150, false),
            createColData("$5,000,000", 150, false),
            createBadge("En Progreso", "#387BFF", "#eff6ff", 150),
            createColData("Alta", 100, false)
        );
        
        bottomSection.getChildren().addAll(header3, tableHeader, tableRow);

        this.getChildren().addAll(topCards, middleSection, bottomSection);
    }

    private VBox createMetricCard(String icon, String title, String value) {
        VBox card = new VBox(10);
        card.getStyleClass().add("main-card");
        HBox.setHgrow(card, Priority.ALWAYS);
        
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-background-color: #f3f4f6; -fx-background-radius: 50; -fx-padding: 15; -fx-font-size: 20px;");
        
        VBox texts = new VBox(5);
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 13px;");
        Label valLbl = new Label(value);
        valLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 24px; -fx-text-fill: #1f2937;");
        texts.getChildren().addAll(titleLbl, valLbl);
        
        header.getChildren().addAll(iconLbl, texts);
        card.getChildren().add(header);
        
        return card;
    }
    
    private VBox createBar(String label, int height) {
        VBox col = new VBox(5);
        col.setAlignment(Pos.BOTTOM_CENTER);
        Region bar = new Region();
        bar.setPrefWidth(30);
        bar.setPrefHeight(height);
        bar.setStyle("-fx-background-color: #1f2937; -fx-background-radius: 4 4 0 0;");
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 10px; -fx-text-fill: #9ca3af;");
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
