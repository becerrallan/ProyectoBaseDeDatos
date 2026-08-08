package org.example.Views;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import org.example.Controller.TransaccionController;
import org.example.Model.DAO.DisenadoraDAO;
import org.example.Model.DAO.PropiedadDAO;
import org.example.Model.DAO.ServicioDAO;
import org.example.Model.Entity.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RegistroProyectoView extends ScrollPane {

    private final TransaccionController transaccionController;

    // --- Componentes Sección 1: Proyecto ---
    private TextField txtCodigo;
    private ComboBox<String> cbPropiedad;
    private ComboBox<String> cbDisenadora;
    private DatePicker dpFechaSolicitud;
    private DatePicker dpFechaVisita;
    private DatePicker dpFechaInicio;
    private DatePicker dpFechaFin;
    private ComboBox<String> cbEstadoProyecto;
    private TextField txtPresupuesto;
    private TextField txtCostoFinal;
    private ComboBox<String> cbPrioridad;
    private TextField txtObservaciones;

    // --- Componentes Sección 2: Servicios ---
    private ComboBox<String> cbServicioAdd;
    private TextField txtCostoServicioAdd;
    private DatePicker dpFechaServicioAdd;
    private TableView<ProyectoServicioTablaItem> tableServicios;
    private Button btnAddServicio;
    private Button btnRemoveServicio;

    // --- Componentes Sección 3: Pago Inicial ---
    private TextField txtNumeroFactura;
    private TextField txtMontoPago;
    private ComboBox<String> cbMetodoPago;
    private DatePicker dpFechaPago;
    private ComboBox<String> cbTipoPago;
    private ComboBox<String> cbEstadoPago;

    private Button btnRegistrarTodo;

    public RegistroProyectoView() {
        this.transaccionController = new TransaccionController();
        initUI();
        cargarDatosDinamicos();
    }

    private void initUI() {
        setFitToWidth(true);
        setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(25));
        mainContainer.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 16;");

        // Título de la vista
        VBox titleBox = new VBox(5);
        Label lblTitle = new Label("Registro Integral de Nuevo Proyecto (Transacción)");
        lblTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1f2937;");
        Label lblSubtitle = new Label("Creación de proyecto, servicios asociados y pago anticipado");
        lblSubtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #6b7280;");
        titleBox.getChildren().addAll(lblTitle, lblSubtitle);

        mainContainer.getChildren().add(titleBox);
        mainContainer.getChildren().add(createProyectoSection());
        mainContainer.getChildren().add(createServiciosSection());
        mainContainer.getChildren().add(createPagoSection());

        // Botón final
        HBox bottomBox = new HBox();
        bottomBox.setPadding(new Insets(20, 0, 0, 0));
        bottomBox.setStyle("-fx-alignment: center-right;");
        
        btnRegistrarTodo = new Button("Registrar Proyecto Completo");
        btnRegistrarTodo.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 20 10 20; -fx-background-radius: 10;");
        btnRegistrarTodo.setOnAction(e -> ejecutarTransaccion());
        bottomBox.getChildren().add(btnRegistrarTodo);

        mainContainer.getChildren().add(bottomBox);
        setContent(mainContainer);
    }

    private VBox createProyectoSection() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(15));
        box.setStyle("-fx-border-color: #e5e7eb; -fx-border-radius: 8;");
        
        Label lblTitle = new Label("1. Datos del Proyecto");
        lblTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        box.getChildren().add(lblTitle);

        GridPane grid = new GridPane();
        grid.setVgap(10);
        grid.setHgap(20);

        txtCodigo = new TextField();
        cbPropiedad = new ComboBox<>();
        cbDisenadora = new ComboBox<>();
        dpFechaSolicitud = new DatePicker();
        dpFechaVisita = new DatePicker();
        dpFechaInicio = new DatePicker();
        dpFechaFin = new DatePicker();
        cbEstadoProyecto = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.ESTADOS_PROYECTO));
        txtPresupuesto = new TextField();
        txtCostoFinal = new TextField();
        cbPrioridad = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.PRIORIDADES_PROYECTO));
        txtObservaciones = new TextField();

        addGridRow(grid, 0, "Código Proyecto:", txtCodigo, "Propiedad:", cbPropiedad);
        addGridRow(grid, 1, "Diseñadora:", cbDisenadora, "Estado:", cbEstadoProyecto);
        addGridRow(grid, 2, "Presupuesto:", txtPresupuesto, "Costo Final:", txtCostoFinal);
        addGridRow(grid, 3, "F. Solicitud:", dpFechaSolicitud, "F. Inicio:", dpFechaInicio);
        addGridRow(grid, 4, "Prioridad:", cbPrioridad, "Observaciones:", txtObservaciones);

        box.getChildren().add(grid);
        return box;
    }

    private VBox createServiciosSection() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(15));
        box.setStyle("-fx-border-color: #e5e7eb; -fx-border-radius: 8;");
        
        Label lblTitle = new Label("2. Servicios del Proyecto");
        lblTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        box.getChildren().add(lblTitle);

        HBox addBox = new HBox(15);
        addBox.setStyle("-fx-alignment: center-left;");
        
        cbServicioAdd = new ComboBox<>();
        txtCostoServicioAdd = new TextField();
        txtCostoServicioAdd.setPrefWidth(100);
        dpFechaServicioAdd = new DatePicker();
        dpFechaServicioAdd.setPrefWidth(130);
        
        btnAddServicio = new Button("Añadir a lista");
        btnAddServicio.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnAddServicio.setOnAction(e -> agregarServicioATabla());

        addBox.getChildren().addAll(
            new Label("Servicio:"), cbServicioAdd,
            new Label("Costo:"), txtCostoServicioAdd,
            new Label("F. Ejecución:"), dpFechaServicioAdd,
            btnAddServicio
        );
        box.getChildren().add(addBox);

        tableServicios = new TableView<>();
        tableServicios.setPrefHeight(150);
        
        TableColumn<ProyectoServicioTablaItem, String> colId = new TableColumn<>("ID Servicio");
        colId.setCellValueFactory(new PropertyValueFactory<>("idServicio"));
        
        TableColumn<ProyectoServicioTablaItem, String> colNombre = new TableColumn<>("Servicio");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreServicio"));
        
        TableColumn<ProyectoServicioTablaItem, String> colCosto = new TableColumn<>("Costo");
        colCosto.setCellValueFactory(new PropertyValueFactory<>("costo"));
        
        TableColumn<ProyectoServicioTablaItem, String> colFecha = new TableColumn<>("F. Ejecución");
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaEjecucion"));

        tableServicios.getColumns().addAll(colId, colNombre, colCosto, colFecha);
        tableServicios.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        box.getChildren().add(tableServicios);

        HBox removeBox = new HBox();
        removeBox.setStyle("-fx-alignment: center-right;");
        btnRemoveServicio = new Button("Quitar seleccionado");
        btnRemoveServicio.setOnAction(e -> {
            ProyectoServicioTablaItem selected = tableServicios.getSelectionModel().getSelectedItem();
            if (selected != null) {
                tableServicios.getItems().remove(selected);
            }
        });
        removeBox.getChildren().add(btnRemoveServicio);
        box.getChildren().add(removeBox);

        return box;
    }

    private VBox createPagoSection() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(15));
        box.setStyle("-fx-border-color: #e5e7eb; -fx-border-radius: 8;");
        
        Label lblTitle = new Label("3. Pago Inicial (Anticipo)");
        lblTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        box.getChildren().add(lblTitle);

        GridPane grid = new GridPane();
        grid.setVgap(10);
        grid.setHgap(20);

        txtNumeroFactura = new TextField();
        txtMontoPago = new TextField();
        cbMetodoPago = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.METODOS_PAGO));
        dpFechaPago = new DatePicker();
        
        cbTipoPago = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.TIPOS_PAGO));
        cbTipoPago.setValue("Anticipo");
        
        cbEstadoPago = new ComboBox<>(FXCollections.observableArrayList(OpcionesFormulario.ESTADOS_PAGO));
        cbEstadoPago.setValue("Pagado");

        addGridRow(grid, 0, "Nº Factura / Recibo:", txtNumeroFactura, "Monto:", txtMontoPago);
        addGridRow(grid, 1, "Método Pago:", cbMetodoPago, "Fecha Pago:", dpFechaPago);
        addGridRow(grid, 2, "Tipo Pago:", cbTipoPago, "Estado:", cbEstadoPago);

        box.getChildren().add(grid);
        return box;
    }

    private void addGridRow(GridPane grid, int row, String lbl1, Control ctrl1, String lbl2, Control ctrl2) {
        ctrl1.setPrefWidth(200);
        if (ctrl2 != null) ctrl2.setPrefWidth(200);
        
        Label l1 = new Label(lbl1);
        l1.setMinWidth(120);
        grid.add(l1, 0, row);
        grid.add(ctrl1, 1, row);
        
        if (lbl2 != null && ctrl2 != null) {
            Label l2 = new Label(lbl2);
            l2.setMinWidth(120);
            grid.add(l2, 2, row);
            grid.add(ctrl2, 3, row);
        }
    }

    private void cargarDatosDinamicos() {
        PropiedadDAO propDao = new PropiedadDAO();
        try {
            List<Propiedad> props = propDao.listarPropiedades();
            if(props != null) {
                for(Propiedad p : props) {
                    cbPropiedad.getItems().add(p.getIdPropiedad() + " - " + p.getDireccion());
                }
            }
        } catch (Exception e) {}

        DisenadoraDAO disDao = new DisenadoraDAO();
        try {
            List<Disenadora> dis = disDao.listarDisenadoras();
            if(dis != null) {
                for(Disenadora d : dis) {
                    cbDisenadora.getItems().add(d.getDocumento() + " - " + d.getNombre() + " " + d.getApellido());
                }
            }
        } catch (Exception e) {}

        ServicioDAO servDao = new ServicioDAO();
        try {
            List<Servicio> servs = servDao.listarServicios();
            if(servs != null) {
                for(Servicio s : servs) {
                    cbServicioAdd.getItems().add(s.getIdServicio() + " - " + s.getNombre());
                }
            }
        } catch (Exception e) {}
    }

    private void agregarServicioATabla() {
        if (cbServicioAdd.getValue() == null || txtCostoServicioAdd.getText().trim().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Seleccione un servicio y asigne un costo.").showAndWait();
            return;
        }

        String itemServicio = cbServicioAdd.getValue();
        String idServicioStr = itemServicio.split(" - ")[0];
        String nombreServicio = itemServicio.split(" - ")[1];
        String costo = txtCostoServicioAdd.getText().trim();
        LocalDate fecha = dpFechaServicioAdd.getValue();

        ProyectoServicioTablaItem item = new ProyectoServicioTablaItem(
            idServicioStr, nombreServicio, costo, fecha != null ? fecha.toString() : ""
        );
        tableServicios.getItems().add(item);
        
        txtCostoServicioAdd.clear();
        dpFechaServicioAdd.setValue(null);
    }

    private void ejecutarTransaccion() {
        if (txtCodigo.getText().trim().isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "El código del proyecto es obligatorio.").showAndWait();
            return;
        }
        if (tableServicios.getItems().isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Debe añadir al menos un servicio a la tabla.").showAndWait();
            return;
        }
        if (txtMontoPago.getText().trim().isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Debe ingresar el monto del pago inicial.").showAndWait();
            return;
        }

        // 1. CONSTRUIR PROYECTO
        String codPropStr = cbPropiedad.getValue() != null ? cbPropiedad.getValue().split(" - ")[0] : "0";
        String docDisStr = cbDisenadora.getValue() != null ? cbDisenadora.getValue().split(" - ")[0] : "";
        
        BigDecimal presupuesto = txtPresupuesto.getText().trim().isEmpty() ? BigDecimal.ZERO : new BigDecimal(txtPresupuesto.getText().trim());
        BigDecimal costoF = txtCostoFinal.getText().trim().isEmpty() ? BigDecimal.ZERO : new BigDecimal(txtCostoFinal.getText().trim());

        Proyecto p = new Proyecto();
        p.setCodigo(txtCodigo.getText().trim());
        p.setIdPropiedad(Integer.parseInt(codPropStr));
        p.setDisenadoraDocumento(docDisStr);
        p.setFechaSolicitud(dpFechaSolicitud.getValue());
        p.setFechaVisita(dpFechaVisita.getValue());
        p.setFechaInicio(dpFechaInicio.getValue());
        p.setFechaFin(dpFechaFin.getValue());
        p.setEstado(cbEstadoProyecto.getValue() != null ? cbEstadoProyecto.getValue() : "");
        p.setPresupuesto(presupuesto);
        p.setCostoFinal(costoF);
        p.setPrioridad(cbPrioridad.getValue() != null ? cbPrioridad.getValue() : "");
        p.setObservaciones(txtObservaciones.getText().trim());

        // 2. CONSTRUIR LISTA DE SERVICIOS
        List<ProyectoServicio> serviciosList = new ArrayList<>();
        for (ProyectoServicioTablaItem item : tableServicios.getItems()) {
            int idServ = Integer.parseInt(item.getIdServicio());
            BigDecimal costoServ = new BigDecimal(item.getCosto());
            String fechaStr = item.getFechaEjecucion();
            LocalDate fechaEjecucion = fechaStr.isEmpty() ? null : LocalDate.parse(fechaStr);
            
            ProyectoServicio ps = new ProyectoServicio();
            ps.setIdServicio(idServ);
            ps.setCosto(costoServ);
            ps.setFechaEjecucion(fechaEjecucion);
            ps.setEstado("Pendiente"); 
            serviciosList.add(ps);
        }

        // 3. CONSTRUIR PAGO INICIAL
        Pago pago = new Pago();
        pago.setNumeroFactura(txtNumeroFactura.getText().trim());
        pago.setMonto(new BigDecimal(txtMontoPago.getText().trim()));
        pago.setMetodo(cbMetodoPago.getValue() != null ? cbMetodoPago.getValue() : "");
        pago.setFecha(dpFechaPago.getValue());
        pago.setTipo(cbTipoPago.getValue() != null ? cbTipoPago.getValue() : "");
        pago.setEstado(cbEstadoPago.getValue() != null ? cbEstadoPago.getValue() : "");

        boolean exito = transaccionController.registrarProyectoCompleto(p, serviciosList, pago);

        if (exito) {
            new Alert(Alert.AlertType.INFORMATION, "¡TRANSACCIÓN EXITOSA!\nEl Proyecto, sus Servicios y el Pago Inicial se registraron correctamente.").showAndWait();
            limpiarTodo();
        } else {
            new Alert(Alert.AlertType.ERROR, "FALLÓ LA TRANSACCIÓN.\nSe ha realizado un ROLLBACK automático. Ningún dato fue guardado.").showAndWait();
        }
    }
    
    private void limpiarTodo() {
        txtCodigo.clear();
        txtPresupuesto.clear();
        txtCostoFinal.clear();
        txtObservaciones.clear();
        dpFechaSolicitud.setValue(null);
        dpFechaVisita.setValue(null);
        dpFechaInicio.setValue(null);
        dpFechaFin.setValue(null);
        tableServicios.getItems().clear();
        txtNumeroFactura.clear();
        txtMontoPago.clear();
        dpFechaPago.setValue(null);
    }

    public static class ProyectoServicioTablaItem {
        private String idServicio;
        private String nombreServicio;
        private String costo;
        private String fechaEjecucion;

        public ProyectoServicioTablaItem(String idServicio, String nombreServicio, String costo, String fechaEjecucion) {
            this.idServicio = idServicio;
            this.nombreServicio = nombreServicio;
            this.costo = costo;
            this.fechaEjecucion = fechaEjecucion;
        }

        public String getIdServicio() { return idServicio; }
        public String getNombreServicio() { return nombreServicio; }
        public String getCosto() { return costo; }
        public String getFechaEjecucion() { return fechaEjecucion; }
    }
}
