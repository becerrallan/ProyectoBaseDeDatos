package org.example.Views;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.Controller.DisenadoraController;
import org.example.Model.DAO.DisenadoraDAO;
import org.example.Model.Entity.Disenadora;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DisenadoraView extends GenericCrudView<Disenadora> {

    private final DisenadoraController disenadoraController;

    private TextField txtDocumento;
    private TextField txtNombre;
    private TextField txtApellido;
    private ComboBox<String> cbEspecialidad;
    private TextField txtTelefono;
    private TextField txtEmail;
    private DatePicker dpFechaIngreso;
    private TextField txtTarifaHora;

    private Stage formStage;

    public DisenadoraView() {
        super("Gestión de Diseñadoras", "Ver, buscar y administrar registros");
        this.disenadoraController = new DisenadoraController(new DisenadoraDAO());

        setupColumns();
        setupActions();
        crearDialogoFormulario();
        cargarDatosTabla();
    }

    private void setupColumns() {
        addColumn("DOCUMENTO", "documento");
        addColumn("NOMBRE", "nombre");
        addColumn("APELLIDO", "apellido");
        addColumn("ESPECIALIDAD", "especialidad");
        addColumn("TELÉFONO", "telefono");
        addColumn("TARIFA HORA", "tarifaHora");
    }

    private void setupActions() {
        setActions(
            () -> mostrarDialogoFormulario(null),
            d -> mostrarDialogoFormulario(d),
            d -> eliminarDisenadora(d)
        );
    }

    @Override
    protected boolean matchItem(Disenadora item, String lowerCaseFilter) {
        if (item.getDocumento().toLowerCase().contains(lowerCaseFilter)) return true;
        if (item.getNombre().toLowerCase().contains(lowerCaseFilter)) return true;
        if (item.getApellido().toLowerCase().contains(lowerCaseFilter)) return true;
        if (item.getEspecialidad().toLowerCase().contains(lowerCaseFilter)) return true;
        return false;
    }

    private void crearDialogoFormulario() {
        formStage = new Stage();
        formStage.initModality(Modality.APPLICATION_MODAL);
        formStage.setTitle("Formulario de Diseñadora");
        formStage.setResizable(false);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(12);
        grid.setHgap(10);
        grid.setStyle("-fx-background-color: #ffffff;");

        txtDocumento = new TextField();
        txtNombre = new TextField();
        txtApellido = new TextField();
        cbEspecialidad = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.ESPECIALIDADES_DISENADORA));
        txtTelefono = new TextField();
        txtEmail = new TextField();
        dpFechaIngreso = new DatePicker();
        txtTarifaHora = new TextField();

        int row = 0;
        addFormField(grid, "Documento:", txtDocumento, row++);
        addFormField(grid, "Nombre:", txtNombre, row++);
        addFormField(grid, "Apellido:", txtApellido, row++);
        addFormField(grid, "Especialidad:", cbEspecialidad, row++);
        addFormField(grid, "Teléfono:", txtTelefono, row++);
        addFormField(grid, "Email:", txtEmail, row++);
        addFormField(grid, "Fecha Ingreso:", dpFechaIngreso, row++);
        addFormField(grid, "Tarifa Hora:", txtTarifaHora, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarDisenadora());

        btnBox.getChildren().addAll(btnCancelar, btnGuardar);
        grid.add(btnBox, 0, row, 2, 1);

        Scene scene = new Scene(grid, 400, 420);
        formStage.setScene(scene);
    }

    private void addFormField(GridPane grid, String label, Control control, int row) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 13px;");
        control.setPrefWidth(220);
        if (control instanceof TextField || control instanceof ComboBox || control instanceof DatePicker) {
            control.setStyle("-fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #e5e7eb; -fx-background-color: #ffffff;");
        }
        grid.add(lbl, 0, row);
        grid.add(control, 1, row);
    }

    private void mostrarDialogoFormulario(Disenadora d) {
        if (d != null) {
            txtDocumento.setEditable(false);
            txtDocumento.setText(d.getDocumento());
            txtNombre.setText(d.getNombre());
            txtApellido.setText(d.getApellido());
            cbEspecialidad.setValue(d.getEspecialidad());
            txtTelefono.setText(d.getTelefono());
            txtEmail.setText(d.getEmail());
            dpFechaIngreso.setValue(d.getFechaIngreso());
            txtTarifaHora.setText(String.valueOf(d.getTarifaHora()));
        } else {
            txtDocumento.setEditable(true);
            txtDocumento.clear();
            txtNombre.clear();
            txtApellido.clear();
            cbEspecialidad.getSelectionModel().selectFirst();
            txtTelefono.clear();
            txtEmail.clear();
            dpFechaIngreso.setValue(LocalDate.now());
            txtTarifaHora.clear();
        }
        if (formStage.getOwner() == null && this.getScene() != null) {
            formStage.initOwner(this.getScene().getWindow());
        }
        formStage.showAndWait();
    }

    private void cargarDatosTabla() {
        try {
            var disenadoras = disenadoraController.listarDisenadoras();
            if (disenadoras != null) {
                setData(FXCollections.observableArrayList(disenadoras));
            }
        } catch (Exception e) {
            System.err.println("Error al cargar diseñadoras: " + e.getMessage());
        }
    }

    private void guardarDisenadora() {
        if (txtDocumento.getText().trim().isEmpty() || txtNombre.getText().trim().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Complete los campos obligatorios."). showAndWait();
            return;
        }

        Disenadora d = new Disenadora();
        d.setDocumento(txtDocumento.getText().trim());
        d.setNombre(txtNombre.getText().trim());
        d.setApellido(txtApellido.getText().trim());
        d.setEspecialidad(cbEspecialidad.getValue());
        d.setTelefono(txtTelefono.getText().trim());
        d.setEmail(txtEmail.getText().trim());
        d.setFechaIngreso(dpFechaIngreso.getValue());
        try {
            d.setTarifaHora(Integer.parseInt(txtTarifaHora.getText().trim()));
        } catch(Exception e) { d.setTarifaHora(0); }

        boolean exito;
        if (txtDocumento.isEditable()) {
            exito = disenadoraController.insertarDisenadora(d);
        } else {
            exito = disenadoraController.actualizarDisenadora(d);
        }

        if (exito) {
            formStage.close();
            cargarDatosTabla();
        } else {
            new Alert(Alert.AlertType.ERROR, "Error al guardar.").showAndWait();
        }
    }

    private void eliminarDisenadora(Disenadora d) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar la diseñadora " + d.getNombre() + "?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                if (disenadoraController.eliminarDisenadora(d.getDocumento())) {
                    cargarDatosTabla();
                } else {
                    new Alert(Alert.AlertType.ERROR, "No se pudo eliminar.").showAndWait();
                }
            }
        });
    }
}
