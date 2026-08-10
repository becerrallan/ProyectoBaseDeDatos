package org.example.Views;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.Controller.ClienteController;
import org.example.Model.DAO.ClienteDAO;
import org.example.Model.Entity.Cliente;
import org.example.Model.Entity.enums.TipoCliente;
import org.example.Model.Entity.enums.TipoDocumento;

import java.time.LocalDate;

public class ClienteView extends GenericCrudView<Cliente> {

    private final ClienteController clienteController;

    private TextField txtDocumento;
    private ComboBox<TipoDocumento> cbTipoDocumento;
    private TextField txtNombre;
    private TextField txtApellido;
    private ComboBox<TipoCliente> cbTipoCliente;
    private TextField txtTelefono;
    private TextField txtEmail;
    private ComboBox<String> cbProvincia;
    private ComboBox<String> cbCiudad;
    private TextField txtDireccion;

    private Stage formStage;
    private Cliente clienteEnEdicion;

    public ClienteView() {
        super("Gestión de Clientes", "Ver, buscar y administrar registros");
        this.clienteController = new ClienteController(new ClienteDAO());

        setupColumns();
        setupActions();
        crearDialogoFormulario();
        cargarDatosTabla();
    }

    private void setupColumns() {
        addColumn("DOCUMENTO", "documento");
        addColumn("NOMBRE", "nombre");
        addColumn("APELLIDO", "apellido");
        addColumn("TIPO CLIENTE", "tipoCliente");
        addColumn("TELÉFONO", "telefono");
    }

    private void setupActions() {
        setActions(
            () -> mostrarDialogoFormulario(null),
            cliente -> mostrarDialogoFormulario(cliente),
            cliente -> eliminarCliente(cliente)
        );
    }

    @Override
    protected boolean matchItem(Cliente item, String lowerCaseFilter) {
        if (item.getDocumento().toLowerCase().contains(lowerCaseFilter)) return true;
        if (item.getNombre().toLowerCase().contains(lowerCaseFilter)) return true;
        if (item.getApellido().toLowerCase().contains(lowerCaseFilter)) return true;
        return false;
    }

    private void crearDialogoFormulario() {
        formStage = new Stage();
        formStage.initModality(Modality.APPLICATION_MODAL);
        formStage.setTitle("Formulario de Cliente");
        formStage.setResizable(false);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(15);
        grid.setHgap(10);
        grid.setStyle("-fx-background-color: #ffffff;");

        txtDocumento = new TextField();
        cbTipoDocumento = new ComboBox<>(FXCollections.observableArrayList(TipoDocumento.values()));
        txtNombre = new TextField();
        txtApellido = new TextField();
        cbTipoCliente = new ComboBox<>(FXCollections.observableArrayList(TipoCliente.values()));
        txtTelefono = new TextField();
        txtEmail = new TextField();
        txtDireccion = new TextField();

        aplicarRestriccionesDeEntrada();
        UIValidationUtils.ejemplo(txtDocumento, "Ej.: 0912345678");
        UIValidationUtils.ejemplo(txtNombre, "Ej.: María");
        UIValidationUtils.ejemplo(txtApellido, "Ej.: López");
        UIValidationUtils.ejemplo(txtTelefono, "Ej.: 0987654321");
        UIValidationUtils.ejemplo(txtEmail, "Ej.: nombre@correo.com");
        UIValidationUtils.ejemplo(txtDireccion, "Ej.: Av. Principal 123");

        cbProvincia = new ComboBox<>(FXCollections.observableArrayList(UbicacionEcuador.getProvincias()));
        cbCiudad = new ComboBox<>();

        cbProvincia.setOnAction(e -> cargarCiudadesDeProvinciaSeleccionada());

        int row = 0;
        addFormField(grid, "Número de Documento *:", txtDocumento, row++);
        addFormField(grid, "Tipo de Documento *:", cbTipoDocumento, row++);
        addFormField(grid, "Nombre *:", txtNombre, row++);
        addFormField(grid, "Apellido *:", txtApellido, row++);
        addFormField(grid, "Tipo de Cliente *:", cbTipoCliente, row++);
        addFormField(grid, "Teléfono:", txtTelefono, row++);
        addFormField(grid, "Correo Electrónico:", txtEmail, row++);
        addFormField(grid, "Provincia *:", cbProvincia, row++);
        addFormField(grid, "Ciudad *:", cbCiudad, row++);
        addFormField(grid, "Dirección:", txtDireccion, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());

        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarCliente());
        UIValidationUtils.desactivarSiIncompleto(btnGuardar,
                txtDocumento.textProperty(), cbTipoDocumento.valueProperty(), txtNombre.textProperty(),
                txtApellido.textProperty(), cbTipoCliente.valueProperty(), cbProvincia.valueProperty(), cbCiudad.valueProperty());

        btnBox.getChildren().addAll(btnCancelar, btnGuardar);
        grid.add(btnBox, 0, row, 2, 1);

        Scene scene = new Scene(grid, 400, 550);
        formStage.setScene(scene);
    }

    private void addFormField(GridPane grid, String label, Control control, int row) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 13px;");
        control.setPrefWidth(250);
        if (control instanceof TextField || control instanceof ComboBox) {
            control.setStyle("-fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #e5e7eb; -fx-background-color: #ffffff;");
        }
        grid.add(lbl, 0, row);
        grid.add(control, 1, row);
    }

    private void mostrarDialogoFormulario(Cliente cliente) {
        clienteEnEdicion = cliente;
        if (cliente != null) {
            txtDocumento.setEditable(false);
            txtDocumento.setText(cliente.getDocumento());
            cbTipoDocumento.setValue(cliente.getTipoDocumento());
            txtNombre.setText(cliente.getNombre());
            txtApellido.setText(cliente.getApellido());
            cbTipoCliente.setValue(cliente.getTipoCliente());
            txtTelefono.setText(cliente.getTelefono());
            txtEmail.setText(cliente.getEmail());
            seleccionarCiudadEnCascada(cliente.getCiudad());
            txtDireccion.setText(cliente.getDireccion());
        } else {
            txtDocumento.setEditable(true);
            txtDocumento.clear();
            cbTipoDocumento.getSelectionModel().selectFirst();
            txtNombre.clear();
            txtApellido.clear();
            cbTipoCliente.getSelectionModel().selectFirst();
            txtTelefono.clear();
            txtEmail.clear();
            cbProvincia.getSelectionModel().selectFirst();
            cargarCiudadesDeProvinciaSeleccionada();
            txtDireccion.clear();
        }
        if (formStage.getOwner() == null && this.getScene() != null) {
            formStage.initOwner(this.getScene().getWindow());
        }
        formStage.showAndWait();
    }

    private void seleccionarCiudadEnCascada(String ciudad) {
        if (ciudad == null || ciudad.isEmpty()) return;
        for (String prov : UbicacionEcuador.getProvincias()) {
            for (String c : UbicacionEcuador.getCiudadesPorProvincia(prov)) {
                if (c.equalsIgnoreCase(ciudad)) {
                    cbProvincia.setValue(prov);
                    cbCiudad.setValue(c);
                    return;
                }
            }
        }
    }

    private void cargarDatosTabla() {
        setData(FXCollections.observableArrayList(clienteController.obtenerClientes()));
    }

    private void cargarCiudadesDeProvinciaSeleccionada() {
        String provSeleccionada = cbProvincia.getValue();
        if (provSeleccionada != null) {
            String[] ciudades = UbicacionEcuador.getCiudadesPorProvincia(provSeleccionada);
            cbCiudad.setItems(FXCollections.observableArrayList(ciudades));
            if (ciudades.length > 0) {
                cbCiudad.getSelectionModel().selectFirst();
            }
        } else {
            cbCiudad.getItems().clear();
        }
    }

    private void guardarCliente() {
        String documento = txtDocumento.getText().trim();
        String email = txtEmail.getText().trim();
        String telefono = txtTelefono.getText().trim();

        if (documento.length() < 5) {
            mostrarAlerta(Alert.AlertType.WARNING, "Documento inválido",
                    "El número de documento debe tener al menos 5 caracteres.");
            return;
        }

        if (!email.isEmpty() && !UIValidationUtils.emailValido(email)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Correo electrónico inválido",
                    "Ingrese un correo válido como usuario@dominio.com.");
            return;
        }

        if (!telefono.isEmpty() && !UIValidationUtils.telefonoValido(telefono)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Teléfono inválido",
                    "El teléfono debe contener entre 7 y 15 dígitos numéricos.");
            return;
        }

        boolean docExiste = clienteController.obtenerClientes().stream().anyMatch(c -> c.getDocumento().equals(documento));
        if (clienteEnEdicion == null && docExiste) {
            mostrarAlerta(Alert.AlertType.WARNING, "Documento duplicado",
                    "Ya existe un cliente registrado con el documento " + documento + ".");
            return;
        }

        Cliente cliente = new Cliente(
                documento,
                cbTipoDocumento.getValue(),
                txtNombre.getText().trim(),
                txtApellido.getText().trim(),
                cbTipoCliente.getValue(),
                txtTelefono.getText().trim(),
                txtEmail.getText().trim(),
                cbCiudad.getValue() != null ? cbCiudad.getValue() : "",
                txtDireccion.getText().trim(),
                clienteEnEdicion != null && clienteEnEdicion.getFecha() != null
                        ? clienteEnEdicion.getFecha()
                        : LocalDate.now()
        );

        boolean exito;
        if (clienteEnEdicion == null) {
            exito = clienteController.crearCliente(cliente);
        } else {
            exito = clienteController.modificarCliente(cliente);
        }
        if (exito) {
            cargarDatosTabla();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Operación exitosa",
                    clienteEnEdicion == null ? "Cliente creado correctamente." : "Cliente actualizado correctamente.");
            formStage.close();
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo guardar",
                    "La base de datos rechazó la operación. Revise que los datos sean válidos y que la conexión esté activa.");
        }
    }

    private void aplicarRestriccionesDeEntrada() {
        txtDocumento.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("[A-Za-z0-9-]{0,20}") ? change : null));
        txtTelefono.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("[0-9+ -]{0,15}") ? change : null));
        txtNombre.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= 50 ? change : null));
        txtApellido.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= 50 ? change : null));
        txtEmail.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= 100 ? change : null));
        txtDireccion.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= 100 ? change : null));
    }

    private void eliminarCliente(Cliente cliente) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Está seguro de eliminar al cliente " + cliente.getNombre() + " " + cliente.getApellido() + "?");
        if (this.getScene() != null) {
            confirm.initOwner(this.getScene().getWindow());
        }

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (clienteController.eliminarCliente(cliente.getDocumento())) {
                    cargarDatosTabla();
                    mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", "El cliente fue eliminado correctamente.");
                } else {
                    mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo eliminar el cliente. Verifique que no tenga propiedades registradas.");
                }
            }
        });
    }

    private void mostrarAlerta(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        if (formStage != null && formStage.isShowing()) {
            alert.initOwner(formStage);
        } else if (this.getScene() != null) {
            alert.initOwner(this.getScene().getWindow());
        }
        alert.showAndWait();
    }
}
