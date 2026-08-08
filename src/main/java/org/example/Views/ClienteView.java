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
import org.example.Model.Entity.TipoCliente;

import java.time.LocalDate;

public class ClienteView extends GenericCrudView<Cliente> {

    private final ClienteController clienteController;

    private TextField txtDocumento;
    private ComboBox<String> cbTipoDocumento;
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
        cbTipoDocumento = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.TIPOS_DOCUMENTO));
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

        cbProvincia = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.getProvincias()));
        cbCiudad = new ComboBox<>();
        
        cbProvincia.setOnAction(e -> {
            String provincia = cbProvincia.getValue();
            cbCiudad.getItems().clear();
            if (provincia != null) {
                cbCiudad.getItems().addAll(OpcionesFormulario.getCiudadesPorProvincia(provincia));
            }
        });
        cbProvincia.getSelectionModel().selectFirst();

        int row = 0;
        addFormField(grid, "Nº Documento *:", txtDocumento, row++);
        addFormField(grid, "Tipo Doc. *:", cbTipoDocumento, row++);
        addFormField(grid, "Nombre *:", txtNombre, row++);
        addFormField(grid, "Apellido *:", txtApellido, row++);
        addFormField(grid, "Tipo Cliente *:", cbTipoCliente, row++);
        addFormField(grid, "Teléfono:", txtTelefono, row++);
        addFormField(grid, "Email:", txtEmail, row++);
        addFormField(grid, "Provincia *:", cbProvincia, row++);
        addFormField(grid, "Ciudad *:", cbCiudad, row++);
        addFormField(grid, "Dirección:", txtDireccion, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(20, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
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
        for (String prov : OpcionesFormulario.getProvincias()) {
            for (String c : OpcionesFormulario.getCiudadesPorProvincia(prov)) {
                if (c.equalsIgnoreCase(ciudad)) {
                    cbProvincia.setValue(prov);
                    cbCiudad.setValue(c);
                    return;
                }
            }
        }
    }

    private void cargarDatosTabla() {
        try {
            var clientes = clienteController.obtenerClientes();
            if (clientes != null) {
                setData(FXCollections.observableArrayList(clientes));
            }
        } catch (Exception e) {
            System.err.println("Error al cargar clientes: " + e.getMessage());
        }
    }

    private void guardarCliente() {
        String errorValidacion = validarFormulario();
        if (errorValidacion != null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos no válidos", errorValidacion);
            return;
        }

        String documento = txtDocumento.getText().trim();
        if (clienteEnEdicion == null && documentoYaRegistrado(documento)) {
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
            formStage.close();
            cargarDatosTabla();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Operación exitosa",
                    clienteEnEdicion == null ? "Cliente creado correctamente." : "Cliente actualizado correctamente.");
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo guardar",
                    "La base de datos rechazó la operación. Revise que los datos sean válidos y que la conexión esté activa.");
        }
    }

    private void aplicarRestriccionesDeEntrada() {
        txtDocumento.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("[A-Za-z0-9-]{0,20}") ? change : null));
        txtTelefono.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d{0,15}") ? change : null));
        txtNombre.setTextFormatter(limitarLongitud(50));
        txtApellido.setTextFormatter(limitarLongitud(50));
        txtEmail.setTextFormatter(limitarLongitud(100));
        txtDireccion.setTextFormatter(limitarLongitud(100));
    }

    private TextFormatter<String> limitarLongitud(int maximo) {
        return new TextFormatter<>(change ->
                change.getControlNewText().length() <= maximo ? change : null);
    }

    private String validarFormulario() {
        String documento = txtDocumento.getText().trim();
        String tipoDocumento = cbTipoDocumento.getValue();
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String email = txtEmail.getText().trim();

        if (documento.isEmpty() || tipoDocumento == null || nombre.isEmpty()
                || apellido.isEmpty() || cbTipoCliente.getValue() == null) {
            return "Complete Documento, Tipo de documento, Nombre, Apellido y Tipo de cliente.";
        }

        if ("CÉDULA".equals(tipoDocumento) && !documento.matches("\\d{10}")) {
            return "La cédula debe contener exactamente 10 dígitos.";
        }
        if ("RUC".equals(tipoDocumento) && !documento.matches("\\d{13}")) {
            return "El RUC debe contener exactamente 13 dígitos.";
        }
        if ("PASAPORTE".equals(tipoDocumento) && !documento.matches("[A-Za-z0-9-]{5,20}")) {
            return "El pasaporte debe contener entre 5 y 20 letras, números o guiones.";
        }
        if (!nombre.matches("[\\p{L} .'-]+") || !apellido.matches("[\\p{L} .'-]+")) {
            return "El nombre y el apellido solo pueden contener letras, espacios, puntos, apóstrofes o guiones.";
        }
        if (!telefono.isEmpty() && !telefono.matches("\\d{7,15}")) {
            return "El teléfono debe contener entre 7 y 15 dígitos.";
        }
        if (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            return "Ingrese un correo electrónico válido, por ejemplo: nombre@correo.com.";
        }
        if (cbCiudad.getValue() == null || cbCiudad.getValue().isBlank()) {
            return "Seleccione una provincia y una ciudad.";
        }
        return null;
    }

    private boolean documentoYaRegistrado(String documento) {
        var clientes = clienteController.obtenerClientes();
        return clientes != null && clientes.stream()
                .anyMatch(cliente -> documento.equalsIgnoreCase(cliente.getDocumento()));
    }

    private void cargarCiudadesDeProvinciaSeleccionada() {
        String provincia = cbProvincia.getValue();
        cbCiudad.getItems().clear();
        if (provincia != null) {
            cbCiudad.getItems().addAll(OpcionesFormulario.getCiudadesPorProvincia(provincia));
            cbCiudad.getSelectionModel().selectFirst();
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo, mensaje, ButtonType.OK);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void eliminarCliente(Cliente cliente) {
        if (!UIValidationUtils.confirmarEliminacion(
                "al cliente " + cliente.getNombre() + " (documento " + cliente.getDocumento() + ")")) return;
        if (clienteController.eliminarCliente(cliente.getDocumento())) {
            cargarDatosTabla();
            UIValidationUtils.exito("Cliente eliminado correctamente.");
        } else {
            UIValidationUtils.error("No se pudo eliminar el cliente. Puede tener propiedades relacionadas.");
        }
    }
}
