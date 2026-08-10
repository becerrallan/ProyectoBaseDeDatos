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
import org.example.Model.DAO.BusquedaDAO;
import org.example.Model.DAO.ClienteDAO;
import org.example.Model.Entity.Cliente;
import org.example.Model.Entity.enums.TipoCliente;
import org.example.Model.Entity.enums.TipoDocumento;

import java.time.LocalDate;
import java.util.List;

public class ClienteView extends GenericCrudView<Cliente> {

    private final ClienteController clienteController;
    private final BusquedaDAO busquedaDAO = new BusquedaDAO();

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
    private Button btnGuardar;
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
    protected List<Cliente> buscarEnBaseDeDatos(String termino) {
        return busquedaDAO.buscarClientes(termino);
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
        cbTipoDocumento.setOnAction(e -> actualizarAyudaDocumento());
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

        btnGuardar = new Button("Guardar cliente");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarCliente());
        UIValidationUtils.desactivarSiInvalido(btnGuardar, this::formularioClienteValido,
                txtDocumento.textProperty(), cbTipoDocumento.valueProperty(), txtNombre.textProperty(),
                txtApellido.textProperty(), cbTipoCliente.valueProperty(), txtTelefono.textProperty(),
                txtEmail.textProperty(), cbProvincia.valueProperty(), cbCiudad.valueProperty());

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
        boolean editando = cliente != null;
        formStage.setTitle(editando ? "Editar cliente" : "Nuevo cliente");
        btnGuardar.setText(editando ? "Actualizar cliente" : "Guardar cliente");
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
            actualizarAyudaDocumento();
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
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String email = txtEmail.getText().trim();
        String telefono = txtTelefono.getText().trim();

        if (!documentoValido(documento, cbTipoDocumento.getValue())) {
            mostrarAlerta(Alert.AlertType.WARNING, "Documento inválido",
                    mensajeDocumentoEsperado(cbTipoDocumento.getValue()));
            return;
        }

        if (!UIValidationUtils.nombreValido(nombre) || nombre.length() < 2 || nombre.length() > 50) {
            mostrarAlerta(Alert.AlertType.WARNING, "Nombre inválido",
                    "El nombre debe contener únicamente letras y tener entre 2 y 50 caracteres.");
            return;
        }

        if (!UIValidationUtils.nombreValido(apellido) || apellido.length() < 2 || apellido.length() > 50) {
            mostrarAlerta(Alert.AlertType.WARNING, "Apellido inválido",
                    "El apellido debe contener únicamente letras y tener entre 2 y 50 caracteres.");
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

        boolean docExiste = busquedaDAO.buscarClientes(documento).stream()
                .anyMatch(c -> c.getDocumento().equals(documento));
        if (clienteEnEdicion == null && docExiste) {
            mostrarAlerta(Alert.AlertType.WARNING, "Documento duplicado",
                    "Ya existe un cliente registrado con el documento " + documento + ".");
            return;
        }

        Cliente cliente = new Cliente(
                documento,
                cbTipoDocumento.getValue(),
                nombre,
                apellido,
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
                change.getControlNewText().matches("\\d{0,13}") ? change : null));
        txtTelefono.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d{0,15}") ? change : null));
        txtNombre.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= 50
                        && change.getControlNewText().matches("[\\p{L} .'-]*") ? change : null));
        txtApellido.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= 50
                        && change.getControlNewText().matches("[\\p{L} .'-]*") ? change : null));
        txtEmail.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= 100 ? change : null));
        txtDireccion.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= 100 ? change : null));
    }

    private boolean formularioClienteValido() {
        String telefono = txtTelefono.getText().trim();
        String email = txtEmail.getText().trim();
        return documentoValido(txtDocumento.getText().trim(), cbTipoDocumento.getValue())
                && UIValidationUtils.nombreValido(txtNombre.getText().trim())
                && txtNombre.getText().trim().length() >= 2
                && txtNombre.getText().trim().length() <= 50
                && UIValidationUtils.nombreValido(txtApellido.getText().trim())
                && txtApellido.getText().trim().length() >= 2
                && txtApellido.getText().trim().length() <= 50
                && cbTipoCliente.getValue() != null
                && (telefono.isEmpty() || UIValidationUtils.telefonoValido(telefono))
                && (email.isEmpty() || UIValidationUtils.emailValido(email))
                && cbProvincia.getValue() != null
                && cbCiudad.getValue() != null;
    }

    private boolean documentoValido(String documento, TipoDocumento tipo) {
        if (tipo == null || documento == null || !documento.matches("\\d{6,13}")) return false;
        return switch (tipo) {
            case CÉDULA -> documento.length() == 10;
            case RUC -> documento.length() == 13;
            case PASAPORTE -> documento.length() >= 6 && documento.length() <= 13;
        };
    }

    private String mensajeDocumentoEsperado(TipoDocumento tipo) {
        if (tipo == TipoDocumento.CÉDULA) return "La cédula debe contener exactamente 10 dígitos.";
        if (tipo == TipoDocumento.RUC) return "El RUC debe contener exactamente 13 dígitos.";
        return "El documento debe contener únicamente entre 6 y 13 dígitos.";
    }

    private void actualizarAyudaDocumento() {
        txtDocumento.setPromptText(mensajeDocumentoEsperado(cbTipoDocumento.getValue()));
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
