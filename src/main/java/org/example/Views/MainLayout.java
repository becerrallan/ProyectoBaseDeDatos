package org.example.Views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.HashMap;
import java.util.Map;

public class MainLayout extends BorderPane {

    private StackPane contentArea;
    private Label headerTitleLabel;
    private final Map<String, Region> views = new HashMap<>();
    private final VBox sidebar;
    private Button activeButton = null;

    public MainLayout() {
        this.getStyleClass().add("main-layout");

        // 1. Sidebar
        // Los 14 modulos mas la ficha de perfil no caben en pantallas de 768 px de alto,
        // asi que la barra lateral tambien va dentro de un ScrollPane. Con fitToHeight
        // ocupa todo el alto cuando sobra espacio, y aparece la barra de desplazamiento
        // solo cuando falta.
        sidebar = createSidebar();
        ScrollPane sidebarScroll = new ScrollPane(sidebar);
        sidebarScroll.setFitToWidth(true);
        sidebarScroll.setFitToHeight(true);
        sidebarScroll.setPannable(true);
        sidebarScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sidebarScroll.setPrefWidth(250);
        sidebarScroll.setMinWidth(250);
        sidebarScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        this.setLeft(sidebarScroll);

        // 2. Center Area (Header + Content)
        BorderPane centerArea = new BorderPane();
        
        // Header
        HBox header = createHeader();
        centerArea.setTop(header);

        // Content Area
        contentArea = new StackPane();
        contentArea.setPadding(new Insets(25));

        // El contenido va dentro de un ScrollPane para que ninguna vista quede recortada
        // cuando la ventana es mas pequena que el modulo que se esta mostrando.
        // fitToWidth y fitToHeight hacen que la vista ocupe todo el espacio disponible
        // cuando sobra, y que aparezca la barra de desplazamiento solo cuando falta.
        ScrollPane contentScroll = new ScrollPane(contentArea);
        contentScroll.setFitToWidth(true);
        contentScroll.setFitToHeight(true);
        contentScroll.setPannable(true);
        contentScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        centerArea.setCenter(contentScroll);

        this.setCenter(centerArea);

        // Setup Initial Views
        setupViews();
    }

    private HBox createHeader() {
        HBox header = new HBox();
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);

        headerTitleLabel = new Label("Dashboard");
        headerTitleLabel.getStyleClass().add("header-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(headerTitleLabel, spacer);
        return header;
    }

    private VBox createSidebar() {
        VBox vbox = new VBox();
        vbox.getStyleClass().add("sidebar");
        vbox.setPrefWidth(250);
        vbox.setPadding(new Insets(30, 20, 20, 20));
        vbox.setSpacing(5);

        // Profile Area
        VBox profileBox = new VBox(5);
        profileBox.setAlignment(Pos.CENTER);
        profileBox.setPadding(new Insets(0, 0, 30, 0));

        SVGPath avatarIcon = new SVGPath();
        avatarIcon.setContent("M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z");
        avatarIcon.setFill(Color.web("#a0a5b1"));
        avatarIcon.setScaleX(1.8);
        avatarIcon.setScaleY(1.8);
        
        Circle clip = new Circle(30, 30, 30);
        clip.setFill(Color.web("#3d485c"));
        StackPane avatarPane = new StackPane(clip, avatarIcon);

        Label name = new Label("Admin Usuario");
        name.setFont(Font.font("SansSerif", FontWeight.BOLD, 16));
        name.getStyleClass().add("profile-name");

        Label id = new Label("#ID 123456789");
        id.setFont(Font.font("SansSerif", 11));
        id.getStyleClass().add("profile-id");

        profileBox.getChildren().addAll(avatarPane, name, id);
        vbox.getChildren().add(profileBox);

        // Nav Buttons
        addNavButton(vbox, "Dashboard", "Dashboard", "M3 3v18h18V3H3zm16 16H5V5h14v14zM7 10h2v7H7v-7zm4-5h2v12h-2V5zm4 3h2v9h-2V8z");
        addNavButton(vbox, "Reportes", "Reportes", "M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zM9 17H7v-7h2v7zm4 0h-2V7h2v10zm4 0h-2v-4h2v4z");
        addNavButton(vbox, "Clientes", "Clientes", "M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z");
        addNavButton(vbox, "Propiedades", "Propiedades", "M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z");
        addNavButton(vbox, "Proyectos", "Proyectos", "M20 6h-8l-2-2H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2zm0 12H4V8h16v10z");
        addNavButton(vbox, "Servicios", "Servicios", "M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.06-.94l2.03-1.58c.18-.14.23-.41.12-.61l-1.92-3.32c-.12-.22-.37-.29-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54c-.04-.24-.24-.41-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.73 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.06.94l-2.03 1.58c-.18.14-.23.41-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .43-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.49-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z");
        addNavButton(vbox, "Artículos", "Artículos", "M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm0 16H5V5h14v14zM7 10h2v7H7zm4-3h2v10h-2zm4 6h2v4h-2z");
        addNavButton(vbox, "Proveedores", "Proveedores", "M12 7V3H2v18h20V7H12zM6 19H4v-2h2v2zm0-4H4v-2h2v2zm0-4H4V9h2v2zm0-4H4V5h2v2zm4 12H8v-2h2v2zm0-4H8v-2h2v2zm0-4H8V9h2v2zm0-4H8V5h2v2zm10 12h-8v-2h2v-2h-2v-2h2v-2h-2V9h8v10zm-2-8h-2v2h2v-2zm0 4h-2v2h2v-2z");
        addNavButton(vbox, "Fotógrafos", "Fotógrafos", "M9.4 10.5l4.77-8.26C13.47 2.09 12.75 2 12 2c-2.4 0-4.6.85-6.32 2.25l3.66 6.35.06-.1zM21 12c0-1.3-.26-2.53-.73-3.66L13.3 6h-1l4.89 8.47-.94 1.63L21 12zM2.81 14.12l4.9-8.49C6.06 6.83 5 9.29 5 12c0 2.45 1.05 4.67 2.71 6.32l2.36-4.09-7.26-.11zm11.39-2.03L9.3 3.61C7.8 4.29 6.55 5.4 5.75 6.78l4.89 8.47L14.2 12.09zM19.19 12c0 .94-.19 1.83-.52 2.65H11.23l2.84 4.92c3.08-.75 5.45-3.32 5.9-6.52l-.78-1.05z");
        addNavButton(vbox, "Diseñadoras", "Diseñadoras", "M12 2C6.49 2 2 6.49 2 12s4.49 10 10 10c1.38 0 2.5-1.12 2.5-2.5 0-.61-.23-1.17-.61-1.61-.35-.39-.58-.93-.58-1.5 0-1.1.9-2 2-2h1.59c2.76 0 5-2.24 5-5 0-4.42-4.49-8-10-8zm-3.5 10c-.83 0-1.5-.67-1.5-1.5S7.67 9 8.5 9s1.5.67 1.5 1.5S9.33 12 8.5 12zm2-4c-.83 0-1.5-.67-1.5-1.5S9.67 5 10.5 5s1.5.67 1.5 1.5S11.33 8 10.5 8zm3.5 0c-.83 0-1.5-.67-1.5-1.5S11.67 5 12.5 5s1.5.67 1.5 1.5S13.33 8 12.5 8zm2 4c-.83 0-1.5-.67-1.5-1.5S13.67 9 14.5 9s1.5.67 1.5 1.5-.67 1.5-1.5 1.5z");
        addNavButton(vbox, "Pagos", "Pagos", "M20 4H4c-1.11 0-1.99.89-1.99 2L2 18c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V6c0-1.11-.89-2-2-2zm0 14H4v-6h16v6zm0-10H4V6h16v2z");
        addNavButton(vbox, "Asignaciones", "Asignaciones", "M3.9 12c0-1.71 1.39-3.1 3.1-3.1h4V7H7c-2.76 0-5 2.24-5 5s2.24 5 5 5h4v-1.9H7c-1.71 0-3.1-1.39-3.1-3.1zM8 13h8v-2H8v2zm9-6h-4v1.9h4c1.71 0 3.1 1.39 3.1 3.1s-1.39 3.1-3.1 3.1h-4V17h4c2.76 0 5-2.24 5-5s-2.24-5-5-5z");
        addNavButton(vbox, "Nuevo Proyecto", "Nuevo Proyecto", "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z");
        addNavButton(vbox, "Importar Datos", "Importar Datos", "M9 16h6v-6h4l-7-7-7 7h4v6zm-4 2h14v2H5v-2z");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        vbox.getChildren().add(spacer);

        return vbox;
    }

    private void addNavButton(VBox sidebar, String text, String viewId, String svgPath) {
        Button btn = new Button(" " + text);
        SVGPath svg = new SVGPath();
        svg.setContent(svgPath);
        svg.setFill(Color.web("#a0a5b1"));
        btn.setGraphic(svg);
        btn.getStyleClass().add("sidebar-button");
        btn.setMaxWidth(Double.MAX_VALUE);
        
        btn.setOnAction(e -> {
            switchView(viewId);
            if (activeButton != null) {
                activeButton.getStyleClass().remove("sidebar-button-active");
            }
            btn.getStyleClass().add("sidebar-button-active");
            activeButton = btn;
        });

        sidebar.getChildren().add(btn);
    }

    private void setupViews() {
        views.put("Dashboard", new DashboardView());
        views.put("Reportes", new ReportesView());
        views.put("Clientes", new ClienteView());
        views.put("Propiedades", new PropiedadView());
        views.put("Proyectos", new ProyectoView());
        views.put("Servicios", new ServicioView());
        views.put("Artículos", new ArticuloView());
        views.put("Proveedores", new ProveedorView());
        views.put("Fotógrafos", new FotografoView());
        views.put("Diseñadoras", new DisenadoraView());
        views.put("Pagos", new PagoView());
        views.put("Asignaciones", new ProyectoServicioView());
        views.put("Nuevo Proyecto", new RegistroProyectoView());
        views.put("Importar Datos", new ImportacionView());

        switchView("Dashboard");
        
        if (!sidebar.getChildren().isEmpty()) {
            // Find the Dashboard button and fire it
            for (javafx.scene.Node node : sidebar.getChildren()) {
                if (node instanceof Button && ((Button)node).getText().contains("Dashboard")) {
                    ((Button)node).fire();
                    break;
                }
            }
        }
    }

    private void switchView(String viewId) {
        Region view = views.get(viewId);
        if (view == null) {
            // Placeholder for unimplemented views
            Label placeholder = new Label(viewId + " - Próximamente (En Migración)");
            placeholder.setFont(Font.font(20));
            view = new StackPane(placeholder);
        }
        
        headerTitleLabel.setText(viewId);
        contentArea.getChildren().setAll(view);
    }
}
