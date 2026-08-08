package org.example.Views;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.Controller.ServicioController;
import org.example.Model.DAO.ServicioDAO;
import org.example.Model.Entity.Servicio;

import java.math.BigDecimal;

public class ServicioView extends GenericCrudView<Servicio> {

    private final ServicioController servicioController;

    private TextField txtIdServicio;
    private TextField txtNombre;
    private ComboBox<String> cbCategoria;
    private TextField txtPrecioBase;
    private TextField txtDuracionEstimadaDias;

    private Stage formStage;

    public ServicioView() {
        super("Gestión de Servicios", "Ver, buscar y administrar registros");
        this.servicioController = new ServicioController(new ServicioDAO());

        setupColumns();
        setupActions();
        crearDialogoFormulario();
        cargarDatosTabla();
    }

    private void setupColumns() {
        addColumn("ID", "idServicio");
        addColumn("NOMBRE", "nombre");
        addColumn("CATEGORÍA", "categoria");
        addColumn("PRECIO BASE", "precioBase");
        addColumn("DURACIÓN (DÍAS)", "duracionEstimadaDias");
    }

    private void setupActions() {
        setActions(
            () -> mostrarDialogoFormulario(null),
            s -> mostrarDialogoFormulario(s),
            s -> eliminarServicio(s)
        );
    }

    @Override
    protected boolean matchItem(Servicio item, String lowerCaseFilter) {
        if (item.getNombre().toLowerCase().contains(lowerCaseFilter)) return true;
        if (item.getCategoria().toLowerCase().contains(lowerCaseFilter)) return true;
        return false;
    }

    private void crearDialogoFormulario() {
        formStage = new Stage();
        formStage.initModality(Modality.APPLICATION_MODAL);
        formStage.setTitle("Formulario de Servicio");
        formStage.setResizable(false);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(12);
        grid.setHgap(10);
        grid.setStyle("-fx-background-color: #ffffff;");

        txtIdServicio = new TextField();
        txtNombre = new TextField();
        cbCategoria = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.CATEGORIAS_SERVICIO));
        txtPrecioBase = new TextField();
        txtDuracionEstimadaDias = new TextField();

        int row = 0;
        addFormField(grid, "ID Servicio:", txtIdServicio, row++);
        addFormField(grid, "Nombre:", txtNombre, row++);
        addFormField(grid, "Categoría:", cbCategoria, row++);
        addFormField(grid, "Precio Base:", txtPrecioBase, row++);
        addFormField(grid, "Duración (Días):", txtDuracionEstimadaDias, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarServicio());

        btnBox.getChildren().addAll(btnCancelar, btnGuardar);
        grid.add(btnBox, 0, row, 2, 1);

        Scene scene = new Scene(grid, 400, 300);
        formStage.setScene(scene);
    }

    private void addFormField(GridPane grid, String label, Control control, int row) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 13px;");
        control.setPrefWidth(220);
        if (control instanceof TextField || control instanceof ComboBox) {
            control.setStyle("-fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #e5e7eb; -fx-background-color: #ffffff;");
        }
        grid.add(lbl, 0, row);
        grid.add(control, 1, row);
    }

    private void mostrarDialogoFormulario(Servicio s) {
        if (s != null) {
            txtIdServicio.setEditable(false);
            txtIdServicio.setText(String.valueOf(s.getIdServicio()));
            txtNombre.setText(s.getNombre());
            cbCategoria.setValue(s.getCategoria());
            txtPrecioBase.setText(s.getPrecioBase() != null ? s.getPrecioBase().toString() : "");
            txtDuracionEstimadaDias.setText(String.valueOf(s.getDuracionEstimadaDias()));
        } else {
            txtIdServicio.setEditable(true);
            txtIdServicio.clear();
            txtNombre.clear();
            cbCategoria.getSelectionModel().selectFirst();
            txtPrecioBase.clear();
            txtDuracionEstimadaDias.clear();
        }
        if (formStage.getOwner() == null && this.getScene() != null) {
            formStage.initOwner(this.getScene().getWindow());
        }
        formStage.showAndWait();
    }

    private void cargarDatosTabla() {
        try {
            var servicios = servicioController.listarServicio();
            if (servicios != null) {
                setData(FXCollections.observableArrayList(servicios));
            }
        } catch (Exception e) {
            System.err.println("Error al cargar servicios: " + e.getMessage());
        }
    }

    private void guardarServicio() {
        if (txtNombre.getText().trim().isEmpty() || cbCategoria.getValue() == null) {
            new Alert(Alert.AlertType.WARNING, "Complete los campos obligatorios.").showAndWait();
            return;
        }

        Servicio s = new Servicio();
        if (!txtIdServicio.getText().trim().isEmpty()) {
            s.setIdServicio(Integer.parseInt(txtIdServicio.getText().trim()));
        }
        s.setNombre(txtNombre.getText().trim());
        s.setCategoria(cbCategoria.getValue());
        try {
            s.setPrecioBase(new BigDecimal(txtPrecioBase.getText().trim()));
        } catch(Exception e) { s.setPrecioBase(BigDecimal.ZERO); }
        
        try {
            s.setDuracionEstimadaDias(Integer.parseInt(txtDuracionEstimadaDias.getText().trim()));
        } catch (Exception e) { s.setDuracionEstimadaDias(0); }

        boolean exito;
        if (txtIdServicio.isEditable() || s.getIdServicio() == 0) {
            exito = servicioController.insertarServicio(s);
        } else {
            exito = servicioController.actualizarServicio(s);
        }

        if (exito) {
            formStage.close();
            cargarDatosTabla();
        } else {
            new Alert(Alert.AlertType.ERROR, "Error al guardar.").showAndWait();
        }
    }

    private void eliminarServicio(Servicio s) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar el servicio " + s.getNombre() + "?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                if (servicioController.eliminarServicio(s.getIdServicio())) {
                    cargarDatosTabla();
                } else {
                    new Alert(Alert.AlertType.ERROR, "No se pudo eliminar.").showAndWait();
                }
            }
        });
    }
}
