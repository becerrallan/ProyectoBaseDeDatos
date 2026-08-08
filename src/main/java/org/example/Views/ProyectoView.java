package org.example.Views;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.Controller.ProyectoController;
import org.example.Model.DAO.DisenadoraDAO;
import org.example.Model.DAO.PropiedadDAO;
import org.example.Model.DAO.ProyectoDAO;
import org.example.Model.Entity.Disenadora;
import org.example.Model.Entity.Propiedad;
import org.example.Model.Entity.Proyecto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ProyectoView extends GenericCrudView<Proyecto> {

    private final ProyectoController proyectoController;
    private final PropiedadDAO propiedadDAO;
    private final DisenadoraDAO disenadoraDAO;

    private TextField txtCodigo;
    private ComboBox<String> cbIdPropiedad;
    private ComboBox<String> cbDisenadoraDocumento;
    private DatePicker dpFechaSolicitud;
    private DatePicker dpFechaVisita;
    private DatePicker dpFechaInicio;
    private DatePicker dpFechaFin;
    private ComboBox<String> cbEstado;
    private TextField txtPresupuesto;
    private TextField txtCostoFinal;
    private ComboBox<String> cbPrioridad;
    private TextField txtObservaciones;

    private Stage formStage;
    private List<Propiedad> listPropiedades;
    private List<Disenadora> listDisenadoras;

    public ProyectoView() {
        super("Gestión de Proyectos", "Ver, buscar y administrar registros");
        this.proyectoController = new ProyectoController(new ProyectoDAO());
        this.propiedadDAO = new PropiedadDAO();
        this.disenadoraDAO = new DisenadoraDAO();

        setupColumns();
        setupActions();
        cargarOpcionesPropiedad();
        cargarOpcionesDisenadora();
        crearDialogoFormulario();
        cargarDatosTabla();
    }

    private void setupColumns() {
        addColumn("CÓDIGO", "codigo");
        addColumn("DOC. DISEÑADORA", "disenadoraDocumento");
        addColumn("ESTADO", "estado");
        addMoneyColumn("PRESUPUESTO", "presupuesto");
        addMoneyColumn("COSTO FINAL", "costoFinal");
        addDateColumn("FECHA FIN", "fechaFin");
        addColumn("PRIORIDAD", "prioridad");
    }

    private void setupActions() {
        setActions(
            () -> mostrarDialogoFormulario(null),
            p -> mostrarDialogoFormulario(p),
            p -> eliminarProyecto(p)
        );
    }

    @Override
    protected boolean matchItem(Proyecto item, String lowerCaseFilter) {
        if (item.getCodigo().toLowerCase().contains(lowerCaseFilter)) return true;
        if (item.getEstado().toLowerCase().contains(lowerCaseFilter)) return true;
        if (item.getPrioridad().toLowerCase().contains(lowerCaseFilter)) return true;
        return false;
    }

    private void cargarOpcionesPropiedad() {
        listPropiedades = propiedadDAO.listarPropiedades();
    }

    private void cargarOpcionesDisenadora() {
        listDisenadoras = disenadoraDAO.listarDisenadoras();
    }

    private void crearDialogoFormulario() {
        formStage = new Stage();
        formStage.initModality(Modality.APPLICATION_MODAL);
        formStage.setTitle("Formulario de Proyecto");
        formStage.setResizable(false);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(12);
        grid.setHgap(10);
        grid.setStyle("-fx-background-color: #ffffff;");

        txtCodigo = new TextField();
        
        cbIdPropiedad = new ComboBox<>();
        if (listPropiedades != null) {
            for (Propiedad p : listPropiedades) {
                cbIdPropiedad.getItems().add(p.getIdPropiedad() + " - " + p.getDireccion());
            }
        }
        
        cbDisenadoraDocumento = new ComboBox<>();
        if (listDisenadoras != null) {
            for (Disenadora d : listDisenadoras) {
                cbDisenadoraDocumento.getItems().add(d.getDocumento() + " - " + d.getNombre() + " " + d.getApellido());
            }
        }

        dpFechaSolicitud = new DatePicker();
        dpFechaVisita = new DatePicker();
        dpFechaInicio = new DatePicker();
        dpFechaFin = new DatePicker();
        
        cbEstado = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.ESTADOS_PROYECTO));
        txtPresupuesto = new TextField();
        txtCostoFinal = new TextField();
        cbPrioridad = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.PRIORIDADES_PROYECTO));
        txtObservaciones = new TextField();
        UIValidationUtils.ejemplo(txtCodigo, "Ej.: PROY-2026-001");
        UIValidationUtils.ejemplo(txtPresupuesto, "Ej.: 5000,00");
        UIValidationUtils.ejemplo(txtCostoFinal, "Ej.: 4750,00");
        UIValidationUtils.ejemplo(txtObservaciones, "Ej.: Preparación para venta");
        UIValidationUtils.limitarTexto(txtCodigo, 20);
        UIValidationUtils.soloDecimales(txtPresupuesto, 13, 2);
        UIValidationUtils.soloDecimales(txtCostoFinal, 13, 2);

        int row = 0;
        addFormField(grid, "Código Proyecto *:", txtCodigo, row++);
        addFormField(grid, "Propiedad *:", cbIdPropiedad, row++);
        addFormField(grid, "Diseñadora *:", cbDisenadoraDocumento, row++);
        addFormField(grid, "Fecha Solicitud *:", dpFechaSolicitud, row++);
        addFormField(grid, "Fecha Visita:", dpFechaVisita, row++);
        addFormField(grid, "Fecha Inicio:", dpFechaInicio, row++);
        addFormField(grid, "Fecha Fin:", dpFechaFin, row++);
        addFormField(grid, "Estado *:", cbEstado, row++);
        addFormField(grid, "Presupuesto *:", txtPresupuesto, row++);
        addFormField(grid, "Costo Final:", txtCostoFinal, row++);
        addFormField(grid, "Prioridad *:", cbPrioridad, row++);
        addFormField(grid, "Observaciones:", txtObservaciones, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarProyecto());
        UIValidationUtils.desactivarSiIncompleto(btnGuardar, txtCodigo.textProperty(), cbIdPropiedad.valueProperty(),
                cbDisenadoraDocumento.valueProperty(), dpFechaSolicitud.valueProperty(), cbEstado.valueProperty(),
                txtPresupuesto.textProperty(), cbPrioridad.valueProperty());

        btnBox.getChildren().addAll(btnCancelar, btnGuardar);
        grid.add(btnBox, 0, row, 2, 1);

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(550);
        scroll.setStyle("-fx-background-color: #ffffff;");
        
        Scene scene = new Scene(scroll, 450, 550);
        formStage.setScene(scene);
    }

    private void addFormField(GridPane grid, String label, Control control, int row) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 13px;");
        control.setPrefWidth(280);
        if (control instanceof TextField || control instanceof ComboBox || control instanceof DatePicker) {
            control.setStyle("-fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #e5e7eb; -fx-background-color: #ffffff;");
        }
        grid.add(lbl, 0, row);
        grid.add(control, 1, row);
    }

    private void mostrarDialogoFormulario(Proyecto p) {
        if (p != null) {
            txtCodigo.setEditable(false);
            txtCodigo.setText(p.getCodigo());
            seleccionarEnCombo(cbIdPropiedad, String.valueOf(p.getIdPropiedad()));
            seleccionarEnCombo(cbDisenadoraDocumento, p.getDisenadoraDocumento());
            dpFechaSolicitud.setValue(p.getFechaSolicitud());
            dpFechaVisita.setValue(p.getFechaVisita());
            dpFechaInicio.setValue(p.getFechaInicio());
            dpFechaFin.setValue(p.getFechaFin());
            cbEstado.setValue(p.getEstado());
            txtPresupuesto.setText(p.getPresupuesto() != null ? p.getPresupuesto().toString() : "");
            txtCostoFinal.setText(p.getCostoFinal() != null ? p.getCostoFinal().toString() : "");
            cbPrioridad.setValue(p.getPrioridad());
            txtObservaciones.setText(p.getObservaciones());
        } else {
            txtCodigo.setEditable(true);
            txtCodigo.clear();
            cbIdPropiedad.getSelectionModel().selectFirst();
            cbDisenadoraDocumento.getSelectionModel().selectFirst();
            dpFechaSolicitud.setValue(LocalDate.now());
            dpFechaVisita.setValue(null);
            dpFechaInicio.setValue(null);
            dpFechaFin.setValue(null);
            cbEstado.getSelectionModel().selectFirst();
            txtPresupuesto.clear();
            txtCostoFinal.clear();
            cbPrioridad.getSelectionModel().selectFirst();
            txtObservaciones.clear();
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

    private void cargarDatosTabla() {
        try {
            var proyectos = proyectoController.listarProyectos();
            if (proyectos != null) {
                setData(FXCollections.observableArrayList(proyectos));
            }
        } catch (Exception e) {
            System.err.println("Error al cargar proyectos: " + e.getMessage());
        }
    }

    private void guardarProyecto() {
        if (!UIValidationUtils.identificadorValido(txtCodigo.getText().trim(), 3, 20)) {
            UIValidationUtils.advertencia("El código debe tener de 3 a 20 letras, números, guiones o guiones bajos."); return;
        }
        BigDecimal presupuesto = UIValidationUtils.decimalPositivo(txtPresupuesto.getText());
        if (presupuesto == null) { UIValidationUtils.advertencia("El presupuesto debe ser mayor que cero."); return; }
        BigDecimal costoFinal = BigDecimal.ZERO;
        if (!txtCostoFinal.getText().trim().isEmpty()) {
            try { costoFinal = new BigDecimal(txtCostoFinal.getText().trim().replace(',', '.')); }
            catch (NumberFormatException e) { UIValidationUtils.advertencia("El costo final no es válido."); return; }
            if (costoFinal.signum() < 0) { UIValidationUtils.advertencia("El costo final no puede ser negativo."); return; }
        }
        if (!UIValidationUtils.fechasEnOrden(dpFechaSolicitud.getValue(), dpFechaVisita.getValue(),
                dpFechaInicio.getValue(), dpFechaFin.getValue())) {
            UIValidationUtils.advertencia("Las fechas deben cumplir: solicitud ≤ visita ≤ inicio ≤ fin."); return;
        }

        String propSel = cbIdPropiedad.getValue().split(" - ")[0];
        String disSel = cbDisenadoraDocumento.getValue() != null ? cbDisenadoraDocumento.getValue().split(" - ")[0] : null;

        Proyecto p = new Proyecto();
        p.setCodigo(txtCodigo.getText().trim());
        p.setIdPropiedad(Integer.parseInt(propSel));
        p.setDisenadoraDocumento(disSel);
        p.setFechaSolicitud(dpFechaSolicitud.getValue());
        p.setFechaVisita(dpFechaVisita.getValue());
        p.setFechaInicio(dpFechaInicio.getValue());
        p.setFechaFin(dpFechaFin.getValue());
        p.setEstado(cbEstado.getValue());
        p.setPresupuesto(presupuesto);
        p.setCostoFinal(costoFinal);
        p.setPrioridad(cbPrioridad.getValue());
        p.setObservaciones(txtObservaciones.getText().trim());

        boolean exito;
        if (txtCodigo.isEditable()) {
            exito = proyectoController.insertarProyecto(p);
        } else {
            exito = proyectoController.actualizarProyecto(p);
        }

        if (exito) {
            formStage.close();
            cargarDatosTabla();
            UIValidationUtils.exito("Proyecto guardado correctamente.");
        } else {
            UIValidationUtils.error("No se pudo guardar el proyecto. Verifique que el código no esté duplicado.");
        }
    }

    private void eliminarProyecto(Proyecto p) {
        if (!UIValidationUtils.confirmarEliminacion("el proyecto " + p.getCodigo())) return;
        if (proyectoController.eliminarProyecto(p.getCodigo())) {
            cargarDatosTabla();
            UIValidationUtils.exito("Proyecto eliminado correctamente.");
        } else {
            UIValidationUtils.error("No se pudo eliminar porque tiene pagos o servicios asociados.");
        }
    }
}
