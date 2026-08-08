package org.example.Views;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.Controller.PagoController;
import org.example.Model.DAO.PagoDAO;
import org.example.Model.DAO.ProyectoDAO;
import org.example.Model.Entity.Pago;
import org.example.Model.Entity.Proyecto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PagoView extends GenericCrudView<Pago> {

    private final PagoController pagoController;
    private final ProyectoDAO proyectoDAO;

    private TextField txtNumeroFactura;
    private ComboBox<String> cbProyectoCodigo;
    private TextField txtMonto;
    private ComboBox<String> cbMetodo;
    private DatePicker dpFecha;
    private ComboBox<String> cbTipo;
    private ComboBox<String> cbEstado;

    private Stage formStage;
    private List<Proyecto> listProyectos;

    public PagoView() {
        super("Gestión de Pagos", "Ver, buscar y administrar registros");
        this.pagoController = new PagoController(new PagoDAO());
        this.proyectoDAO = new ProyectoDAO();

        setupColumns();
        setupActions();
        cargarProyectos();
        crearDialogoFormulario();
        cargarDatosTabla();
    }

    private void setupColumns() {
        addColumn("Nº FACTURA", "numeroFactura");
        addColumn("PROYECTO", "proyectoCodigo");
        addColumn("MONTO", "monto");
        addColumn("MÉTODO", "metodo");
        addColumn("FECHA", "fecha");
        addColumn("ESTADO", "estado");
    }

    private void setupActions() {
        setActions(
            () -> mostrarDialogoFormulario(null),
            p -> mostrarDialogoFormulario(p),
            p -> eliminarPago(p)
        );
    }

    @Override
    protected boolean matchItem(Pago item, String lowerCaseFilter) {
        if (item.getNumeroFactura().toLowerCase().contains(lowerCaseFilter)) return true;
        if (item.getProyectoCodigo().toLowerCase().contains(lowerCaseFilter)) return true;
        if (item.getMetodo().toLowerCase().contains(lowerCaseFilter)) return true;
        return false;
    }

    private void cargarProyectos() {
        listProyectos = proyectoDAO.listarProyectos();
    }

    private void crearDialogoFormulario() {
        formStage = new Stage();
        formStage.initModality(Modality.APPLICATION_MODAL);
        formStage.setTitle("Formulario de Pago");
        formStage.setResizable(false);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(12);
        grid.setHgap(10);
        grid.setStyle("-fx-background-color: #ffffff;");

        txtNumeroFactura = new TextField();
        
        cbProyectoCodigo = new ComboBox<>();
        if (listProyectos != null) {
            for (Proyecto p : listProyectos) {
                cbProyectoCodigo.getItems().add(p.getCodigo());
            }
        }
        
        txtMonto = new TextField();
        cbMetodo = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.METODOS_PAGO));
        dpFecha = new DatePicker();
        cbTipo = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.TIPOS_PAGO));
        cbEstado = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.ESTADOS_PAGO));

        int row = 0;
        addFormField(grid, "Nº Factura:", txtNumeroFactura, row++);
        addFormField(grid, "Proyecto:", cbProyectoCodigo, row++);
        addFormField(grid, "Monto:", txtMonto, row++);
        addFormField(grid, "Método:", cbMetodo, row++);
        addFormField(grid, "Fecha:", dpFecha, row++);
        addFormField(grid, "Tipo:", cbTipo, row++);
        addFormField(grid, "Estado:", cbEstado, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarPago());

        btnBox.getChildren().addAll(btnCancelar, btnGuardar);
        grid.add(btnBox, 0, row, 2, 1);

        Scene scene = new Scene(grid, 400, 380);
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

    private void mostrarDialogoFormulario(Pago p) {
        if (p != null) {
            txtNumeroFactura.setEditable(false);
            txtNumeroFactura.setText(p.getNumeroFactura());
            cbProyectoCodigo.setValue(p.getProyectoCodigo());
            txtMonto.setText(p.getMonto() != null ? p.getMonto().toString() : "");
            cbMetodo.setValue(p.getMetodo());
            dpFecha.setValue(p.getFecha());
            cbTipo.setValue(p.getTipo());
            cbEstado.setValue(p.getEstado());
        } else {
            txtNumeroFactura.setEditable(true);
            txtNumeroFactura.clear();
            cbProyectoCodigo.getSelectionModel().selectFirst();
            txtMonto.clear();
            cbMetodo.getSelectionModel().selectFirst();
            dpFecha.setValue(LocalDate.now());
            cbTipo.getSelectionModel().selectFirst();
            cbEstado.getSelectionModel().selectFirst();
        }
        if (formStage.getOwner() == null && this.getScene() != null) {
            formStage.initOwner(this.getScene().getWindow());
        }
        formStage.showAndWait();
    }

    private void cargarDatosTabla() {
        try {
            var pagos = pagoController.listarPagos();
            if (pagos != null) {
                setData(FXCollections.observableArrayList(pagos));
            }
        } catch (Exception e) {
            System.err.println("Error al cargar pagos: " + e.getMessage());
        }
    }

    private void guardarPago() {
        if (txtNumeroFactura.getText().trim().isEmpty() || cbProyectoCodigo.getValue() == null) {
            new Alert(Alert.AlertType.WARNING, "Complete los campos obligatorios.").showAndWait();
            return;
        }

        Pago p = new Pago();
        p.setNumeroFactura(txtNumeroFactura.getText().trim());
        p.setProyectoCodigo(cbProyectoCodigo.getValue());
        try {
            p.setMonto(new BigDecimal(txtMonto.getText().trim()));
        } catch(Exception e) { p.setMonto(BigDecimal.ZERO); }
        p.setMetodo(cbMetodo.getValue());
        p.setFecha(dpFecha.getValue());
        p.setTipo(cbTipo.getValue());
        p.setEstado(cbEstado.getValue());

        boolean exito;
        if (txtNumeroFactura.isEditable()) {
            exito = pagoController.insertarPago(p);
        } else {
            exito = pagoController.actualizarPago(p);
        }

        if (exito) {
            formStage.close();
            cargarDatosTabla();
        } else {
            new Alert(Alert.AlertType.ERROR, "Error al guardar.").showAndWait();
        }
    }

    private void eliminarPago(Pago p) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar el pago " + p.getNumeroFactura() + "?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                if (pagoController.eliminarPago(p.getNumeroFactura())) {
                    cargarDatosTabla();
                } else {
                    new Alert(Alert.AlertType.ERROR, "No se pudo eliminar.").showAndWait();
                }
            }
        });
    }
}
