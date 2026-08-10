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
import org.example.Model.DAO.BusquedaDAO;
import org.example.Model.DAO.PagoDAO;
import org.example.Model.DAO.ProyectoDAO;
import org.example.Model.Entity.Pago;
import org.example.Model.Entity.Proyecto;
import org.example.Model.Entity.enums.EstadoPago;
import org.example.Model.Entity.enums.MetodoPago;
import org.example.Model.Entity.enums.TipoPago;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PagoView extends GenericCrudView<Pago> {

    private final PagoController pagoController;
    private final BusquedaDAO busquedaDAO = new BusquedaDAO();
    private final ProyectoDAO proyectoDAO;

    private TextField txtNumeroFactura;
    private ComboBox<String> cbProyectoCodigo;
    private TextField txtMonto;
    private ComboBox<MetodoPago> cbMetodo;
    private DatePicker dpFecha;
    private ComboBox<TipoPago> cbTipo;
    private ComboBox<EstadoPago> cbEstado;

    private Stage formStage;

    public PagoView() {
        super("Gestión de Pagos", "Administra la facturación y pagos de proyectos");
        this.pagoController = new PagoController(new PagoDAO());
        this.proyectoDAO = new ProyectoDAO();

        setupColumns();
        setupActions();
        crearDialogoFormulario();
        cargarDatosTabla();
    }

    private void setupColumns() {
        addColumn("FACTURA", "numeroFactura");
        addColumn("PROYECTO", "proyectoCodigo");
        addColumn("MONTO", "monto");
        addColumn("MÉTODOS", "metodo");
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
    protected List<Pago> buscarEnBaseDeDatos(String termino) {
        return busquedaDAO.buscarPagos(termino);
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
        cargarProyectosEnCombo();

        txtMonto = new TextField();
        cbMetodo = new ComboBox<>(FXCollections.observableArrayList(MetodoPago.values()));
        dpFecha = new DatePicker(LocalDate.now());
        cbTipo = new ComboBox<>(FXCollections.observableArrayList(TipoPago.values()));
        cbEstado = new ComboBox<>(FXCollections.observableArrayList(EstadoPago.values()));

        UIValidationUtils.ejemplo(txtNumeroFactura, "Ej.: FAC-001");
        UIValidationUtils.ejemplo(txtMonto, "Ej.: 1500.00");
        UIValidationUtils.limitarTexto(txtNumeroFactura, 20);
        UIValidationUtils.soloDecimales(txtMonto, 13, 2);

        int row = 0;
        addFormField(grid, "Número Factura *:", txtNumeroFactura, row++);
        addFormField(grid, "Proyecto *:", cbProyectoCodigo, row++);
        addFormField(grid, "Monto *:", txtMonto, row++);
        addFormField(grid, "Método de Pago *:", cbMetodo, row++);
        addFormField(grid, "Fecha *:", dpFecha, row++);
        addFormField(grid, "Tipo de Pago *:", cbTipo, row++);
        addFormField(grid, "Estado *:", cbEstado, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarPago());
        UIValidationUtils.desactivarSiInvalido(btnGuardar, () ->
                        UIValidationUtils.identificadorValido(txtNumeroFactura.getText(), 3, 20)
                        && UIValidationUtils.decimalPositivo(txtMonto.getText()) != null
                        && cbProyectoCodigo.getValue() != null && cbMetodo.getValue() != null
                        && dpFecha.getValue() != null && cbTipo.getValue() != null && cbEstado.getValue() != null,
                txtNumeroFactura.textProperty(), cbProyectoCodigo.valueProperty(),
                txtMonto.textProperty(), cbMetodo.valueProperty(), dpFecha.valueProperty(), cbTipo.valueProperty(), cbEstado.valueProperty());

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

    private void cargarProyectosEnCombo() {
        cbProyectoCodigo.getItems().clear();
        List<Proyecto> proyectos = proyectoDAO.listarProyectos();
        if (proyectos != null) {
            for (Proyecto p : proyectos) {
                cbProyectoCodigo.getItems().add(p.getCodigo());
            }
        }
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
        if (!UIValidationUtils.identificadorValido(txtNumeroFactura.getText().trim(), 3, 20)) {
            UIValidationUtils.advertencia("La factura debe tener de 3 a 20 letras, números, guiones o guiones bajos."); return;
        }
        BigDecimal monto = UIValidationUtils.decimalPositivo(txtMonto.getText());
        if (monto == null) { UIValidationUtils.advertencia("El monto debe ser mayor que cero."); return; }
        if (dpFecha.getValue().isAfter(LocalDate.now())) {
            UIValidationUtils.advertencia("La fecha del pago no puede estar en el futuro."); return;
        }

        Pago p = new Pago();
        p.setNumeroFactura(txtNumeroFactura.getText().trim());
        p.setProyectoCodigo(cbProyectoCodigo.getValue());
        p.setMonto(monto);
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
            UIValidationUtils.exito("Pago guardado correctamente.");
        } else {
            UIValidationUtils.error("No se pudo guardar el pago. Verifique que la factura no esté duplicada.");
        }
    }

    private void eliminarPago(Pago p) {
        if (!UIValidationUtils.confirmarEliminacion("el pago " + p.getNumeroFactura())) return;
        if (pagoController.eliminarPago(p.getNumeroFactura())) {
            cargarDatosTabla();
            UIValidationUtils.exito("Pago eliminado correctamente.");
        } else {
            UIValidationUtils.error("No se pudo eliminar el pago.");
        }
    }
}
