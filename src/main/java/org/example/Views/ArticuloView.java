package org.example.Views;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.Controller.ArticuloController;
import org.example.Model.DAO.ArticuloDAO;
import org.example.Model.DAO.BusquedaDAO;
import org.example.Model.DAO.ProveedorDAO;
import org.example.Model.DAO.ProyectoServicioDAO;
import org.example.Model.Entity.Articulo;
import org.example.Model.Entity.Proveedor;
import org.example.Model.Entity.ProyectoServicio;
import org.example.Model.Entity.enums.AmbienteArticulo;
import org.example.Model.Entity.enums.CategoriaArticulo;
import org.example.Model.Entity.enums.EstadoCompraArticulo;

import java.math.BigDecimal;
import java.util.List;

public class ArticuloView extends GenericCrudView<Articulo> {

    private final ArticuloController articuloController;
    private final BusquedaDAO busquedaDAO = new BusquedaDAO();
    private final ProyectoServicioDAO proyectoServicioDAO;
    private final ProveedorDAO proveedorDAO;

    private TextField txtIdArticulo;
    private TextField txtNombre;
    private ComboBox<CategoriaArticulo> cbCategoria;
    private ComboBox<AmbienteArticulo> cbAmbiente;
    private TextField txtCantidad;
    private TextField txtPrecioUnitario;
    private ComboBox<EstadoCompraArticulo> cbEstadoCompra;
    private ComboBox<String> cbIdProyectoServicio;
    private ComboBox<String> cbProveedorNit;

    private Stage formStage;

    public ArticuloView() {
        super("Gestión de Artículos", "Administra los artículos de mobiliario y decoración");
        this.articuloController = new ArticuloController(new ArticuloDAO());
        this.proyectoServicioDAO = new ProyectoServicioDAO();
        this.proveedorDAO = new ProveedorDAO();

        setupColumns();
        setupActions();
        crearDialogoFormulario();
        cargarDatosTabla();
    }

    private void setupColumns() {
        addColumn("ID", "idArticulo");
        addColumn("NOMBRE", "nombre");
        addColumn("CATEGORÍA", "categoria");
        addColumn("AMBIENTE", "ambiente");
        addColumn("CANTIDAD", "cantidad");
        addColumn("PRECIO UNIT.", "precioUnitario");
        addColumn("ESTADO COMPRA", "estadoCompra");
    }

    private void setupActions() {
        setActions(
            () -> mostrarDialogoFormulario(null),
            a -> mostrarDialogoFormulario(a),
            a -> eliminarArticulo(a)
        );
    }

    @Override
    protected List<Articulo> buscarEnBaseDeDatos(String termino) {
        return busquedaDAO.buscarArticulos(termino);
    }

    private void crearDialogoFormulario() {
        formStage = new Stage();
        formStage.initModality(Modality.APPLICATION_MODAL);
        formStage.setTitle("Formulario de Artículo");
        formStage.setResizable(false);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(12);
        grid.setHgap(10);
        grid.setStyle("-fx-background-color: #ffffff;");

        txtIdArticulo = new TextField();
        txtIdArticulo.setDisable(true);

        txtNombre = new TextField();
        cbCategoria = new ComboBox<>(FXCollections.observableArrayList(CategoriaArticulo.values()));
        cbAmbiente = new ComboBox<>(FXCollections.observableArrayList(AmbienteArticulo.values()));
        txtCantidad = new TextField();
        txtPrecioUnitario = new TextField();
        cbEstadoCompra = new ComboBox<>(FXCollections.observableArrayList(EstadoCompraArticulo.values()));

        cbIdProyectoServicio = new ComboBox<>();
        cargarProyectoServiciosEnCombo();

        cbProveedorNit = new ComboBox<>();
        cargarProveedoresEnCombo();

        UIValidationUtils.ejemplo(txtNombre, "Ej.: Sofía Minimalista 3 Cuerpos");
        UIValidationUtils.ejemplo(txtCantidad, "Ej.: 2");
        UIValidationUtils.ejemplo(txtPrecioUnitario, "Ej.: 450.00");
        UIValidationUtils.limitarTexto(txtNombre, 100);
        UIValidationUtils.soloEnteros(txtCantidad, 6);
        UIValidationUtils.soloDecimales(txtPrecioUnitario, 10, 2);

        int row = 0;
        addFormField(grid, "ID Artículo:", txtIdArticulo, row++);
        addFormField(grid, "Nombre Artículo *:", txtNombre, row++);
        addFormField(grid, "Categoría *:", cbCategoria, row++);
        addFormField(grid, "Ambiente *:", cbAmbiente, row++);
        addFormField(grid, "Cantidad *:", txtCantidad, row++);
        addFormField(grid, "Precio Unitario *:", txtPrecioUnitario, row++);
        addFormField(grid, "Estado Compra *:", cbEstadoCompra, row++);
        addFormField(grid, "Proyecto - Servicio *:", cbIdProyectoServicio, row++);
        addFormField(grid, "Proveedor (NIT/RUC):", cbProveedorNit, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarArticulo());
        UIValidationUtils.desactivarSiInvalido(btnGuardar, () ->
                        UIValidationUtils.textoValido(txtNombre.getText(), 2, 100)
                        && UIValidationUtils.enteroEnRango(txtCantidad.getText(), 1, 999_999) != null
                        && UIValidationUtils.decimalPositivo(txtPrecioUnitario.getText()) != null
                        && cbCategoria.getValue() != null && cbAmbiente.getValue() != null
                        && cbEstadoCompra.getValue() != null && cbIdProyectoServicio.getValue() != null,
                txtNombre.textProperty(), cbCategoria.valueProperty(),
                cbAmbiente.valueProperty(), txtCantidad.textProperty(), txtPrecioUnitario.textProperty(),
                cbEstadoCompra.valueProperty(), cbIdProyectoServicio.valueProperty());

        btnBox.getChildren().addAll(btnCancelar, btnGuardar);
        grid.add(btnBox, 0, row, 2, 1);

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(450);
        scroll.setStyle("-fx-background-color: #ffffff;");
        
        Scene scene = new Scene(scroll, 400, 450);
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

    private void mostrarDialogoFormulario(Articulo a) {
        if (a != null) {
            txtIdArticulo.setText(String.valueOf(a.getIdArticulo()));
            txtNombre.setText(a.getNombre());
            cbCategoria.setValue(a.getCategoria());
            cbAmbiente.setValue(a.getAmbiente());
            txtCantidad.setText(String.valueOf(a.getCantidad()));
            txtPrecioUnitario.setText(a.getPrecioUnitario() != null ? a.getPrecioUnitario().toString() : "");
            cbEstadoCompra.setValue(a.getEstadoCompra());
            
            seleccionarEnCombo(cbIdProyectoServicio, String.valueOf(a.getIdProyectoServicio()));
            seleccionarEnCombo(cbProveedorNit, a.getProveedorNit());
        } else {
            txtIdArticulo.setText("Automático");
            txtNombre.clear();
            cbCategoria.getSelectionModel().selectFirst();
            cbAmbiente.getSelectionModel().selectFirst();
            txtCantidad.clear();
            txtPrecioUnitario.clear();
            cbEstadoCompra.getSelectionModel().selectFirst();
            cbIdProyectoServicio.getSelectionModel().selectFirst();
            cbProveedorNit.getSelectionModel().selectFirst();
        }
        if (formStage.getOwner() == null && this.getScene() != null) {
            formStage.initOwner(this.getScene().getWindow());
        }
        formStage.showAndWait();
    }

    private void seleccionarEnCombo(ComboBox<String> combo, String id) {
        if (id == null) return;
        for (String item : combo.getItems()) {
            if (item.startsWith(id)) {
                combo.setValue(item);
                return;
            }
        }
    }

    private void cargarProyectoServiciosEnCombo() {
        cbIdProyectoServicio.getItems().clear();
        List<ProyectoServicio> psList = proyectoServicioDAO.listarProyectoServicio();
        if (psList != null) {
            for (ProyectoServicio ps : psList) {
                cbIdProyectoServicio.getItems().add(ps.getIdProyectoServicio() + " - " + ps.getProyectoCodigo());
            }
        }
    }

    private void cargarProveedoresEnCombo() {
        cbProveedorNit.getItems().clear();
        List<Proveedor> provs = proveedorDAO.listarProveedor();
        if (provs != null) {
            for (Proveedor p : provs) {
                cbProveedorNit.getItems().add(p.getNit() + " - " + p.getNombre());
            }
        }
    }

    private void cargarDatosTabla() {
        try {
            var articulos = articuloController.listarArticulos();
            if (articulos != null) {
                setData(FXCollections.observableArrayList(articulos));
            }
        } catch (Exception e) {
            System.err.println("Error al cargar artículos: " + e.getMessage());
        }
    }

    private void guardarArticulo() {
        if (txtNombre.getText().trim().length() < 2) {
            UIValidationUtils.advertencia("El nombre del artículo debe tener al menos 2 caracteres."); return;
        }
        Integer cantidad = UIValidationUtils.enteroEnRango(txtCantidad.getText(), 1, 999_999);
        BigDecimal precio = UIValidationUtils.decimalPositivo(txtPrecioUnitario.getText());
        if (cantidad == null) { UIValidationUtils.advertencia("La cantidad debe ser un entero mayor que cero."); return; }
        if (precio == null) { UIValidationUtils.advertencia("El precio unitario debe ser mayor que cero."); return; }

        Articulo a = new Articulo();
        if (!txtIdArticulo.getText().equals("Automático")) {
            a.setIdArticulo(Integer.parseInt(txtIdArticulo.getText().trim()));
        }
        a.setNombre(txtNombre.getText().trim());
        a.setCategoria(cbCategoria.getValue());
        a.setAmbiente(cbAmbiente.getValue());
        a.setCantidad(cantidad);
        a.setPrecioUnitario(precio);
        a.setEstadoCompra(cbEstadoCompra.getValue());
        
        a.setIdProyectoServicio(Integer.parseInt(cbIdProyectoServicio.getValue().split(" - ")[0]));
        String provSel = cbProveedorNit.getValue();
        a.setProveedorNit(provSel != null ? provSel.split(" - ")[0] : null);

        boolean exito;
        if (txtIdArticulo.getText().equals("Automático")) {
            exito = articuloController.insertarArticulo(a);
        } else {
            exito = articuloController.actualizarArticulo(a);
        }

        if (exito) {
            formStage.close();
            cargarDatosTabla();
            UIValidationUtils.exito("Artículo guardado correctamente.");
        } else {
            UIValidationUtils.error("No se pudo guardar el artículo.");
        }
    }

    private void eliminarArticulo(Articulo a) {
        if (!UIValidationUtils.confirmarEliminacion("el artículo " + a.getNombre())) return;
        if (articuloController.eliminarArticulo(a.getIdArticulo())) {
            cargarDatosTabla();
            UIValidationUtils.exito("Artículo eliminado correctamente.");
        } else {
            UIValidationUtils.error("No se pudo eliminar el artículo.");
        }
    }
}
