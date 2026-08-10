package org.example.Views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import org.example.Controller.ImportacionController;
import org.example.Model.DAO.ImportacionDAO;

import java.io.File;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Modulo de carga de archivos: lee los archivos derivados de la normalizacion
 * (formato CSV) y guarda su contenido en la base de datos dentro de una unica
 * transaccion.
 */
public class ImportacionView extends VBox {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final ImportacionController controller;

    private TextField txtCarpeta;
    private CheckBox chkLimpiar;
    private Button btnImportar;
    private TextArea areaLog;
    private Label lblRegistros;
    private Label lblEstado;
    private File carpetaSeleccionada;

    public ImportacionView() {
        this.controller = new ImportacionController(new ImportacionDAO());
        initUI();
        preseleccionarCarpetaDatos();
    }

    private void initUI() {
        setSpacing(20);
        setPadding(new Insets(20));
        getStyleClass().add("root");

        // 1. Encabezado (titulo + indicadores)
        BorderPane headerPanel = new BorderPane();

        VBox titleContainer = new VBox(5);
        Label lblTitle = new Label("📥 Carga de Archivos a la Base de Datos");
        lblTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1f2937;");
        Label lblSubtitle = new Label("Lee los archivos derivados de la normalizacion y los guarda en PostgreSQL.");
        lblSubtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #6b7280;");
        titleContainer.getChildren().addAll(lblTitle, lblSubtitle);
        headerPanel.setLeft(titleContainer);

        HBox kpiPanel = new HBox(15);
        kpiPanel.setAlignment(Pos.CENTER_RIGHT);
        lblRegistros = new Label("0");
        kpiPanel.getChildren().add(createKpiCard("📦 Registros Procesados", lblRegistros, "#387BFF"));
        lblEstado = new Label("Listo");
        kpiPanel.getChildren().add(createKpiCard("⚡ Estado", lblEstado, "#10b981"));
        headerPanel.setRight(kpiPanel);

        // 2. Panel principal
        VBox mainContentPanel = new VBox(15);
        mainContentPanel.getStyleClass().add("main-card");
        VBox.setVgrow(mainContentPanel, Priority.ALWAYS);

        // Barra de seleccion de carpeta
        HBox toolbarPanel = new HBox(15);
        toolbarPanel.setAlignment(Pos.CENTER_LEFT);

        Label lblCarpeta = new Label("Carpeta:");
        lblCarpeta.setStyle("-fx-font-weight: bold;");

        txtCarpeta = new TextField();
        txtCarpeta.setPromptText("Seleccione la carpeta que contiene los archivos CSV...");
        txtCarpeta.setEditable(false);
        txtCarpeta.setPrefWidth(420);
        txtCarpeta.setStyle("-fx-background-radius: 5; -fx-border-color: #e5e7eb; -fx-border-radius: 5; -fx-background-color: #ffffff;");

        Button btnExaminar = new Button("Examinar...");
        btnExaminar.setStyle("-fx-background-color: #6b7280; -fx-text-fill: white; -fx-background-radius: 5; -fx-cursor: hand;");
        btnExaminar.setOnAction(e -> seleccionarCarpeta());

        btnImportar = new Button("⬆ Importar a la base de datos");
        btnImportar.setStyle("-fx-background-color: #387BFF; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand;");
        btnImportar.setOnAction(e -> ejecutarImportacion());

        toolbarPanel.getChildren().addAll(lblCarpeta, txtCarpeta, btnExaminar, btnImportar);

        chkLimpiar = new CheckBox("Vaciar las tablas de negocio antes de importar (elimina los datos actuales)");
        chkLimpiar.setStyle("-fx-text-fill: #b91c1c;");

        Label lblAyuda = new Label(
            "La carpeta debe contener los diez archivos numerados en orden de carga: " +
            "01_cliente.csv, 02_propiedad.csv, 03_disenadora.csv, 04_fotografo.csv, 05_proveedor.csv, " +
            "06_servicio.csv, 07_proyecto.csv, 08_proyecto_servicio.csv, 09_articulo.csv y 10_pago.csv. " +
            "Sin vaciar, los registros existentes se actualizan y los nuevos se insertan. " +
            "Toda la carga se ejecuta en una sola transaccion: si algo falla, no se guarda nada.");
        lblAyuda.setWrapText(true);
        lblAyuda.setStyle("-fx-font-size: 12px; -fx-text-fill: #6b7280;");

        areaLog = new TextArea();
        areaLog.setEditable(false);
        areaLog.setWrapText(false);
        areaLog.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace; -fx-font-size: 12px;");
        VBox.setVgrow(areaLog, Priority.ALWAYS);

        mainContentPanel.getChildren().addAll(toolbarPanel, chkLimpiar, lblAyuda, new Separator(), areaLog);

        getChildren().addAll(headerPanel, mainContentPanel);
    }

    /** Si la aplicacion se ejecuta desde la raiz del proyecto, la carpeta datos/ ya existe. */
    private void preseleccionarCarpetaDatos() {
        File porDefecto = new File(System.getProperty("user.dir"), "datos");
        if (porDefecto.isDirectory()) {
            carpetaSeleccionada = porDefecto;
            txtCarpeta.setText(porDefecto.getAbsolutePath());
            escribir("Carpeta detectada automaticamente: " + porDefecto.getAbsolutePath());
        } else {
            escribir("Seleccione la carpeta que contiene los archivos CSV para comenzar.");
        }
    }

    private void seleccionarCarpeta() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Seleccione la carpeta con los archivos CSV");
        if (carpetaSeleccionada != null && carpetaSeleccionada.isDirectory()) {
            chooser.setInitialDirectory(carpetaSeleccionada);
        }
        File elegida = chooser.showDialog(getScene() != null ? getScene().getWindow() : null);
        if (elegida != null) {
            carpetaSeleccionada = elegida;
            txtCarpeta.setText(elegida.getAbsolutePath());
            escribir("Carpeta seleccionada: " + elegida.getAbsolutePath());
        }
    }

    private void ejecutarImportacion() {
        if (carpetaSeleccionada == null || !carpetaSeleccionada.isDirectory()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Carpeta no seleccionada",
                    "Seleccione primero la carpeta que contiene los archivos CSV.");
            return;
        }

        if (chkLimpiar.isSelected()) {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar vaciado de tablas");
            confirmacion.setHeaderText("Se eliminaran todos los datos actuales");
            confirmacion.setContentText(
                "Marco la opcion de vaciar las tablas de negocio antes de importar.\n\n" +
                "Se eliminaran los registros de las diez tablas y se cargaran los de los archivos. " +
                "La operacion es parte de la misma transaccion: si la carga falla, los datos actuales " +
                "se conservan.\n\n¿Desea continuar?");
            if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                escribir("Importacion cancelada por el usuario.");
                return;
            }
        }

        btnImportar.setDisable(true);
        lblEstado.setText("Importando...");
        escribir("");
        escribir("=== Inicio de la importacion ===");

        ImportacionDAO.Resultado resultado =
                controller.importarArchivos(carpetaSeleccionada, chkLimpiar.isSelected(), this::escribir);

        lblRegistros.setText(String.valueOf(resultado.totalInsertados));

        if (resultado.exito) {
            lblEstado.setText("Completado");
            StringBuilder detalle = new StringBuilder();
            for (Map.Entry<String, Integer> e : resultado.porTabla.entrySet()) {
                detalle.append(e.getKey()).append(": ").append(e.getValue()).append(" registros\n");
            }
            mostrarAlerta(Alert.AlertType.INFORMATION, "Importacion completada",
                    resultado.mensaje + "\n\n" + detalle);
        } else {
            lblEstado.setText("Con errores");
            mostrarAlerta(Alert.AlertType.ERROR, "La importacion no se completo", resultado.mensaje);
        }

        escribir("=== Fin de la importacion ===");
        btnImportar.setDisable(false);
    }

    private void escribir(String mensaje) {
        if (mensaje == null || mensaje.isEmpty()) {
            areaLog.appendText("\n");
        } else {
            areaLog.appendText("[" + LocalTime.now().format(HORA) + "] " + mensaje + "\n");
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String contenido) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(contenido);
        alerta.showAndWait();
    }

    private VBox createKpiCard(String titulo, Label valorLabel, String color) {
        VBox card = new VBox(2);
        card.setPadding(new Insets(8, 15, 8, 15));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-border-color: #e5e7eb; " +
                      "-fx-border-radius: 8; -fx-border-width: 1;");

        Label lblTitulo = new Label(titulo);
        lblTitulo.setStyle("-fx-font-size: 11px; -fx-text-fill: #6b7280;");
        valorLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        card.getChildren().addAll(lblTitulo, valorLabel);
        return card;
    }
}
