package org.example.Views;

import com.formdev.flatlaf.FlatClientProperties;
import com.github.lgooddatepicker.components.DatePicker;
import org.example.Controller.TransaccionController;
import org.example.Model.DAO.DisenadoraDAO;
import org.example.Model.DAO.PropiedadDAO;
import org.example.Model.DAO.ServicioDAO;
import org.example.Model.Entity.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RegistroProyectoView extends JPanel {

    private TransaccionController transaccionController;

    // --- Componentes Sección 1: Proyecto ---
    private JTextField txtCodigo;
    private JComboBox<String> cbPropiedad;
    private JComboBox<String> cbDisenadora;
    private DatePicker dpFechaSolicitud;
    private DatePicker dpFechaVisita;
    private DatePicker dpFechaInicio;
    private DatePicker dpFechaFin;
    private JComboBox<String> cbEstadoProyecto;
    private JTextField txtPresupuesto;
    private JTextField txtCostoFinal;
    private JComboBox<String> cbPrioridad;
    private JTextField txtObservaciones;

    // --- Componentes Sección 2: Servicios ---
    private JComboBox<String> cbServicioAdd;
    private JTextField txtCostoServicioAdd;
    private DatePicker dpFechaServicioAdd;
    private JTable tableServicios;
    private DefaultTableModel modelServicios;
    private JButton btnAddServicio;
    private JButton btnRemoveServicio;

    // --- Componentes Sección 3: Pago Inicial ---
    private JTextField txtNumeroFactura;
    private JTextField txtMontoPago;
    private JComboBox<String> cbMetodoPago;
    private DatePicker dpFechaPago;
    private JComboBox<String> cbTipoPago;
    private JComboBox<String> cbEstadoPago;

    // --- Componente Acción Principal ---
    private JButton btnRegistrarTodo;

    public RegistroProyectoView() {
        this.transaccionController = new TransaccionController();
        initUI();
        cargarDatosDinamicos();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Título de la vista
        JLabel lblTitle = new JLabel("🚀 Registro Integral de Nuevo Proyecto (Transacción)");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        add(lblTitle, BorderLayout.NORTH);

        // Contenedor principal scrollable
        JPanel mainContainer = new JPanel();
        mainContainer.setLayout(new BoxLayout(mainContainer, BoxLayout.Y_AXIS));

        mainContainer.add(createProyectoSection());
        mainContainer.add(Box.createRigidArea(new Dimension(0, 20)));
        mainContainer.add(createServiciosSection());
        mainContainer.add(Box.createRigidArea(new Dimension(0, 20)));
        mainContainer.add(createPagoSection());

        JScrollPane scrollPane = new JScrollPane(mainContainer);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        // Botón final
        JPanel panelBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRegistrarTodo = new JButton("Registrar Proyecto Completo (Ejecutar Transacción)");
        btnRegistrarTodo.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; bold: true; font: +2");
        btnRegistrarTodo.setPreferredSize(new Dimension(400, 45));
        btnRegistrarTodo.addActionListener(e -> ejecutarTransaccion());
        panelBottom.add(btnRegistrarTodo);
        add(panelBottom, BorderLayout.SOUTH);
    }

    private JPanel createProyectoSection() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(" 1. Datos del Proyecto "));
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;

        txtCodigo = new JTextField();
        cbPropiedad = new JComboBox<>();
        cbDisenadora = new JComboBox<>();
        dpFechaSolicitud = new DatePicker();
        dpFechaVisita = new DatePicker();
        dpFechaInicio = new DatePicker();
        dpFechaFin = new DatePicker();
        cbEstadoProyecto = new JComboBox<>(OpcionesFormulario.ESTADOS_PROYECTO);
        cbPrioridad = new JComboBox<>(OpcionesFormulario.PRIORIDADES_PROYECTO);
        
        txtPresupuesto = new JTextField();
        UIUtils.aplicarFiltroDecimal(txtPresupuesto);
        txtCostoFinal = new JTextField();
        UIUtils.aplicarFiltroDecimal(txtCostoFinal);
        
        txtObservaciones = new JTextField();

        // Fila 1
        gbc.gridy = 0; gbc.gridx = 0; panel.add(new JLabel("Código Proyecto:"), gbc);
        gbc.gridx = 1; panel.add(txtCodigo, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Propiedad:"), gbc);
        gbc.gridx = 3; panel.add(cbPropiedad, gbc);

        // Fila 2
        gbc.gridy = 1; gbc.gridx = 0; panel.add(new JLabel("Diseñadora:"), gbc);
        gbc.gridx = 1; panel.add(cbDisenadora, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Estado:"), gbc);
        gbc.gridx = 3; panel.add(cbEstadoProyecto, gbc);

        // Fila 3
        gbc.gridy = 2; gbc.gridx = 0; panel.add(new JLabel("Presupuesto:"), gbc);
        gbc.gridx = 1; panel.add(txtPresupuesto, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Costo Final:"), gbc);
        gbc.gridx = 3; panel.add(txtCostoFinal, gbc);

        // Fila 4
        gbc.gridy = 3; gbc.gridx = 0; panel.add(new JLabel("F. Solicitud:"), gbc);
        gbc.gridx = 1; panel.add(dpFechaSolicitud, gbc);
        gbc.gridx = 2; panel.add(new JLabel("F. Inicio:"), gbc);
        gbc.gridx = 3; panel.add(dpFechaInicio, gbc);

        // Fila 5
        gbc.gridy = 4; gbc.gridx = 0; panel.add(new JLabel("Prioridad:"), gbc);
        gbc.gridx = 1; panel.add(cbPrioridad, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Observaciones:"), gbc);
        gbc.gridx = 3; panel.add(txtObservaciones, gbc);

        return panel;
    }

    private JPanel createServiciosSection() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(" 2. Servicios del Proyecto "));
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        // Mini formulario superior para agregar a la tabla
        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cbServicioAdd = new JComboBox<>();
        
        txtCostoServicioAdd = new JTextField(8);
        UIUtils.aplicarFiltroDecimal(txtCostoServicioAdd);
        
        dpFechaServicioAdd = new DatePicker();

        btnAddServicio = new JButton("Añadir a lista");
        btnAddServicio.putClientProperty(FlatClientProperties.STYLE, "background: #3498db; foreground: #ffffff; bold: true");
        btnAddServicio.addActionListener(e -> agregarServicioATabla());

        addPanel.add(new JLabel("Servicio:")); addPanel.add(cbServicioAdd);
        addPanel.add(new JLabel("Costo:")); addPanel.add(txtCostoServicioAdd);
        addPanel.add(new JLabel("F. Ejecución:")); addPanel.add(dpFechaServicioAdd);
        addPanel.add(btnAddServicio);

        // Tabla
        String[] columnas = {"ID Servicio", "Servicio", "Costo", "F. Ejecución"};
        modelServicios = new DefaultTableModel(columnas, 0);
        tableServicios = new JTable(modelServicios);
        JScrollPane scroll = new JScrollPane(tableServicios);
        scroll.setPreferredSize(new Dimension(0, 150));

        // Botón Quitar
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRemoveServicio = new JButton("Quitar seleccionado");
        btnRemoveServicio.addActionListener(e -> {
            int row = tableServicios.getSelectedRow();
            if(row >= 0) modelServicios.removeRow(row);
        });
        actionPanel.add(btnRemoveServicio);

        panel.add(addPanel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createPagoSection() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(" 3. Pago Inicial (Anticipo) "));
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;

        txtNumeroFactura = new JTextField();
        
        txtMontoPago = new JTextField();
        UIUtils.aplicarFiltroDecimal(txtMontoPago);
        
        cbMetodoPago = new JComboBox<>(OpcionesFormulario.METODOS_PAGO);
        dpFechaPago = new DatePicker();
        cbTipoPago = new JComboBox<>(OpcionesFormulario.TIPOS_PAGO);
        cbTipoPago.setSelectedItem("Anticipo"); // Por defecto
        cbEstadoPago = new JComboBox<>(OpcionesFormulario.ESTADOS_PAGO);
        cbEstadoPago.setSelectedItem("PAGADO"); // Por defecto si se registra ahora

        // Fila 1
        gbc.gridy = 0; gbc.gridx = 0; panel.add(new JLabel("Nº Factura / Recibo:"), gbc);
        gbc.gridx = 1; panel.add(txtNumeroFactura, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Monto:"), gbc);
        gbc.gridx = 3; panel.add(txtMontoPago, gbc);

        // Fila 2
        gbc.gridy = 1; gbc.gridx = 0; panel.add(new JLabel("Método Pago:"), gbc);
        gbc.gridx = 1; panel.add(cbMetodoPago, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Fecha Pago:"), gbc);
        gbc.gridx = 3; panel.add(dpFechaPago, gbc);

        // Fila 3
        gbc.gridy = 2; gbc.gridx = 0; panel.add(new JLabel("Tipo Pago:"), gbc);
        gbc.gridx = 1; panel.add(cbTipoPago, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Estado:"), gbc);
        gbc.gridx = 3; panel.add(cbEstadoPago, gbc);

        return panel;
    }

    private void cargarDatosDinamicos() {
        // Propiedades
        PropiedadDAO propDao = new PropiedadDAO();
        List<Propiedad> props = propDao.listarPropiedades();
        if(props != null) {
            for(Propiedad p : props) {
                cbPropiedad.addItem(p.getIdPropiedad() + " - " + p.getDireccion());
            }
        }

        // Diseñadoras
        DisenadoraDAO disDao = new DisenadoraDAO();
        List<Disenadora> dis = disDao.listarDisenadoras();
        if(dis != null) {
            for(Disenadora d : dis) {
                cbDisenadora.addItem(d.getDocumento() + " - " + d.getNombre() + " " + d.getApellido());
            }
        }

        // Servicios
        ServicioDAO servDao = new ServicioDAO();
        List<Servicio> servs = servDao.listarServicios();
        if(servs != null) {
            for(Servicio s : servs) {
                cbServicioAdd.addItem(s.getIdServicio() + " - " + s.getNombre());
            }
        }
    }

    private void agregarServicioATabla() {
        if (cbServicioAdd.getSelectedItem() == null || txtCostoServicioAdd.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un servicio y asigne un costo.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String itemServicio = cbServicioAdd.getSelectedItem().toString();
        String idServicioStr = itemServicio.split(" - ")[0];
        String nombreServicio = itemServicio.split(" - ")[1];
        String costo = txtCostoServicioAdd.getText().trim();
        LocalDate fecha = dpFechaServicioAdd.getDate();

        modelServicios.addRow(new Object[]{
                idServicioStr,
                nombreServicio,
                costo,
                fecha != null ? fecha.toString() : ""
        });
        
        // Limpiar para el siguiente
        txtCostoServicioAdd.setText("");
        dpFechaServicioAdd.clear();
    }

    private void ejecutarTransaccion() {
        // VALIDACIONES BÁSICAS FRONTEND
        if (txtCodigo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El código del proyecto es obligatorio.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (modelServicios.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Debe añadir al menos un servicio a la tabla.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (txtMontoPago.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe ingresar el monto del pago inicial.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 1. CONSTRUIR PROYECTO
        String codPropStr = cbPropiedad.getSelectedItem() != null ? cbPropiedad.getSelectedItem().toString().split(" - ")[0] : "0";
        String docDisStr = cbDisenadora.getSelectedItem() != null ? cbDisenadora.getSelectedItem().toString().split(" - ")[0] : "";
        
        BigDecimal presupuesto = txtPresupuesto.getText().trim().isEmpty() ? BigDecimal.ZERO : new BigDecimal(txtPresupuesto.getText().trim());
        BigDecimal costoF = txtCostoFinal.getText().trim().isEmpty() ? BigDecimal.ZERO : new BigDecimal(txtCostoFinal.getText().trim());

        Proyecto p = new Proyecto(
                txtCodigo.getText().trim(),
                Integer.parseInt(codPropStr),
                docDisStr,
                dpFechaSolicitud.getDate(),
                dpFechaVisita.getDate(),
                dpFechaInicio.getDate(),
                dpFechaFin.getDate(),
                cbEstadoProyecto.getSelectedItem().toString(),
                presupuesto,
                costoF,
                cbPrioridad.getSelectedItem().toString(),
                txtObservaciones.getText().trim()
        );

        // 2. CONSTRUIR LISTA DE SERVICIOS
        List<ProyectoServicio> serviciosList = new ArrayList<>();
        for (int i = 0; i < modelServicios.getRowCount(); i++) {
            int idServ = Integer.parseInt(modelServicios.getValueAt(i, 0).toString());
            BigDecimal costoServ = new BigDecimal(modelServicios.getValueAt(i, 2).toString());
            String fechaStr = modelServicios.getValueAt(i, 3).toString();
            LocalDate fechaEjecucion = fechaStr.isEmpty() ? null : LocalDate.parse(fechaStr);
            
            ProyectoServicio ps = new ProyectoServicio();
            ps.setIdServicio(idServ);
            ps.setCosto(costoServ);
            ps.setFechaEjecucion(fechaEjecucion);
            ps.setEstado("PENDIENTE"); // Estado por defecto al crear
            serviciosList.add(ps);
        }

        // 3. CONSTRUIR PAGO INICIAL
        Pago pago = new Pago();
        pago.setNumeroFactura(txtNumeroFactura.getText().trim());
        pago.setMonto(new BigDecimal(txtMontoPago.getText().trim()));
        pago.setMetodo(cbMetodoPago.getSelectedItem().toString());
        pago.setFecha(dpFechaPago.getDate());
        pago.setTipo(cbTipoPago.getSelectedItem().toString());
        pago.setEstado(cbEstadoPago.getSelectedItem().toString());

        // EJECUTAR TRANSACCIÓN A TRAVÉS DEL CONTROLADOR
        boolean exito = transaccionController.registrarProyectoCompleto(p, serviciosList, pago);

        if (exito) {
            JOptionPane.showMessageDialog(this, "¡TRANSACCIÓN EXITOSA!\nEl Proyecto, sus Servicios y el Pago Inicial se registraron correctamente en bloque.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarTodo();
        } else {
            JOptionPane.showMessageDialog(this, "FALLÓ LA TRANSACCIÓN.\nSe ha realizado un ROLLBACK automático. Ningún dato fue guardado.", "Error Crítico", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void limpiarTodo() {
        txtCodigo.setText("");
        txtPresupuesto.setText("");
        txtCostoFinal.setText("");
        txtObservaciones.setText("");
        dpFechaSolicitud.clear();
        dpFechaVisita.clear();
        dpFechaInicio.clear();
        dpFechaFin.clear();
        modelServicios.setRowCount(0);
        txtNumeroFactura.setText("");
        txtMontoPago.setText("");
        dpFechaPago.clear();
    }
}
