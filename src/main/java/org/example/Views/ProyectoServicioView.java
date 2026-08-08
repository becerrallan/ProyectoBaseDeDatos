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
import org.example.Model.DAO.FotografoDAO;
import org.example.Model.DAO.ProyectoDAO;
import org.example.Model.DAO.ProyectoServicioDAO;
import org.example.Model.DAO.ServicioDAO;
import org.example.Model.Entity.Fotografo;
import org.example.Model.Entity.Proyecto;
import org.example.Model.Entity.ProyectoServicio;
import org.example.Model.Entity.Servicio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ProyectoServicioView extends GenericCrudView<ProyectoServicio> {

    private final ProyectoServicioController proyectoServicioController;
    private final ProyectoDAO proyectoDAO;
    private final ServicioDAO servicioDAO;
    private final FotografoDAO fotografoDAO;

    private TextField txtIdProyectoServicio;
    private ComboBox<String> cbProyectoCodigo;
    private ComboBox<String> cbIdServicio;
    private TextField txtCosto;
    private DatePicker dpFechaEjecucion;
    private ComboBox<String> cbEstado;
    private ComboBox<String> cbFotografoDocumento;

    private Stage formStage;
    private List<Proyecto> listProyectos;
    private List<Servicio> listServicios;
    private List<Fotografo> listFotografos;

    public ProyectoServicioView() {
        super("Gestión de Proyecto-Servicio", "Ver, buscar y administrar registros");
        this.proyectoServicioController = new ProyectoServicioController(new ProyectoServicioDAO());
        this.proyectoDAO = new ProyectoDAO();
        this.servicioDAO = new ServicioDAO();
        this.fotografoDAO = new FotografoDAO();
        
        setupColumns();
        setupActions();
        cargarDatosComboBox();
        crearDialogoFormulario();
        cargarDatosTabla();
    }

    private void setupColumns() {
        addColumn("ID", "idProyectoServicio");
        addColumn("PROYECTO", "proyectoCodigo");
        addColumn("SERVICIO ID", "idServicio");
        addMoneyColumn("COSTO", "costo");
        addDateColumn("FECHA EJECUCIÓN", "fechaEjecucion");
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
    protected boolean matchItem(ProyectoServicio item, String lowerCaseFilter) {
        if (item.getProyectoCodigo().toLowerCase().contains(lowerCaseFilter)) return true;
        if (item.getEstado().toLowerCase().contains(lowerCaseFilter)) return true;
        return false;
    }

    private void cargarDatosComboBox() {
        listProyectos = proyectoDAO.listarProyectos();
        listServicios = servicioDAO.listarServicios();
        listFotografos = fotografoDAO.listarFotografos();
    }

    private void crearDialogoFormulario() {
        formStage = new Stage();
        formStage.initModality(Modality.APPLICATION_MODAL);
        formStage.setTitle("Formulario de Proyecto-Servicio");
        formStage.setResizable(false);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(12);
        grid.setHgap(10);
        grid.setStyle("-fx-background-color: #ffffff;");

        txtIdProyectoServicio = new TextField("Automático");
        txtIdProyectoServicio.setEditable(false);
        
        cbProyectoCodigo = new ComboBox<>();
        if (listProyectos != null) {
            for (Proyecto p : listProyectos) {
                cbProyectoCodigo.getItems().add(p.getCodigo());
            }
        }
        
        cbIdServicio = new ComboBox<>();
        if (listServicios != null) {
            for (Servicio s : listServicios) {
                cbIdServicio.getItems().add(s.getIdServicio() + " - " + s.getNombre());
            }
        }
        
        txtCosto = new TextField();
        dpFechaEjecucion = new DatePicker();
        cbEstado = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.ESTADOS_PROYECTO_SERVICIO));
        UIValidationUtils.ejemplo(txtCosto, "Ej.: 350,00");
        UIValidationUtils.soloDecimales(txtCosto, 10, 2);
        
        cbFotografoDocumento = new ComboBox<>();
        cbFotografoDocumento.getItems().add("Ninguno");
        if (listFotografos != null) {
            for (Fotografo f : listFotografos) {
                cbFotografoDocumento.getItems().add(f.getDocumento() + " - " + f.getNombre());
            }
        }

        int row = 0;
        addFormField(grid, "ID:", txtIdProyectoServicio, row++);
        addFormField(grid, "Proyecto *:", cbProyectoCodigo, row++);
        addFormField(grid, "Servicio *:", cbIdServicio, row++);
        addFormField(grid, "Costo *:", txtCosto, row++);
        addFormField(grid, "Fecha Ejecución *:", dpFechaEjecucion, row++);
        addFormField(grid, "Estado *:", cbEstado, row++);
        addFormField(grid, "Fotógrafo:", cbFotografoDocumento, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarProyectoServicio());
        UIValidationUtils.desactivarSiIncompleto(btnGuardar, cbProyectoCodigo.valueProperty(),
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
        if (ps.getIdProyectoServicio() == 0) {
            exito = proyectoServicioController.insertarProyectoServicio(ps);
        } else {
            exito = proyectoServicioController.actualizarProyectoServi(ps);
        }

        if (exito) {
            formStage.close();
            cargarDatosTabla();
            UIValidationUtils.exito("Servicio del proyecto guardado correctamente.");
        } else {
            UIValidationUtils.error("No se pudo guardar. Verifique que el proyecto y el servicio sigan disponibles.");
        }
    }

    private void eliminarProyectoServicio(ProyectoServicio ps) {
        if (!UIValidationUtils.confirmarEliminacion("la asignación de servicio #" + ps.getIdProyectoServicio())) return;
        if (proyectoServicioController.eliminarProyectoServi(ps.getIdProyectoServicio())) {
            cargarDatosTabla();
            UIValidationUtils.exito("Asignación eliminada correctamente.");
        } else {
            UIValidationUtils.error("No se pudo eliminar porque existen artículos asociados.");
        }
    }
}
