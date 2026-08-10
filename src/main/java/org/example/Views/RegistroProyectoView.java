package org.example.Views;

import javafx.collections.FXCollections;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import org.example.Controller.TransaccionController;
import org.example.Model.DAO.DisenadoraDAO;
import org.example.Model.DAO.PropiedadDAO;
import org.example.Model.DAO.ServicioDAO;
import org.example.Model.Entity.*;
import org.example.Model.Entity.enums.*;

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
    private ComboBox<EstadoProyecto> cbEstadoProyecto;
    private TextField txtPresupuesto;
    private TextField txtCostoFinal;
    private ComboBox<PrioridadProyecto> cbPrioridad;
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
    private ComboBox<MetodoPago> cbMetodoPago;
    private DatePicker dpFechaPago;
    private ComboBox<TipoPago> cbTipoPago;
    private ComboBox<EstadoPago> cbEstadoPago;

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
        btnRegistrarTodo.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !UIValidationUtils.identificadorValido(txtCodigo.getText(), 3, 20)
                        || cbPropiedad.getValue() == null
                        || cbDisenadora.getValue() == null
                        || dpFechaSolicitud.getValue() == null
                        || cbEstadoProyecto.getValue() == null
                        || UIValidationUtils.decimalPositivo(txtPresupuesto.getText()) == null
                        || (!txtCostoFinal.getText().isBlank()
                            && UIValidationUtils.decimalPositivo(txtCostoFinal.getText()) == null)
                        || !UIValidationUtils.fechasEnOrden(dpFechaSolicitud.getValue(), dpFechaVisita.getValue(),
                            dpFechaInicio.getValue(), dpFechaFin.getValue())
                        || cbPrioridad.getValue() == null
                        || tableServicios.getItems().isEmpty()
                        || !UIValidationUtils.identificadorValido(txtNumeroFactura.getText(), 3, 20)
                        || UIValidationUtils.decimalPositivo(txtMontoPago.getText()) == null
                        || cbMetodoPago.getValue() == null
                        || dpFechaPago.getValue() == null
                        || dpFechaPago.getValue().isAfter(LocalDate.now())
                        || cbTipoPago.getValue() == null
                        || cbEstadoPago.getValue() == null,
                txtCodigo.textProperty(), cbPropiedad.valueProperty(), cbDisenadora.valueProperty(),
                dpFechaSolicitud.valueProperty(), cbEstadoProyecto.valueProperty(), txtPresupuesto.textProperty(),
                txtCostoFinal.textProperty(), dpFechaVisita.valueProperty(), dpFechaInicio.valueProperty(),
                dpFechaFin.valueProperty(), cbPrioridad.valueProperty(), tableServicios.getItems(), txtNumeroFactura.textProperty(),
                txtMontoPago.textProperty(), cbMetodoPago.valueProperty(), dpFechaPago.valueProperty(),
                cbTipoPago.valueProperty(), cbEstadoPago.valueProperty()));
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
        cbEstadoProyecto = new ComboBox<>(FXCollections.observableArrayList(EstadoProyecto.values()));
        txtPresupuesto = new TextField();
        txtCostoFinal = new TextField();
        cbPrioridad = new ComboBox<>(FXCollections.observableArrayList(PrioridadProyecto.values()));
        txtObservaciones = new TextField();

        UIValidationUtils.ejemplo(txtCodigo, "Ej.: PROY-2026-001");
        UIValidationUtils.ejemplo(txtPresupuesto, "Ej.: 5000,00");
        UIValidationUtils.ejemplo(txtCostoFinal, "Ej.: 4750,00 (opcional)");
        UIValidationUtils.ejemplo(txtObservaciones, "Ej.: Preparar vivienda para venta");
        UIValidationUtils.limitarTexto(txtCodigo, 20);
        UIValidationUtils.soloDecimales(txtPresupuesto, 13, 2);
        UIValidationUtils.soloDecimales(txtCostoFinal, 13, 2);
        UIValidationUtils.limitarTexto(txtObservaciones, 500);

        addGridRow(grid, 0, "Código Proyecto *:", txtCodigo, "Propiedad *:", cbPropiedad);
        addGridRow(grid, 1, "Diseñadora *:", cbDisenadora, "Estado *:", cbEstadoProyecto);
        addGridRow(grid, 2, "Presupuesto *:", txtPresupuesto, "Costo Final:", txtCostoFinal);
        addGridRow(grid, 3, "F. Solicitud *:", dpFechaSolicitud, "F. Visita:", dpFechaVisita);
        addGridRow(grid, 4, "F. Inicio:", dpFechaInicio, "F. Fin:", dpFechaFin);
        addGridRow(grid, 5, "Prioridad *:", cbPrioridad, "Observaciones:", txtObservaciones);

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
        UIValidationUtils.ejemplo(txtCostoServicioAdd, "Ej.: 350,00");
        UIValidationUtils.soloDecimales(txtCostoServicioAdd, 10, 2);
        
        btnAddServicio = new Button("Añadir a lista");
        btnAddServicio.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnAddServicio.setOnAction(e -> agregarServicioATabla());
        UIValidationUtils.desactivarSiInvalido(btnAddServicio, () ->
                        cbServicioAdd.getValue() != null
                        && UIValidationUtils.decimalPositivo(txtCostoServicioAdd.getText()) != null
                        && dpFechaServicioAdd.getValue() != null
                        && UIValidationUtils.fechasEnOrden(dpFechaSolicitud.getValue(), dpFechaServicioAdd.getValue(),
                                dpFechaFin.getValue()),
                cbServicioAdd.valueProperty(),
                txtCostoServicioAdd.textProperty(), dpFechaServicioAdd.valueProperty());

        addBox.getChildren().addAll(
            new Label("Servicio *:"), cbServicioAdd,
            new Label("Costo *:"), txtCostoServicioAdd,
            new Label("F. Ejecución *:"), dpFechaServicioAdd,
            btnAddServicio
        );
        box.getChildren().add(addBox);

        tableServicios = new TableView<>();
        tableServicios.setPrefHeight(150);
        
        TableColumn<ProyectoServicioTablaItem, String> colId = new TableColumn<>("ID Servicio");
        colId.setCellValueFactory(new PropertyValueFactory<>("idServicio"));
        
        TableColumn<ProyectoServicioTablaItem, String> colNombre = new TableColumn<>("Servicio");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreServicio"));
        
        TableColumn<ProyectoServicioTablaItem, BigDecimal> colCosto = new TableColumn<>("Costo");
        colCosto.setCellValueFactory(new PropertyValueFactory<>("costo"));
        colCosto.setCellFactory(column -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty ? null : UIValidationUtils.formatearMoneda(value));
            }
        });
        
        TableColumn<ProyectoServicioTablaItem, LocalDate> colFecha = new TableColumn<>("F. Ejecución");
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaEjecucion"));
        colFecha.setCellFactory(column -> new TableCell<>() {
            @Override protected void updateItem(LocalDate value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty ? null : UIValidationUtils.formatearFecha(value));
            }
        });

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
        cbMetodoPago = new ComboBox<>(FXCollections.observableArrayList(MetodoPago.values()));
        dpFechaPago = new DatePicker();
        
        cbTipoPago = new ComboBox<>(FXCollections.observableArrayList(TipoPago.values()));
        cbTipoPago.setValue(TipoPago.Anticipo);
        
        cbEstadoPago = new ComboBox<>(FXCollections.observableArrayList(EstadoPago.values()));
        cbEstadoPago.setValue(EstadoPago.PAGADO);

        UIValidationUtils.ejemplo(txtNumeroFactura, "Ej.: FAC-2026-001");
        UIValidationUtils.ejemplo(txtMontoPago, "Ej.: 1000,00");
        UIValidationUtils.limitarTexto(txtNumeroFactura, 20);
        UIValidationUtils.soloDecimales(txtMontoPago, 13, 2);

        addGridRow(grid, 0, "Nº Factura / Recibo *:", txtNumeroFactura, "Monto *:", txtMontoPago);
        addGridRow(grid, 1, "Método Pago *:", cbMetodoPago, "Fecha Pago *:", dpFechaPago);
        addGridRow(grid, 2, "Tipo Pago *:", cbTipoPago, "Estado *:", cbEstadoPago);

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
            List<Propiedad> props = propDao.listarPropiedad();
            if(props != null) {
                for(Propiedad p : props) {
                    cbPropiedad.getItems().add(p.getIdPropiedad() + " - " + p.getDireccion());
                }
            }
        } catch (Exception e) {
            UIValidationUtils.error("No se pudieron cargar las propiedades: " + e.getMessage());
        }

        DisenadoraDAO disDao = new DisenadoraDAO();
        try {
            List<Disenadora> dis = disDao.listarDisenadoras();
            if(dis != null) {
                for(Disenadora d : dis) {
                    cbDisenadora.getItems().add(d.getDocumento() + " - " + d.getNombre() + " " + d.getApellido());
                }
            }
        } catch (Exception e) {
            UIValidationUtils.error("No se pudieron cargar las diseñadoras: " + e.getMessage());
        }

        ServicioDAO servDao = new ServicioDAO();
        try {
            List<Servicio> servs = servDao.listarServicios();
            if(servs != null) {
                for(Servicio s : servs) {
                    cbServicioAdd.getItems().add(s.getIdServicio() + " - " + s.getNombre());
                }
            }
        } catch (Exception e) {
            UIValidationUtils.error("No se pudieron cargar los servicios: " + e.getMessage());
        }

        cbPropiedad.getSelectionModel().selectFirst();
        cbDisenadora.getSelectionModel().selectFirst();
        cbServicioAdd.getSelectionModel().selectFirst();
        cbEstadoProyecto.getSelectionModel().selectFirst();
        cbPrioridad.getSelectionModel().selectFirst();
        cbMetodoPago.getSelectionModel().selectFirst();
        dpFechaSolicitud.setValue(LocalDate.now());
        dpFechaServicioAdd.setValue(LocalDate.now());
        dpFechaPago.setValue(LocalDate.now());
    }

    private void agregarServicioATabla() {
        String itemServicio = cbServicioAdd.getValue();
        String idServicioStr = itemServicio.split(" - ")[0];
        String nombreServicio = itemServicio.split(" - ")[1];
        BigDecimal costo = UIValidationUtils.decimalPositivo(txtCostoServicioAdd.getText());
        LocalDate fecha = dpFechaServicioAdd.getValue();

        if (costo == null) {
            UIValidationUtils.advertencia("El costo del servicio debe ser mayor que cero.");
            return;
        }
        boolean repetido = tableServicios.getItems().stream()
                .anyMatch(item -> item.getIdServicio().equals(idServicioStr));
        if (repetido) {
            UIValidationUtils.advertencia("Ese servicio ya fue agregado al proyecto.");
            return;
        }
        if (!UIValidationUtils.fechasEnOrden(dpFechaSolicitud.getValue(), fecha, dpFechaFin.getValue())) {
            UIValidationUtils.advertencia("La fecha del servicio debe estar dentro del periodo del proyecto.");
            return;
        }

        ProyectoServicioTablaItem item = new ProyectoServicioTablaItem(
            idServicioStr, nombreServicio, costo, fecha
        );
        tableServicios.getItems().add(item);
        
        txtCostoServicioAdd.clear();
        dpFechaServicioAdd.setValue(dpFechaInicio.getValue() != null ? dpFechaInicio.getValue() : LocalDate.now());
    }

    private void ejecutarTransaccion() {
        BigDecimal presupuesto = UIValidationUtils.decimalPositivo(txtPresupuesto.getText());
        BigDecimal montoPago = UIValidationUtils.decimalPositivo(txtMontoPago.getText());
        if (presupuesto == null) { UIValidationUtils.advertencia("El presupuesto debe ser mayor que cero."); return; }
        if (montoPago == null) { UIValidationUtils.advertencia("El monto del pago debe ser mayor que cero."); return; }
        if (montoPago.compareTo(presupuesto) > 0) {
            UIValidationUtils.advertencia("El pago inicial no puede superar el presupuesto del proyecto.");
            return;
        }
        if (!txtCodigo.getText().trim().matches("[A-Za-z0-9_-]{3,20}")) {
            UIValidationUtils.advertencia("El código debe tener de 3 a 20 caracteres: letras, números, guion o guion bajo.");
            return;
        }
        if (!txtNumeroFactura.getText().trim().matches("[A-Za-z0-9_-]{3,20}")) {
            UIValidationUtils.advertencia("El número de factura debe tener de 3 a 20 caracteres: letras, números, guion o guion bajo.");
            return;
        }
        if (!UIValidationUtils.fechasEnOrden(dpFechaSolicitud.getValue(), dpFechaVisita.getValue(),
                dpFechaInicio.getValue(), dpFechaFin.getValue())) {
            UIValidationUtils.advertencia("Las fechas deben cumplir: solicitud ≤ visita ≤ inicio ≤ fin.");
            return;
        }
        if (dpFechaPago.getValue().isAfter(LocalDate.now())) {
            UIValidationUtils.advertencia("La fecha del pago no puede estar en el futuro.");
            return;
        }

        BigDecimal costoF = BigDecimal.ZERO;
        if (!txtCostoFinal.getText().trim().isEmpty()) {
            try { costoF = new BigDecimal(txtCostoFinal.getText().trim().replace(',', '.')); }
            catch (NumberFormatException e) { UIValidationUtils.advertencia("El costo final no es válido."); return; }
            if (costoF.signum() < 0) { UIValidationUtils.advertencia("El costo final no puede ser negativo."); return; }
        }

        // 1. CONSTRUIR PROYECTO
        String codPropStr = cbPropiedad.getValue() != null ? cbPropiedad.getValue().split(" - ")[0] : "0";
        String docDisStr = cbDisenadora.getValue() != null ? cbDisenadora.getValue().split(" - ")[0] : "";
        
        Proyecto p = new Proyecto();
        p.setCodigo(txtCodigo.getText().trim());
        p.setIdPropiedad(Integer.parseInt(codPropStr));
        p.setDisenadoraDocumento(docDisStr);
        p.setFechaSolicitud(dpFechaSolicitud.getValue());
        p.setFechaVisita(dpFechaVisita.getValue());
        p.setFechaInicio(dpFechaInicio.getValue());
        p.setFechaFin(dpFechaFin.getValue());
        p.setEstado(cbEstadoProyecto.getValue());
        p.setPresupuesto(presupuesto);
        p.setCostoFinal(costoF);
        p.setPrioridad(cbPrioridad.getValue());
        p.setObservaciones(txtObservaciones.getText().trim());

        // 2. CONSTRUIR LISTA DE SERVICIOS
        List<ProyectoServicio> serviciosList = new ArrayList<>();
        for (ProyectoServicioTablaItem item : tableServicios.getItems()) {
            int idServ = Integer.parseInt(item.getIdServicio());
            
            ProyectoServicio ps = new ProyectoServicio();
            ps.setIdServicio(idServ);
            ps.setCosto(item.getCosto());
            ps.setFechaEjecucion(item.getFechaEjecucion());
            ps.setEstado(EstadoProyectoServicio.PENDIENTE); 
            serviciosList.add(ps);
        }

        // 3. CONSTRUIR PAGO INICIAL
        Pago pago = new Pago();
        pago.setNumeroFactura(txtNumeroFactura.getText().trim());
        pago.setMonto(montoPago);
        pago.setMetodo(cbMetodoPago.getValue());
        pago.setFecha(dpFechaPago.getValue());
        pago.setTipo(cbTipoPago.getValue());
        pago.setEstado(cbEstadoPago.getValue());

        boolean exito = transaccionController.registrarProyectoCompleto(p, serviciosList, pago);

        if (exito) {
            UIValidationUtils.exito("El proyecto, sus servicios y el pago inicial se registraron correctamente.");
            limpiarTodo();
        } else {
            UIValidationUtils.error("Falló la transacción. PostgreSQL realizó ROLLBACK y no guardó ningún dato.");
        }
    }
    
    private void limpiarTodo() {
        txtCodigo.clear();
        txtPresupuesto.clear();
        txtCostoFinal.clear();
        txtObservaciones.clear();
        dpFechaSolicitud.setValue(LocalDate.now());
        dpFechaVisita.setValue(null);
        dpFechaInicio.setValue(null);
        dpFechaFin.setValue(null);
        tableServicios.getItems().clear();
        txtNumeroFactura.clear();
        txtMontoPago.clear();
        dpFechaPago.setValue(LocalDate.now());
        dpFechaServicioAdd.setValue(LocalDate.now());
        cbEstadoProyecto.getSelectionModel().selectFirst();
        cbPrioridad.getSelectionModel().selectFirst();
        cbMetodoPago.getSelectionModel().selectFirst();
        cbTipoPago.setValue(TipoPago.Anticipo);
        cbEstadoPago.setValue(EstadoPago.PAGADO);
    }

    public static class ProyectoServicioTablaItem {
        private String idServicio;
        private String nombreServicio;
        private BigDecimal costo;
        private LocalDate fechaEjecucion;

        public ProyectoServicioTablaItem(String idServicio, String nombreServicio, BigDecimal costo, LocalDate fechaEjecucion) {
            this.idServicio = idServicio;
            this.nombreServicio = nombreServicio;
            this.costo = costo;
            this.fechaEjecucion = fechaEjecucion;
        }

        public String getIdServicio() { return idServicio; }
        public String getNombreServicio() { return nombreServicio; }
        public BigDecimal getCosto() { return costo; }
        public LocalDate getFechaEjecucion() { return fechaEjecucion; }
    }
}
