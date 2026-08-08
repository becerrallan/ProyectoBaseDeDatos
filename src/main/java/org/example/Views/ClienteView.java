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
        addFormField(grid, "Nº Documento:", txtDocumento, row++);
        addFormField(grid, "Tipo Doc:", cbTipoDocumento, row++);
        addFormField(grid, "Nombre:", txtNombre, row++);
        addFormField(grid, "Apellido:", txtApellido, row++);
        addFormField(grid, "Tipo Cliente:", cbTipoCliente, row++);
        addFormField(grid, "Teléfono:", txtTelefono, row++);
        addFormField(grid, "Email:", txtEmail, row++);
        addFormField(grid, "Provincia:", cbProvincia, row++);
        addFormField(grid, "Ciudad:", cbCiudad, row++);
        addFormField(grid, "Dirección:", txtDireccion, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(20, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarCliente());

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
            txtNombre.clear();
            txtApellido.clear();
            txtTelefono.clear();
            txtEmail.clear();
            cbProvincia.getSelectionModel().selectFirst();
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
        if (txtDocumento.getText().trim().isEmpty() || txtNombre.getText().trim().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Por favor complete los campos obligatorios.");
            alert.showAndWait();
            return;
        }

        Cliente cliente = new Cliente(
                txtDocumento.getText().trim(),
                cbTipoDocumento.getValue(),
                txtNombre.getText().trim(),
                txtApellido.getText().trim(),
                cbTipoCliente.getValue(),
                txtTelefono.getText().trim(),
                txtEmail.getText().trim(),
                cbCiudad.getValue() != null ? cbCiudad.getValue() : "",
                txtDireccion.getText().trim(),
                LocalDate.now()
        );

        boolean exito;
        if (txtDocumento.isEditable()) {
            exito = clienteController.crearCliente(cliente);
        } else {
            exito = clienteController.modificarCliente(cliente);
        }
        if (exito) {
            formStage.close();
            cargarDatosTabla();
        } else {
            new Alert(Alert.AlertType.ERROR, "Error al guardar.").showAndWait();
        }
    }

    private void eliminarCliente(Cliente cliente) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "¿Está seguro de eliminar el cliente " + cliente.getNombre() + "?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                boolean exito = clienteController.eliminarCliente(cliente.getDocumento());
                if (exito) {
                    cargarDatosTabla();
                } else {
                    new Alert(Alert.AlertType.ERROR, "No se pudo eliminar.").showAndWait();
                }
            }
        });
    }
}
