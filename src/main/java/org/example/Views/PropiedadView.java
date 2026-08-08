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
import org.example.Model.DAO.ClienteDAO;
import org.example.Model.DAO.PropiedadDAO;
import org.example.Model.Entity.Cliente;
import org.example.Model.Entity.Propiedad;

import java.math.BigDecimal;
import java.util.List;

public class PropiedadView extends GenericCrudView<Propiedad> {

    private final PropiedadController propiedadController;
    private final ClienteDAO clienteDAO;

    private TextField txtIdPropiedad;
    private TextField txtDireccion;
    private ComboBox<String> cbProvincia;
    private ComboBox<String> cbCiudad;
    private TextField txtBarrio;
    private ComboBox<String> cbTipo;
    private TextField txtM2;
    private TextField txtHabitaciones;
    private TextField txtBanos;
    private ComboBox<String> cbEstrato;
    private ComboBox<String> cbEstado;
    private ComboBox<String> cbAmoblada;
    private ComboBox<String> cbObjetivo;
    private TextField txtValorEstimado;
    private ComboBox<String> cbClienteDocumento;

    private Stage formStage;
    private List<Cliente> listClientes;

    public PropiedadView() {
        super("Gestión de Propiedades", "Ver, buscar y administrar inmuebles");
        this.propiedadController = new PropiedadController(new PropiedadDAO());
        this.clienteDAO = new ClienteDAO();

        setupColumns();
        setupActions();
        cargarClientes();
        crearDialogoFormulario();
        cargarDatosTabla();
    }

    private void setupColumns() {
        addColumn("DIRECCIÓN", "direccion");
        addColumn("CIUDAD", "ciudad");
        addColumn("TIPO", "tipo");
        addColumn("ESTADO", "estado");
        addColumn("DOC. PROPIETARIO", "clienteDocumento");
    }

    private void setupActions() {
        setActions(
            () -> mostrarDialogoFormulario(null),
            prop -> mostrarDialogoFormulario(prop),
            prop -> eliminarPropiedad(prop)
        );
    }

    @Override
    protected boolean matchItem(Propiedad item, String lowerCaseFilter) {
        if (item.getDireccion().toLowerCase().contains(lowerCaseFilter)) return true;
        if (item.getCiudad().toLowerCase().contains(lowerCaseFilter)) return true;
        if (item.getTipo().toLowerCase().contains(lowerCaseFilter)) return true;
        return false;
    }

    private void cargarClientes() {
        listClientes = clienteDAO.listarClientes();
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
        txtBarrio = new TextField();
        cbTipo = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.TIPOS_PROPIEDAD));
        txtM2 = new TextField();
        txtHabitaciones = new TextField();
        txtBanos = new TextField();
        cbEstrato = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.ESTRATOS));
        cbEstado = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.ESTADOS_PROPIEDAD));
        cbAmoblada = new ComboBox<>(FXCollections.observableArrayList("SI", "NO"));
        cbObjetivo = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.OBJETIVOS_PROPIEDAD));
        txtValorEstimado = new TextField();
        
        cbClienteDocumento = new ComboBox<>();
        if (listClientes != null) {
            for (Cliente c : listClientes) {
                cbClienteDocumento.getItems().add(c.getDocumento() + " - " + c.getNombre() + " " + c.getApellido());
            }
        }

        int row = 0;
        addFormField(grid, "ID Propiedad:", txtIdPropiedad, row++);
        addFormField(grid, "Propietario:", cbClienteDocumento, row++);
        addFormField(grid, "Provincia:", cbProvincia, row++);
        addFormField(grid, "Ciudad:", cbCiudad, row++);
        addFormField(grid, "Dirección:", txtDireccion, row++);
        addFormField(grid, "Barrio:", txtBarrio, row++);
        addFormField(grid, "Tipo:", cbTipo, row++);
        addFormField(grid, "Área (M2):", txtM2, row++);
        addFormField(grid, "Habitaciones:", txtHabitaciones, row++);
        addFormField(grid, "Baños:", txtBanos, row++);
        addFormField(grid, "Estrato:", cbEstrato, row++);
        addFormField(grid, "Estado:", cbEstado, row++);
        addFormField(grid, "Amoblada:", cbAmoblada, row++);
        addFormField(grid, "Objetivo:", cbObjetivo, row++);
        addFormField(grid, "Valor Estimado:", txtValorEstimado, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarPropiedad());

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
            txtIdPropiedad.setEditable(false);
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
            cbAmoblada.setValue(p.isAmoblada() ? "SI" : "NO");
            cbObjetivo.setValue(p.getObjetivo());
            txtValorEstimado.setText(String.valueOf(p.getValorEstimado()));
            seleccionarClienteEnCombo(p.getClienteDocumento());
        } else {
            txtIdPropiedad.setEditable(true);
            txtIdPropiedad.clear();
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
    
    private void seleccionarClienteEnCombo(String documento) {
        if (documento == null) return;
        for (String item : cbClienteDocumento.getItems()) {
            if (item.startsWith(documento)) {
                cbClienteDocumento.setValue(item);
                return;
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
        if (txtDireccion.getText().trim().isEmpty() || cbClienteDocumento.getValue() == null) {
            new Alert(Alert.AlertType.WARNING, "Complete los campos obligatorios.").showAndWait();
            return;
        }
        
        String clienteSel = cbClienteDocumento.getValue();
        String docCliente = clienteSel.split(" - ")[0];

        Propiedad p = new Propiedad();
        if (!txtIdPropiedad.getText().trim().isEmpty()) {
            p.setIdPropiedad(Integer.parseInt(txtIdPropiedad.getText().trim()));
        }
        p.setDireccion(txtDireccion.getText().trim());
        p.setCiudad(cbCiudad.getValue() != null ? cbCiudad.getValue() : "");
        p.setBarrio(txtBarrio.getText().trim());
        p.setTipo(cbTipo.getValue());
        p.setM2(txtM2.getText().trim().isEmpty() ? 0.0 : Double.parseDouble(txtM2.getText().trim()));
        p.setHabitaciones(txtHabitaciones.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtHabitaciones.getText().trim()));
        p.setBanos(txtBanos.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtBanos.getText().trim()));
        p.setEstrato(cbEstrato.getValue() != null ? Integer.parseInt(cbEstrato.getValue()) : 1);
        p.setEstado(cbEstado.getValue());
        p.setAmoblada(cbAmoblada.getValue().equals("SI"));
        p.setObjetivo(cbObjetivo.getValue());
        try {
            p.setValorEstimado(Long.parseLong(txtValorEstimado.getText().trim()));
        } catch(Exception e) { p.setValorEstimado(0L); }
        p.setClienteDocumento(docCliente);

        boolean exito;
        if (txtIdPropiedad.isEditable() || p.getIdPropiedad() == 0) {
            exito = propiedadController.insertarPropiedad(p);
        } else {
            exito = propiedadController.actualizarPropiedad(p);
        }

        if (exito) {
            formStage.close();
            cargarDatosTabla();
        } else {
            new Alert(Alert.AlertType.ERROR, "Error al guardar.").showAndWait();
        }
    }

    private void eliminarPropiedad(Propiedad p) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar la propiedad " + p.getDireccion() + "?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                if (propiedadController.eliminarPropiedad(p.getIdPropiedad())) {
                    cargarDatosTabla();
                } else {
                    new Alert(Alert.AlertType.ERROR, "No se pudo eliminar.").showAndWait();
                }
            }
        });
    }
}
