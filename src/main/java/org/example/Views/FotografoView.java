package org.example.Views;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.Controller.FotografoController;
import org.example.Model.DAO.FotografoDAO;
import org.example.Model.Entity.Fotografo;

import java.math.BigDecimal;

public class FotografoView extends GenericCrudView<Fotografo> {

    private final FotografoController fotografoController;

    private TextField txtDocumento;
    private TextField txtNombre;
    private TextField txtTelefono;
    private TextField txtEmail;
    private TextField txtTarifaSesion;
    private TextField txtPortafolioUrl;

    private Stage formStage;

    public FotografoView() {
        super("Gestión de Fotógrafos", "Ver, buscar y administrar registros");
        this.fotografoController = new FotografoController(new FotografoDAO());

        setupColumns();
        setupActions();
        crearDialogoFormulario();
        cargarDatosTabla();
    }

    private void setupColumns() {
        addColumn("DOCUMENTO", "documento");
        addColumn("NOMBRE", "nombre");
        addColumn("TELÉFONO", "telefono");
        addColumn("EMAIL", "email");
        addColumn("TARIFA SESIÓN", "tarifaSesion");
        addColumn("PORTAFOLIO", "portafolioUrl");
    }

    private void setupActions() {
        setActions(
            () -> mostrarDialogoFormulario(null),
            f -> mostrarDialogoFormulario(f),
            f -> eliminarFotografo(f)
        );
    }

    @Override
    protected boolean matchItem(Fotografo item, String lowerCaseFilter) {
        if (item.getDocumento().toLowerCase().contains(lowerCaseFilter)) return true;
        if (item.getNombre().toLowerCase().contains(lowerCaseFilter)) return true;
        if (item.getEmail().toLowerCase().contains(lowerCaseFilter)) return true;
        return false;
    }

    private void crearDialogoFormulario() {
        formStage = new Stage();
        formStage.initModality(Modality.APPLICATION_MODAL);
        formStage.setTitle("Formulario de Fotógrafo");
        formStage.setResizable(false);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(12);
        grid.setHgap(10);
        grid.setStyle("-fx-background-color: #ffffff;");

        txtDocumento = new TextField();
        txtNombre = new TextField();
        txtTelefono = new TextField();
        txtEmail = new TextField();
        txtTarifaSesion = new TextField();
        txtPortafolioUrl = new TextField();

        int row = 0;
        addFormField(grid, "Documento:", txtDocumento, row++);
        addFormField(grid, "Nombre:", txtNombre, row++);
        addFormField(grid, "Teléfono:", txtTelefono, row++);
        addFormField(grid, "Email:", txtEmail, row++);
        addFormField(grid, "Tarifa Sesión:", txtTarifaSesion, row++);
        addFormField(grid, "Portafolio URL:", txtPortafolioUrl, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarFotografo());

        btnBox.getChildren().addAll(btnCancelar, btnGuardar);
        grid.add(btnBox, 0, row, 2, 1);

        Scene scene = new Scene(grid, 400, 320);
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

    private void mostrarDialogoFormulario(Fotografo f) {
        if (f != null) {
            txtDocumento.setEditable(false);
            txtDocumento.setText(f.getDocumento());
            txtNombre.setText(f.getNombre());
            txtTelefono.setText(f.getTelefono());
            txtEmail.setText(f.getEmail());
            txtTarifaSesion.setText(f.getTarifaSesion() != null ? f.getTarifaSesion().toString() : "");
            txtPortafolioUrl.setText(f.getPortafolioUrl());
        } else {
            txtDocumento.setEditable(true);
            txtDocumento.clear();
            txtNombre.clear();
            txtTelefono.clear();
            txtEmail.clear();
            txtTarifaSesion.clear();
            txtPortafolioUrl.clear();
        }
        if (formStage.getOwner() == null && this.getScene() != null) {
            formStage.initOwner(this.getScene().getWindow());
        }
        formStage.showAndWait();
    }

    private void cargarDatosTabla() {
        try {
            var fotografos = fotografoController.listarFotografos();
            if (fotografos != null) {
                setData(FXCollections.observableArrayList(fotografos));
            }
        } catch (Exception e) {
            System.err.println("Error al cargar fotógrafos: " + e.getMessage());
        }
    }

    private void guardarFotografo() {
        if (txtDocumento.getText().trim().isEmpty() || txtNombre.getText().trim().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Complete los campos obligatorios.").showAndWait();
            return;
        }

        Fotografo f = new Fotografo();
        f.setDocumento(txtDocumento.getText().trim());
        f.setNombre(txtNombre.getText().trim());
        f.setTelefono(txtTelefono.getText().trim());
        f.setEmail(txtEmail.getText().trim());
        try {
            f.setTarifaSesion(new BigDecimal(txtTarifaSesion.getText().trim()));
        } catch(Exception e) { f.setTarifaSesion(BigDecimal.ZERO); }
        f.setPortafolioUrl(txtPortafolioUrl.getText().trim());

        boolean exito;
        if (txtDocumento.isEditable()) {
            exito = fotografoController.insertarFotografo(f);
        } else {
            exito = fotografoController.actualizarFotografo(f);
        }

        if (exito) {
            formStage.close();
            cargarDatosTabla();
        } else {
            new Alert(Alert.AlertType.ERROR, "Error al guardar.").showAndWait();
        }
    }

    private void eliminarFotografo(Fotografo f) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar el fotógrafo " + f.getNombre() + "?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                if (fotografoController.eliminarFotografo(f.getDocumento())) {
                    cargarDatosTabla();
                } else {
                    new Alert(Alert.AlertType.ERROR, "No se pudo eliminar.").showAndWait();
                }
            }
        });
    }
}
