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
        addMoneyColumn("TARIFA HORA", "tarifaHora");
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
        UIValidationUtils.ejemplo(txtDocumento, "Ej.: 0912345678");
        UIValidationUtils.ejemplo(txtNombre, "Ej.: Diana");
        UIValidationUtils.ejemplo(txtApellido, "Ej.: Torres");
        UIValidationUtils.ejemplo(txtTelefono, "Ej.: 0987654321");
        UIValidationUtils.ejemplo(txtEmail, "Ej.: diseno@correo.com");
        UIValidationUtils.ejemplo(txtTarifaHora, "Ej.: 25");
        UIValidationUtils.limitarTexto(txtDocumento, 20);
        UIValidationUtils.limitarTexto(txtNombre, 50);
        UIValidationUtils.limitarTexto(txtApellido, 50);
        UIValidationUtils.telefono(txtTelefono);
        UIValidationUtils.limitarTexto(txtEmail, 100);
        UIValidationUtils.soloEnteros(txtTarifaHora, 7);

        int row = 0;
        addFormField(grid, "Documento *:", txtDocumento, row++);
        addFormField(grid, "Nombre *:", txtNombre, row++);
        addFormField(grid, "Apellido *:", txtApellido, row++);
        addFormField(grid, "Especialidad *:", cbEspecialidad, row++);
        addFormField(grid, "Teléfono:", txtTelefono, row++);
        addFormField(grid, "Email:", txtEmail, row++);
        addFormField(grid, "Fecha Ingreso *:", dpFechaIngreso, row++);
        addFormField(grid, "Tarifa Hora *:", txtTarifaHora, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarDisenadora());
        UIValidationUtils.desactivarSiIncompleto(btnGuardar, txtDocumento.textProperty(), txtNombre.textProperty(),
                txtApellido.textProperty(), cbEspecialidad.valueProperty(), dpFechaIngreso.valueProperty(), txtTarifaHora.textProperty());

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
        if (!UIValidationUtils.identificadorValido(txtDocumento.getText().trim(), 5, 20)) {
            UIValidationUtils.advertencia("El documento debe tener de 5 a 20 letras, números, guiones o guiones bajos."); return;
        }
        if (!UIValidationUtils.nombreValido(txtNombre.getText().trim())
                || !UIValidationUtils.nombreValido(txtApellido.getText().trim())) {
            UIValidationUtils.advertencia("Nombre y apellido solo pueden contener letras."); return;
        }
        if (!UIValidationUtils.telefonoValido(txtTelefono.getText().trim())) {
            UIValidationUtils.advertencia("El teléfono debe contener entre 7 y 15 dígitos."); return;
        }
        if (!UIValidationUtils.emailValido(txtEmail.getText().trim())) {
            UIValidationUtils.advertencia("Ingrese un correo electrónico válido."); return;
        }
        Integer tarifa = UIValidationUtils.enteroEnRango(txtTarifaHora.getText(), 1, 9_999_999);
        if (tarifa == null) { UIValidationUtils.advertencia("La tarifa por hora debe ser mayor que cero."); return; }
        if (dpFechaIngreso.getValue().isAfter(LocalDate.now())) {
            UIValidationUtils.advertencia("La fecha de ingreso no puede estar en el futuro."); return;
        }

        Disenadora d = new Disenadora();
        d.setDocumento(txtDocumento.getText().trim());
        d.setNombre(txtNombre.getText().trim());
        d.setApellido(txtApellido.getText().trim());
        d.setEspecialidad(cbEspecialidad.getValue());
        d.setTelefono(txtTelefono.getText().trim());
        d.setEmail(txtEmail.getText().trim());
        d.setFechaIngreso(dpFechaIngreso.getValue());
        d.setTarifaHora(tarifa);

        boolean exito;
        if (txtDocumento.isEditable()) {
            exito = disenadoraController.insertarDisenadora(d);
        } else {
            exito = disenadoraController.actualizarDisenadora(d);
        }

        if (exito) {
            formStage.close();
            cargarDatosTabla();
            UIValidationUtils.exito("Diseñadora guardada correctamente.");
        } else {
            UIValidationUtils.error("No se pudo guardar la diseñadora. Verifique que el documento no esté duplicado.");
        }
    }

    private void eliminarDisenadora(Disenadora d) {
        if (!UIValidationUtils.confirmarEliminacion("a la diseñadora " + d.getNombre())) return;
        if (disenadoraController.eliminarDisenadora(d.getDocumento())) {
            cargarDatosTabla();
            UIValidationUtils.exito("Diseñadora eliminada correctamente.");
        } else {
            UIValidationUtils.error("No se pudo eliminar porque puede tener proyectos asignados.");
        }
    }
}
