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
import org.example.Model.DAO.BusquedaDAO;
import org.example.Model.DAO.DisenadoraDAO;
import org.example.Model.Entity.Disenadora;
import org.example.Model.Entity.enums.EspecialidadDisenadora;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class DisenadoraView extends GenericCrudView<Disenadora> {

    private final DisenadoraController disenadoraController;
    private final BusquedaDAO busquedaDAO = new BusquedaDAO();

    private TextField txtDocumento;
    private TextField txtNombre;
    private TextField txtApellido;
    private ComboBox<EspecialidadDisenadora> cbEspecialidad;
    private TextField txtTelefono;
    private TextField txtEmail;
    private DatePicker dpFechaIngreso;
    private TextField txtTarifaHora;

    private Stage formStage;

    public DisenadoraView() {
        super("Gestión de Diseñadoras", "Administra el equipo de diseñadoras de interiores");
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
        addColumn("TARIFA/HORA", "tarifaHora");
    }

    private void setupActions() {
        setActions(
            () -> mostrarDialogoFormulario(null),
            d -> mostrarDialogoFormulario(d),
            d -> eliminarDisenadora(d)
        );
    }

    @Override
    protected List<Disenadora> buscarEnBaseDeDatos(String termino) {
        return busquedaDAO.buscarDisenadoras(termino);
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
        cbEspecialidad = new ComboBox<>(FXCollections.observableArrayList(EspecialidadDisenadora.values()));
        txtTelefono = new TextField();
        txtEmail = new TextField();
        dpFechaIngreso = new DatePicker(LocalDate.now());
        txtTarifaHora = new TextField();

        UIValidationUtils.ejemplo(txtDocumento, "Ej.: 1712345678");
        UIValidationUtils.ejemplo(txtNombre, "Ej.: Ana María");
        UIValidationUtils.ejemplo(txtApellido, "Ej.: Morales");
        UIValidationUtils.ejemplo(txtTelefono, "Ej.: 0991234567");
        UIValidationUtils.ejemplo(txtEmail, "Ej.: ana.morales@homestaging.com");
        UIValidationUtils.ejemplo(txtTarifaHora, "Ej.: 45");
        UIValidationUtils.soloEnteros(txtDocumento, 13);
        UIValidationUtils.soloLetras(txtNombre, 50);
        UIValidationUtils.soloLetras(txtApellido, 50);
        UIValidationUtils.telefono(txtTelefono);
        UIValidationUtils.limitarTexto(txtEmail, 100);
        UIValidationUtils.soloEnteros(txtTarifaHora, 7);

        int row = 0;
        addFormField(grid, "Número Documento *:", txtDocumento, row++);
        addFormField(grid, "Nombre *:", txtNombre, row++);
        addFormField(grid, "Apellido *:", txtApellido, row++);
        addFormField(grid, "Especialidad *:", cbEspecialidad, row++);
        addFormField(grid, "Teléfono *:", txtTelefono, row++);
        addFormField(grid, "Correo Electrónico *:", txtEmail, row++);
        addFormField(grid, "Fecha Ingreso *:", dpFechaIngreso, row++);
        addFormField(grid, "Tarifa por Hora ($) *:", txtTarifaHora, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarDisenadora());
        UIValidationUtils.desactivarSiInvalido(btnGuardar, () ->
                        UIValidationUtils.documentoNumericoValido(txtDocumento.getText(), 6, 13)
                        && UIValidationUtils.textoValido(txtNombre.getText(), 2, 50)
                        && UIValidationUtils.nombreValido(txtNombre.getText())
                        && UIValidationUtils.textoValido(txtApellido.getText(), 2, 50)
                        && UIValidationUtils.nombreValido(txtApellido.getText())
                        && UIValidationUtils.telefonoValido(txtTelefono.getText()) && !txtTelefono.getText().isBlank()
                        && UIValidationUtils.emailValido(txtEmail.getText()) && !txtEmail.getText().isBlank()
                        && dpFechaIngreso.getValue() != null && !dpFechaIngreso.getValue().isAfter(LocalDate.now())
                        && UIValidationUtils.enteroEnRango(txtTarifaHora.getText(), 1, 9_999_999) != null
                        && cbEspecialidad.getValue() != null,
                txtDocumento.textProperty(), txtNombre.textProperty(),
                txtApellido.textProperty(), cbEspecialidad.valueProperty(), txtTelefono.textProperty(),
                txtEmail.textProperty(), dpFechaIngreso.valueProperty(), txtTarifaHora.textProperty());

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
        if (!UIValidationUtils.documentoNumericoValido(txtDocumento.getText().trim(), 6, 13)) {
            UIValidationUtils.advertencia("El documento debe contener entre 6 y 13 dígitos."); return;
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
