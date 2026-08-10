package org.example.Views;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.Controller.PropiedadController;
import org.example.Model.DAO.BusquedaDAO;
import org.example.Model.DAO.ClienteDAO;
import org.example.Model.DAO.PropiedadDAO;
import org.example.Model.Entity.Cliente;
import org.example.Model.Entity.Propiedad;
import org.example.Model.Entity.enums.EstadoPropiedad;
import org.example.Model.Entity.enums.ObjetivoPropiedad;
import org.example.Model.Entity.enums.TipoPropiedad;

import java.math.BigDecimal;
import java.util.List;

public class PropiedadView extends GenericCrudView<Propiedad> {

    private final PropiedadController propiedadController;
    private final BusquedaDAO busquedaDAO = new BusquedaDAO();
    private final ClienteDAO clienteDAO;

    private TextField txtIdPropiedad;
    private ComboBox<String> cbClienteDocumento;
    private ComboBox<String> cbProvincia;
    private ComboBox<String> cbCiudad;
    private TextField txtDireccion;
    private TextField txtBarrio;
    private ComboBox<TipoPropiedad> cbTipo;
    private TextField txtM2;
    private TextField txtHabitaciones;
    private TextField txtBanos;
    private ComboBox<String> cbEstrato;
    private ComboBox<EstadoPropiedad> cbEstado;
    private ComboBox<String> cbAmoblada;
    private ComboBox<ObjetivoPropiedad> cbObjetivo;
    private TextField txtValorEstimado;

    private Stage formStage;

    public PropiedadView() {
        super("Gestión de Propiedades", "Administra los inmuebles registrados");
        this.propiedadController = new PropiedadController(new PropiedadDAO());
        this.clienteDAO = new ClienteDAO();

        setupColumns();
        setupActions();
        crearDialogoFormulario();
        cargarDatosTabla();
    }

    private void setupColumns() {
        addColumn("ID", "idPropiedad");
        addColumn("DIRECCIÓN", "direccion");
        addColumn("CIUDAD", "ciudad");
        addColumn("TIPO", "tipo");
        addColumn("ESTADO", "estado");
        addColumn("CLIENTE", "clienteDocumento");
    }

    private void setupActions() {
        setActions(
            () -> mostrarDialogoFormulario(null),
            p -> mostrarDialogoFormulario(p),
            p -> eliminarPropiedad(p)
        );
    }

    @Override
    protected List<Propiedad> buscarEnBaseDeDatos(String termino) {
        return busquedaDAO.buscarPropiedades(termino);
    }

    private void crearDialogoFormulario() {
        formStage = new Stage();
        formStage.initModality(Modality.APPLICATION_MODAL);
        formStage.setTitle("Formulario de Propiedad");
        formStage.setResizable(false);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(12);
        grid.setHgap(10);
        grid.setStyle("-fx-background-color: #ffffff;");

        txtIdPropiedad = new TextField();
        txtIdPropiedad.setDisable(true);

        cbClienteDocumento = new ComboBox<>();
        cargarClientesEnCombo();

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

        txtDireccion = new TextField();
        txtBarrio = new TextField();
        cbTipo = new ComboBox<>(FXCollections.observableArrayList(TipoPropiedad.values()));
        txtM2 = new TextField();
        txtHabitaciones = new TextField();
        txtBanos = new TextField();
        cbEstrato = new ComboBox<>(FXCollections.observableArrayList("1", "2", "3", "4", "5", "6"));
        cbEstado = new ComboBox<>(FXCollections.observableArrayList(EstadoPropiedad.values()));
        cbAmoblada = new ComboBox<>(FXCollections.observableArrayList("Sí", "No"));
        cbObjetivo = new ComboBox<>(FXCollections.observableArrayList(ObjetivoPropiedad.values()));
        txtValorEstimado = new TextField();

        UIValidationUtils.ejemplo(txtDireccion, "Ej.: Av. Principal N45-12");
        UIValidationUtils.ejemplo(txtBarrio, "Ej.: La Carolina");
        UIValidationUtils.ejemplo(txtM2, "Ej.: 120.5");
        UIValidationUtils.ejemplo(txtHabitaciones, "Ej.: 3");
        UIValidationUtils.ejemplo(txtBanos, "Ej.: 2");
        UIValidationUtils.ejemplo(txtValorEstimado, "Ej.: 85000");
        UIValidationUtils.limitarTexto(txtDireccion, 100);
        UIValidationUtils.limitarTexto(txtBarrio, 50);
        UIValidationUtils.soloDecimales(txtM2, 6, 2);
        UIValidationUtils.soloEnteros(txtHabitaciones, 3);
        UIValidationUtils.soloEnteros(txtBanos, 2);
        UIValidationUtils.soloDecimales(txtValorEstimado, 13, 2);

        int row = 0;
        addFormField(grid, "ID Propiedad:", txtIdPropiedad, row++);
        addFormField(grid, "Propietario / Cliente *:", cbClienteDocumento, row++);
        addFormField(grid, "Provincia *:", cbProvincia, row++);
        addFormField(grid, "Ciudad *:", cbCiudad, row++);
        addFormField(grid, "Dirección *:", txtDireccion, row++);
        addFormField(grid, "Barrio:", txtBarrio, row++);
        addFormField(grid, "Tipo Propiedad *:", cbTipo, row++);
        addFormField(grid, "Área m² *:", txtM2, row++);
        addFormField(grid, "Habitaciones *:", txtHabitaciones, row++);
        addFormField(grid, "Baños *:", txtBanos, row++);
        addFormField(grid, "Estrato *:", cbEstrato, row++);
        addFormField(grid, "Estado *:", cbEstado, row++);
        addFormField(grid, "Amoblada *:", cbAmoblada, row++);
        addFormField(grid, "Objetivo *:", cbObjetivo, row++);
        addFormField(grid, "Valor Estimado *:", txtValorEstimado, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarPropiedad());
        UIValidationUtils.desactivarSiInvalido(btnGuardar, () ->
                        cbClienteDocumento.getValue() != null && cbProvincia.getValue() != null && cbCiudad.getValue() != null
                        && UIValidationUtils.textoValido(txtDireccion.getText(), 5, 100) && cbTipo.getValue() != null
                        && UIValidationUtils.decimalPositivo(txtM2.getText()) != null
                        && UIValidationUtils.enteroEnRango(txtHabitaciones.getText(), 1, 100) != null
                        && UIValidationUtils.enteroEnRango(txtBanos.getText(), 1, 50) != null
                        && cbEstrato.getValue() != null && cbEstado.getValue() != null && cbAmoblada.getValue() != null
                        && cbObjetivo.getValue() != null && UIValidationUtils.decimalPositivo(txtValorEstimado.getText()) != null,
                cbClienteDocumento.valueProperty(), cbProvincia.valueProperty(),
                cbCiudad.valueProperty(), txtDireccion.textProperty(), cbTipo.valueProperty(), txtM2.textProperty(),
                txtHabitaciones.textProperty(), txtBanos.textProperty(), cbEstado.valueProperty(), cbAmoblada.valueProperty(),
                cbEstrato.valueProperty(), cbObjetivo.valueProperty(), txtValorEstimado.textProperty());

        btnBox.getChildren().addAll(btnCancelar, btnGuardar);
        grid.add(btnBox, 0, row, 2, 1);

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(600);
        scroll.setStyle("-fx-background-color: #ffffff;");
        
        Scene scene = new Scene(scroll, 450, 600);
        formStage.setScene(scene);
    }

    private void addFormField(GridPane grid, String label, Control control, int row) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 13px;");
        control.setPrefWidth(280);
        if (control instanceof TextField || control instanceof ComboBox) {
            control.setStyle("-fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #e5e7eb; -fx-background-color: #ffffff;");
        }
        grid.add(lbl, 0, row);
        grid.add(control, 1, row);
    }

    private void mostrarDialogoFormulario(Propiedad p) {
        if (p != null) {
            txtIdPropiedad.setText(String.valueOf(p.getIdPropiedad()));
            txtDireccion.setText(p.getDireccion());
            seleccionarCiudadEnCascada(p.getCiudad());
            txtBarrio.setText(p.getBarrio());
            cbTipo.setValue(p.getTipo());
            txtM2.setText(String.valueOf(p.getM2()));
            txtHabitaciones.setText(String.valueOf(p.getHabitaciones()));
            txtBanos.setText(String.valueOf(p.getBanos()));
            cbEstrato.setValue(String.valueOf(p.getEstrato()));
            cbEstado.setValue(p.getEstado());
            cbAmoblada.setValue(p.isAmoblada() ? "Sí" : "No");
            cbObjetivo.setValue(p.getObjetivo());
            txtValorEstimado.setText(String.valueOf(p.getValorEstimado()));
            seleccionarClienteEnCombo(p.getClienteDocumento());
        } else {
            txtIdPropiedad.setText("Automático");
            txtDireccion.clear();
            cbProvincia.getSelectionModel().selectFirst();
            txtBarrio.clear();
            cbTipo.getSelectionModel().selectFirst();
            txtM2.clear();
            txtHabitaciones.clear();
            txtBanos.clear();
            cbEstrato.getSelectionModel().selectFirst();
            cbEstado.getSelectionModel().selectFirst();
            cbAmoblada.getSelectionModel().selectFirst();
            cbObjetivo.getSelectionModel().selectFirst();
            txtValorEstimado.clear();
            cbClienteDocumento.getSelectionModel().selectFirst();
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
    
    private void seleccionarClienteEnCombo(String documento) {
        if (documento == null) return;
        for (String item : cbClienteDocumento.getItems()) {
            if (item.startsWith(documento)) {
                cbClienteDocumento.setValue(item);
                return;
            }
        }
    }

    private void cargarClientesEnCombo() {
        cbClienteDocumento.getItems().clear();
        List<Cliente> clientes = clienteDAO.listarClientes();
        if (clientes != null) {
            for (Cliente c : clientes) {
                cbClienteDocumento.getItems().add(c.getDocumento() + " - " + c.getNombre() + " " + c.getApellido());
            }
        }
    }

    private void cargarDatosTabla() {
        try {
            var props = propiedadController.listarPropiedad();
            if (props != null) {
                setData(FXCollections.observableArrayList(props));
            }
        } catch (Exception e) {
            System.err.println("Error al cargar propiedades: " + e.getMessage());
        }
    }

    private void guardarPropiedad() {
        if (txtDireccion.getText().trim().length() < 5) {
            UIValidationUtils.advertencia("La dirección debe tener al menos 5 caracteres."); return;
        }
        BigDecimal area = UIValidationUtils.decimalPositivo(txtM2.getText());
        Integer habitaciones = UIValidationUtils.enteroEnRango(txtHabitaciones.getText(), 1, 100);
        Integer banos = UIValidationUtils.enteroEnRango(txtBanos.getText(), 1, 50);
        BigDecimal valor = UIValidationUtils.decimalPositivo(txtValorEstimado.getText());
        if (area == null) { UIValidationUtils.advertencia("El área debe ser mayor que cero."); return; }
        if (habitaciones == null) { UIValidationUtils.advertencia("Las habitaciones deben estar entre 1 y 100."); return; }
        if (banos == null) { UIValidationUtils.advertencia("Los baños deben estar entre 1 y 50."); return; }
        if (valor == null) { UIValidationUtils.advertencia("El valor estimado debe ser mayor que cero."); return; }
        
        String clienteSel = cbClienteDocumento.getValue();
        String docCliente = clienteSel.split(" - ")[0];

        Propiedad p = new Propiedad();
        if (!txtIdPropiedad.getText().equals("Automático")) {
            p.setIdPropiedad(Integer.parseInt(txtIdPropiedad.getText().trim()));
        }
        p.setDireccion(txtDireccion.getText().trim());
        p.setCiudad(cbCiudad.getValue() != null ? cbCiudad.getValue() : "");
        p.setBarrio(txtBarrio.getText().trim());
        p.setTipo(cbTipo.getValue());
        p.setM2(area.doubleValue());
        p.setHabitaciones(habitaciones);
        p.setBanos(banos);
        p.setEstrato(cbEstrato.getValue() != null ? Integer.parseInt(cbEstrato.getValue()) : 1);
        p.setEstado(cbEstado.getValue());
        p.setAmoblada("Sí".equalsIgnoreCase(cbAmoblada.getValue()));
        p.setObjetivo(cbObjetivo.getValue());
        p.setValorEstimado(valor.longValue());
        p.setClienteDocumento(docCliente);

        boolean exito;
        if (txtIdPropiedad.getText().equals("Automático")) {
            exito = propiedadController.insertarPropiedad(p);
        } else {
            exito = propiedadController.actualizarPropiedad(p);
        }

        if (exito) {
            formStage.close();
            cargarDatosTabla();
            UIValidationUtils.exito("Propiedad guardada correctamente.");
        } else {
            UIValidationUtils.error("No se pudo guardar la propiedad. Verifique los datos de conexión.");
        }
    }

    private void eliminarPropiedad(Propiedad p) {
        if (!UIValidationUtils.confirmarEliminacion("la propiedad en " + p.getDireccion())) return;
        if (propiedadController.eliminarPropiedad(p.getIdPropiedad())) {
            cargarDatosTabla();
            UIValidationUtils.exito("Propiedad eliminada correctamente.");
        } else {
            UIValidationUtils.error("No se pudo eliminar la propiedad. Verifique si tiene proyectos asociados.");
        }
    }
}
