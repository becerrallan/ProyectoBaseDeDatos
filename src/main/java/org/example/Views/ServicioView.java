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
import org.example.Model.DAO.BusquedaDAO;
import org.example.Model.DAO.ServicioDAO;
import org.example.Model.Entity.Servicio;
import org.example.Model.Entity.enums.CategoriaServicio;

import java.math.BigDecimal;
import java.util.List;

public class ServicioView extends GenericCrudView<Servicio> {

    private final ServicioController servicioController;
    private final BusquedaDAO busquedaDAO = new BusquedaDAO();

    private TextField txtIdServicio;
    private TextField txtNombre;
    private ComboBox<CategoriaServicio> cbCategoria;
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
        addMoneyColumn("PRECIO BASE", "precioBase");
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
    protected List<Servicio> buscarEnBaseDeDatos(String termino) {
        return busquedaDAO.buscarServicios(termino);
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

        txtIdServicio = new TextField("Automático");
        txtIdServicio.setEditable(false);
        txtNombre = new TextField();
        cbCategoria = new ComboBox<>(FXCollections.observableArrayList(CategoriaServicio.values()));
        txtPrecioBase = new TextField();
        txtDuracionEstimadaDias = new TextField();
        UIValidationUtils.ejemplo(txtNombre, "Ej.: Fotografía profesional");
        UIValidationUtils.ejemplo(txtPrecioBase, "Ej.: 250,00");
        UIValidationUtils.ejemplo(txtDuracionEstimadaDias, "Ej.: 3");
        UIValidationUtils.limitarTexto(txtNombre, 100);
        UIValidationUtils.soloDecimales(txtPrecioBase, 10, 2);
        UIValidationUtils.soloEnteros(txtDuracionEstimadaDias, 3);

        int row = 0;
        addFormField(grid, "ID Servicio:", txtIdServicio, row++);
        addFormField(grid, "Nombre *:", txtNombre, row++);
        addFormField(grid, "Categoría *:", cbCategoria, row++);
        addFormField(grid, "Precio Base *:", txtPrecioBase, row++);
        addFormField(grid, "Duración (Días) *:", txtDuracionEstimadaDias, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarServicio());
        UIValidationUtils.desactivarSiInvalido(btnGuardar, () ->
                        UIValidationUtils.textoValido(txtNombre.getText(), 3, 50)
                        && cbCategoria.getValue() != null
                        && UIValidationUtils.decimalPositivo(txtPrecioBase.getText()) != null
                        && UIValidationUtils.enteroEnRango(txtDuracionEstimadaDias.getText(), 1, 365) != null,
                txtNombre.textProperty(), cbCategoria.valueProperty(),
                txtPrecioBase.textProperty(), txtDuracionEstimadaDias.textProperty());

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
            txtIdServicio.setText(String.valueOf(s.getIdServicio()));
            txtNombre.setText(s.getNombre());
            cbCategoria.setValue(s.getCategoria());
            txtPrecioBase.setText(s.getPrecioBase() != null ? s.getPrecioBase().toString() : "");
            txtDuracionEstimadaDias.setText(String.valueOf(s.getDuracionEstimadaDias()));
        } else {
            txtIdServicio.setText("Automático");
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
        if (txtNombre.getText().trim().length() < 3) {
            UIValidationUtils.advertencia("El nombre del servicio debe tener al menos 3 caracteres."); return;
        }
        BigDecimal precio = UIValidationUtils.decimalPositivo(txtPrecioBase.getText());
        Integer duracion = UIValidationUtils.enteroEnRango(txtDuracionEstimadaDias.getText(), 1, 365);
        if (precio == null) { UIValidationUtils.advertencia("El precio base debe ser mayor que cero."); return; }
        if (duracion == null) { UIValidationUtils.advertencia("La duración debe estar entre 1 y 365 días."); return; }

        Servicio s = new Servicio();
        if (!txtIdServicio.getText().equals("Automático")) {
            s.setIdServicio(Integer.parseInt(txtIdServicio.getText().trim()));
        }
        s.setNombre(txtNombre.getText().trim());
        s.setCategoria(cbCategoria.getValue());
        s.setPrecioBase(precio);
        s.setDuracionEstimadaDias(duracion);

        boolean exito;
        if (s.getIdServicio() == 0) {
            exito = servicioController.insertarServicio(s);
        } else {
            exito = servicioController.actualizarServicio(s);
        }

        if (exito) {
            formStage.close();
            cargarDatosTabla();
            UIValidationUtils.exito("Servicio guardado correctamente.");
        } else {
            UIValidationUtils.error("No se pudo guardar el servicio.");
        }
    }

    private void eliminarServicio(Servicio s) {
        if (!UIValidationUtils.confirmarEliminacion("el servicio " + s.getNombre())) return;
        if (servicioController.eliminarServicio(s.getIdServicio())) {
            cargarDatosTabla();
            UIValidationUtils.exito("Servicio eliminado correctamente.");
        } else {
            UIValidationUtils.error("No se pudo eliminar el servicio porque puede estar asignado a un proyecto.");
        }
    }
}
