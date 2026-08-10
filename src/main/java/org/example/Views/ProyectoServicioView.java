package org.example.Views;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.Controller.ProyectoServicioController;
import org.example.Model.DAO.BusquedaDAO;
import org.example.Model.DAO.FotografoDAO;
import org.example.Model.DAO.ProyectoDAO;
import org.example.Model.DAO.ProyectoServicioDAO;
import org.example.Model.DAO.ServicioDAO;
import org.example.Model.Entity.Fotografo;
import org.example.Model.Entity.Proyecto;
import org.example.Model.Entity.ProyectoServicio;
import org.example.Model.Entity.enums.EstadoProyectoServicio;
import org.example.Model.Entity.Servicio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ProyectoServicioView extends GenericCrudView<ProyectoServicio> {

    private final ProyectoServicioController proyectoServicioController;
    private final BusquedaDAO busquedaDAO = new BusquedaDAO();
    private final ProyectoDAO proyectoDAO;
    private final ServicioDAO servicioDAO;
    private final FotografoDAO fotografoDAO;

    private TextField txtIdProyectoServicio;
    private ComboBox<String> cbProyectoCodigo;
    private ComboBox<String> cbIdServicio;
    private TextField txtCosto;
    private DatePicker dpFechaEjecucion;
    private ComboBox<EstadoProyectoServicio> cbEstado;
    private ComboBox<String> cbFotografoDocumento;

    private Stage formStage;
    private List<Proyecto> listProyectos;

    public ProyectoServicioView() {
        super("Asignación Proyecto-Servicios", "Administra los servicios contratados por proyecto");
        this.proyectoServicioController = new ProyectoServicioController(new ProyectoServicioDAO());
        this.proyectoDAO = new ProyectoDAO();
        this.servicioDAO = new ServicioDAO();
        this.fotografoDAO = new FotografoDAO();

        setupColumns();
        setupActions();
        crearDialogoFormulario();
        cargarDatosTabla();
    }

    private void setupColumns() {
        addColumn("ID", "idProyectoServicio");
        addColumn("PROYECTO", "proyectoCodigo");
        addColumn("SERVICIO ID", "idServicio");
        addColumn("COSTO", "costo");
        addColumn("FECHA EJECUCIÓN", "fechaEjecucion");
        addColumn("ESTADO", "estado");
    }

    private void setupActions() {
        setActions(
            () -> mostrarDialogoFormulario(null),
            ps -> mostrarDialogoFormulario(ps),
            ps -> eliminarProyectoServicio(ps)
        );
    }

    @Override
    protected List<ProyectoServicio> buscarEnBaseDeDatos(String termino) {
        return busquedaDAO.buscarProyectoServicios(termino);
    }

    private void crearDialogoFormulario() {
        formStage = new Stage();
        formStage.initModality(Modality.APPLICATION_MODAL);
        formStage.setTitle("Formulario de Proyecto - Servicio");
        formStage.setResizable(false);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(12);
        grid.setHgap(10);
        grid.setStyle("-fx-background-color: #ffffff;");

        txtIdProyectoServicio = new TextField();
        txtIdProyectoServicio.setDisable(true);

        cbProyectoCodigo = new ComboBox<>();
        cargarProyectosEnCombo();

        cbIdServicio = new ComboBox<>();
        cargarServiciosEnCombo();

        txtCosto = new TextField();
        dpFechaEjecucion = new DatePicker(LocalDate.now());
        cbEstado = new ComboBox<>(FXCollections.observableArrayList(EstadoProyectoServicio.values()));

        cbFotografoDocumento = new ComboBox<>();
        cargarFotografosEnCombo();

        UIValidationUtils.ejemplo(txtCosto, "Ej.: 450.00");
        UIValidationUtils.soloDecimales(txtCosto, 10, 2);

        int row = 0;
        addFormField(grid, "ID Proyecto-Servicio:", txtIdProyectoServicio, row++);
        addFormField(grid, "Proyecto *:", cbProyectoCodigo, row++);
        addFormField(grid, "Servicio *:", cbIdServicio, row++);
        addFormField(grid, "Costo Acordado *:", txtCosto, row++);
        addFormField(grid, "Fecha Ejecución *:", dpFechaEjecucion, row++);
        addFormField(grid, "Estado *:", cbEstado, row++);
        addFormField(grid, "Fotógrafo Asignado:", cbFotografoDocumento, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarProyectoServicio());
        UIValidationUtils.desactivarSiInvalido(btnGuardar, () ->
                        cbProyectoCodigo.getValue() != null && cbIdServicio.getValue() != null
                        && UIValidationUtils.decimalPositivo(txtCosto.getText()) != null
                        && dpFechaEjecucion.getValue() != null && cbEstado.getValue() != null,
                cbProyectoCodigo.valueProperty(),
                cbIdServicio.valueProperty(), txtCosto.textProperty(), dpFechaEjecucion.valueProperty(),
                cbEstado.valueProperty());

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

    private void mostrarDialogoFormulario(ProyectoServicio ps) {
        if (ps != null) {
            txtIdProyectoServicio.setText(String.valueOf(ps.getIdProyectoServicio()));
            cbProyectoCodigo.setValue(ps.getProyectoCodigo());
            seleccionarEnCombo(cbIdServicio, String.valueOf(ps.getIdServicio()));
            txtCosto.setText(ps.getCosto() != null ? ps.getCosto().toString() : "");
            dpFechaEjecucion.setValue(ps.getFechaEjecucion());
            cbEstado.setValue(ps.getEstado());
            if (ps.getFotografoDocumento() == null || ps.getFotografoDocumento().isEmpty()) {
                cbFotografoDocumento.setValue("Ninguno");
            } else {
                seleccionarEnCombo(cbFotografoDocumento, ps.getFotografoDocumento());
            }
        } else {
            txtIdProyectoServicio.setText("Automático");
            cbProyectoCodigo.getSelectionModel().selectFirst();
            cbIdServicio.getSelectionModel().selectFirst();
            txtCosto.clear();
            dpFechaEjecucion.setValue(LocalDate.now());
            cbEstado.getSelectionModel().selectFirst();
            cbFotografoDocumento.getSelectionModel().selectFirst();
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

    private void cargarProyectosEnCombo() {
        cbProyectoCodigo.getItems().clear();
        listProyectos = proyectoDAO.listarProyectos();
        if (listProyectos != null) {
            for (Proyecto p : listProyectos) {
                cbProyectoCodigo.getItems().add(p.getCodigo());
            }
        }
    }

    private void cargarServiciosEnCombo() {
        cbIdServicio.getItems().clear();
        List<Servicio> servicios = servicioDAO.listarServicios();
        if (servicios != null) {
            for (Servicio s : servicios) {
                cbIdServicio.getItems().add(s.getIdServicio() + " - " + s.getNombre());
            }
        }
    }

    private void cargarFotografosEnCombo() {
        cbFotografoDocumento.getItems().clear();
        cbFotografoDocumento.getItems().add("Ninguno");
        List<Fotografo> fotografos = fotografoDAO.listarFotografos();
        if (fotografos != null) {
            for (Fotografo f : fotografos) {
                cbFotografoDocumento.getItems().add(f.getDocumento() + " - " + f.getNombre());
            }
        }
    }

    private void cargarDatosTabla() {
        try {
            var ps = proyectoServicioController.listarProyectoServicio();
            if (ps != null) {
                setData(FXCollections.observableArrayList(ps));
            }
        } catch (Exception e) {
            System.err.println("Error al cargar proyecto-servicio: " + e.getMessage());
        }
    }

    private void guardarProyectoServicio() {
        BigDecimal costo = UIValidationUtils.decimalPositivo(txtCosto.getText());
        if (costo == null) { UIValidationUtils.advertencia("El costo debe ser un número mayor que cero."); return; }

        Proyecto proyectoSeleccionado = listProyectos == null ? null : listProyectos.stream()
                .filter(p -> p.getCodigo().equals(cbProyectoCodigo.getValue())).findFirst().orElse(null);
        LocalDate fechaEjecucion = dpFechaEjecucion.getValue();
        if (proyectoSeleccionado != null
                && !UIValidationUtils.fechasEnOrden(proyectoSeleccionado.getFechaSolicitud(), fechaEjecucion,
                proyectoSeleccionado.getFechaFin())) {
            UIValidationUtils.advertencia("La fecha de ejecución debe estar dentro del periodo del proyecto.");
            return;
        }

        ProyectoServicio ps = new ProyectoServicio();
        if (!txtIdProyectoServicio.getText().equals("Automático")) {
            ps.setIdProyectoServicio(Integer.parseInt(txtIdProyectoServicio.getText().trim()));
        }
        
        ps.setProyectoCodigo(cbProyectoCodigo.getValue());
        ps.setIdServicio(Integer.parseInt(cbIdServicio.getValue().split(" - ")[0]));
        ps.setCosto(costo);
        ps.setFechaEjecucion(fechaEjecucion);
        ps.setEstado(cbEstado.getValue());
        
        String fotoSel = cbFotografoDocumento.getValue();
        if (fotoSel == null || fotoSel.equals("Ninguno")) {
            ps.setFotografoDocumento(null);
        } else {
            ps.setFotografoDocumento(fotoSel.split(" - ")[0]);
        }

        boolean exito;
        if (txtIdProyectoServicio.getText().equals("Automático")) {
            exito = proyectoServicioController.insertarProyectoServicio(ps);
        } else {
            exito = proyectoServicioController.actualizarProyectoServicio(ps);
        }

        if (exito) {
            formStage.close();
            cargarDatosTabla();
            UIValidationUtils.exito("Servicio asignado correctamente al proyecto.");
        } else {
            UIValidationUtils.error("No se pudo guardar la asignación.");
        }
    }

    private void eliminarProyectoServicio(ProyectoServicio ps) {
        if (!UIValidationUtils.confirmarEliminacion("la asignación ID " + ps.getIdProyectoServicio())) return;
        if (proyectoServicioController.eliminarProyectoServicio(ps.getIdProyectoServicio())) {
            cargarDatosTabla();
            UIValidationUtils.exito("Asignación eliminada correctamente.");
        } else {
            UIValidationUtils.error("No se pudo eliminar la asignación. Verifique si tiene artículos vinculados.");
        }
    }
}
