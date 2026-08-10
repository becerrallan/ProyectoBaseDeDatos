package org.example.Views;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.Controller.ProveedorController;
import org.example.Model.DAO.BusquedaDAO;
import org.example.Model.DAO.ProveedorDAO;
import org.example.Model.Entity.Proveedor;
import org.example.Model.Entity.enums.CategoriaProveedor;

import java.util.List;

public class ProveedorView extends GenericCrudView<Proveedor> {

    private final ProveedorController proveedorController;
    private final BusquedaDAO busquedaDAO = new BusquedaDAO();

    private TextField txtNit;
    private TextField txtNombre;
    private ComboBox<CategoriaProveedor> cbCategoria;
    private ComboBox<String> cbProvincia;
    private ComboBox<String> cbCiudad;
    private TextField txtTelefono;
    private TextField txtEmail;
    private ComboBox<String> cbCalificacion;

    private Stage formStage;

    public ProveedorView() {
        super("Gestión de Proveedores", "Administra los proveedores de insumos y mobiliario");
        this.proveedorController = new ProveedorController(new ProveedorDAO());

        setupColumns();
        setupActions();
        crearDialogoFormulario();
        cargarDatosTabla();
    }

    private void setupColumns() {
        addColumn("NIT / RUC", "nit");
        addColumn("NOMBRE", "nombre");
        addColumn("CATEGORÍA", "categoria");
        addColumn("CIUDAD", "ciudad");
        addColumn("TELÉFONO", "telefono");
        addColumn("CALIFICACIÓN", "calificacion");
    }

    private void setupActions() {
        setActions(
            () -> mostrarDialogoFormulario(null),
            p -> mostrarDialogoFormulario(p),
            p -> eliminarProveedor(p)
        );
    }

    @Override
    protected List<Proveedor> buscarEnBaseDeDatos(String termino) {
        return busquedaDAO.buscarProveedores(termino);
    }

    private void crearDialogoFormulario() {
        formStage = new Stage();
        formStage.initModality(Modality.APPLICATION_MODAL);
        formStage.setTitle("Formulario de Proveedor");
        formStage.setResizable(false);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(12);
        grid.setHgap(10);
        grid.setStyle("-fx-background-color: #ffffff;");

        txtNit = new TextField();
        txtNombre = new TextField();
        cbCategoria = new ComboBox<>(FXCollections.observableArrayList(CategoriaProveedor.values()));
        
        cbProvincia = new ComboBox<>(FXCollections.observableArrayList(UbicacionEcuador.getProvincias()));
        cbCiudad = new ComboBox<>();
        
        cbProvincia.setOnAction(e -> {
            cbCiudad.getItems().clear();
            String provincia = cbProvincia.getValue();
            if (provincia != null) {
                cbCiudad.getItems().addAll(UbicacionEcuador.getCiudadesPorProvincia(provincia));
                cbCiudad.getSelectionModel().selectFirst();
            }
        });

        txtTelefono = new TextField();
        txtEmail = new TextField();
        
        cbCalificacion = new ComboBox<>(FXCollections.observableArrayList(
                "1 - Muy Malo", "2 - Malo", "3 - Regular", "4 - Bueno", "5 - Excelente"
        ));

        UIValidationUtils.ejemplo(txtNit, "Ej.: 1790012345001");
        UIValidationUtils.ejemplo(txtNombre, "Ej.: Muebles & Decoraciones S.A.");
        UIValidationUtils.ejemplo(txtTelefono, "Ej.: 022345678");
        UIValidationUtils.ejemplo(txtEmail, "Ej.: ventas@proveedor.com");
        UIValidationUtils.soloEnteros(txtNit, 13);
        UIValidationUtils.limitarTexto(txtNombre, 100);
        UIValidationUtils.telefono(txtTelefono);
        UIValidationUtils.limitarTexto(txtEmail, 100);

        int row = 0;
        addFormField(grid, "NIT / RUC *:", txtNit, row++);
        addFormField(grid, "Nombre Comercial *:", txtNombre, row++);
        addFormField(grid, "Categoría *:", cbCategoria, row++);
        addFormField(grid, "Provincia *:", cbProvincia, row++);
        addFormField(grid, "Ciudad *:", cbCiudad, row++);
        addFormField(grid, "Teléfono *:", txtTelefono, row++);
        addFormField(grid, "Correo Electrónico *:", txtEmail, row++);
        addFormField(grid, "Calificación *:", cbCalificacion, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarProveedor());
        UIValidationUtils.desactivarSiInvalido(btnGuardar, () ->
                        UIValidationUtils.documentoNumericoValido(txtNit.getText(), 10, 13)
                        && UIValidationUtils.textoValido(txtNombre.getText(), 2, 100)
                        && cbCategoria.getValue() != null && cbProvincia.getValue() != null && cbCiudad.getValue() != null
                        && !txtTelefono.getText().isBlank() && UIValidationUtils.telefonoValido(txtTelefono.getText())
                        && !txtEmail.getText().isBlank() && UIValidationUtils.emailValido(txtEmail.getText())
                        && cbCalificacion.getValue() != null,
                txtNit.textProperty(), txtNombre.textProperty(),
                cbCategoria.valueProperty(), cbProvincia.valueProperty(), cbCiudad.valueProperty(),
                txtTelefono.textProperty(), txtEmail.textProperty(), cbCalificacion.valueProperty());

        btnBox.getChildren().addAll(btnCancelar, btnGuardar);
        grid.add(btnBox, 0, row, 2, 1);

        Scene scene = new Scene(grid, 400, 420);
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

    private void mostrarDialogoFormulario(Proveedor p) {
        if (p != null) {
            txtNit.setEditable(false);
            txtNit.setText(p.getNit());
            txtNombre.setText(p.getNombre());
            cbCategoria.setValue(p.getCategoria());
            seleccionarCiudadEnCascada(p.getCiudad());
            txtTelefono.setText(p.getTelefono());
            txtEmail.setText(p.getEmail());
            cbCalificacion.setValue(String.valueOf(p.getCalificacion()) + getCalificacionText(p.getCalificacion()));
        } else {
            txtNit.setEditable(true);
            txtNit.clear();
            txtNombre.clear();
            cbCategoria.getSelectionModel().selectFirst();
            cbProvincia.getSelectionModel().selectFirst();
            txtTelefono.clear();
            txtEmail.clear();
            cbCalificacion.getSelectionModel().selectFirst();
        }
        if (formStage.getOwner() == null && this.getScene() != null) {
            formStage.initOwner(this.getScene().getWindow());
        }
        formStage.showAndWait();
    }

    private String getCalificacionText(int num) {
        switch (num) {
            case 1: return " - Muy Malo";
            case 2: return " - Malo";
            case 3: return " - Regular";
            case 4: return " - Bueno";
            case 5: return " - Excelente";
            default: return "";
        }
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
        try {
            var proveedores = proveedorController.listarProveedor();
            if (proveedores != null) {
                setData(FXCollections.observableArrayList(proveedores));
            }
        } catch (Exception e) {
            System.err.println("Error al cargar proveedores: " + e.getMessage());
        }
    }

    private void guardarProveedor() {
        if (!UIValidationUtils.documentoNumericoValido(txtNit.getText().trim(), 10, 13)) {
            UIValidationUtils.advertencia("El NIT/RUC debe contener entre 10 y 13 dígitos."); return;
        }
        if (!UIValidationUtils.telefonoValido(txtTelefono.getText().trim())) {
            UIValidationUtils.advertencia("El teléfono debe contener entre 7 y 15 dígitos."); return;
        }
        if (!UIValidationUtils.emailValido(txtEmail.getText().trim())) {
            UIValidationUtils.advertencia("Ingrese un correo electrónico válido."); return;
        }
        if (txtNombre.getText().trim().length() < 2) {
            UIValidationUtils.advertencia("El nombre de la empresa debe tener al menos 2 caracteres."); return;
        }

        Proveedor p = new Proveedor();
        p.setNit(txtNit.getText().trim());
        p.setNombre(txtNombre.getText().trim());
        p.setCategoria(cbCategoria.getValue());
        p.setCiudad(cbCiudad.getValue() != null ? cbCiudad.getValue() : "");
        p.setTelefono(txtTelefono.getText().trim());
        p.setEmail(txtEmail.getText().trim());
        try {
            p.setCalificacion(Short.parseShort(cbCalificacion.getValue().substring(0, 1)));
        } catch (Exception e) { p.setCalificacion((short) 1); }

        boolean exito;
        if (txtNit.isEditable()) {
            exito = proveedorController.insertarProveedor(p);
        } else {
            exito = proveedorController.actualizarProveedor(p);
        }

        if (exito) {
            formStage.close();
            cargarDatosTabla();
            UIValidationUtils.exito("Proveedor guardado correctamente.");
        } else {
            UIValidationUtils.error("No se pudo guardar el proveedor. Verifique que el NIT/RUC no esté duplicado.");
        }
    }

    private void eliminarProveedor(Proveedor p) {
        if (!UIValidationUtils.confirmarEliminacion("el proveedor " + p.getNombre())) return;
        if (proveedorController.eliminarProveedor(p.getNit())) {
            cargarDatosTabla();
            UIValidationUtils.exito("Proveedor eliminado correctamente.");
        } else {
            UIValidationUtils.error("No se pudo eliminar el proveedor. Verifique si suministra artículos registrados.");
        }
    }
}
