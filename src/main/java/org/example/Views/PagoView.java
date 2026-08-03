package org.example.Views;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.Controller.PagoController;
import org.example.Model.DAO.PagoDAO;
import org.example.Model.DAO.ProyectoDAO;
import org.example.Model.Entity.Pago;
import org.example.Model.Entity.Proyecto;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import com.github.lgooddatepicker.components.DatePicker;
import org.example.Views.UIUtils;

public class PagoView extends JPanel {

    private PagoController pagoController;
    private ProyectoDAO proyectoDAO;

    private JTable tablePagos;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField txtSearch;

    // Campos del formulario
    private JTextField txtNumeroFactura;
    private JComboBox<String> cbProyectoCodigo;
    private JTextField txtMonto;
    private JComboBox<String> cbMetodo;
    private DatePicker dpFecha;
    private JComboBox<String> cbTipo;
    private JComboBox<String> cbEstado;

    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    public PagoView() {
        this.pagoController = new PagoController(new PagoDAO());
        this.proyectoDAO = new ProyectoDAO();
        initUI();
        cargarDatosTabla();
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Header + Buscador Superior
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        // 2. Formulario Lateral Izquierdo
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.WEST);

        // 3. Tabla Central con los registros
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        JLabel lblTitle = new JLabel("💳 Gestión de Pagos");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(350, 38));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "🔍 Buscar pago por número de factura o proyecto...");
        txtSearch.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, null);

        // Filtro en tiempo real
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filter(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filter(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filter(); }

            private void filter() {
                String text = txtSearch.getText().trim();
                if (text.isEmpty()) {
                    rowSorter.setRowFilter(null);
                } else {
                    rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        panel.add(lblTitle, BorderLayout.WEST);
        panel.add(txtSearch, BorderLayout.EAST);
        return panel;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setPreferredSize(new Dimension(320, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(" Datos del Pago "),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        txtNumeroFactura = new JTextField();
        cbProyectoCodigo = new JComboBox<>();
        cargarProyectos();
        
        txtMonto = new JTextField();
        UIUtils.aplicarFiltroDecimal(txtMonto);
        cbMetodo = new JComboBox<>(OpcionesFormulario.METODOS_PAGO);
        
        dpFecha = new DatePicker();
        
        cbTipo = new JComboBox<>(OpcionesFormulario.TIPOS_PAGO);
        cbEstado = new JComboBox<>(OpcionesFormulario.ESTADOS_PAGO);

        addFormField(panel, gbc, "Nº Factura:", txtNumeroFactura);
        addFormField(panel, gbc, "Proyecto:", cbProyectoCodigo);
        addFormField(panel, gbc, "Monto:", txtMonto);
        addFormField(panel, gbc, "Método:", cbMetodo);
        addFormField(panel, gbc, "Fecha:", dpFecha);
        addFormField(panel, gbc, "Tipo:", cbTipo);
        addFormField(panel, gbc, "Estado:", cbEstado);

        // Botones de Acción
        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        btnPanel.setOpaque(false);

        btnGuardar = new JButton("Guardar");
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; bold: true");
        btnGuardar.addActionListener(e -> guardarPago());

        btnEliminar = new JButton("Eliminar");
        btnEliminar.putClientProperty(FlatClientProperties.STYLE, "background: #c0392b; foreground: #ffffff; bold: true");
        btnEliminar.addActionListener(e -> eliminarPago());

        btnLimpiar = new JButton("Limpiar");
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        btnPanel.add(btnGuardar);
        btnPanel.add(btnEliminar);
        btnPanel.add(btnLimpiar);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 4, 6, 4);
        panel.add(btnPanel, gbc);

        return panel;
    }

    private void cargarProyectos() {
        cbProyectoCodigo.removeAllItems();
        try {
            List<Proyecto> proyectos = proyectoDAO.listarProyectos();
            if (proyectos != null) {
                for (Proyecto p : proyectos) {
                    cbProyectoCodigo.addItem(p.getCodigo() + " - " + p.getEstado());
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar proyectos: " + e.getMessage());
        }
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, String labelText, JComponent comp) {
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(comp, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(" Listado de Pagos Registrados "));

        String[] columnas = {"Nº Factura", "Proyecto", "Monto", "Método", "Fecha", "Tipo", "Estado"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablePagos = new JTable(tableModel);
        tablePagos.setRowHeight(28);
        tablePagos.getTableHeader().setReorderingAllowed(false);
        tablePagos.setFont(new Font("SansSerif", Font.PLAIN, 13));

        rowSorter = new TableRowSorter<>(tableModel);
        tablePagos.setRowSorter(rowSorter);

        // Selección de fila llena el formulario
        tablePagos.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = tablePagos.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = tablePagos.convertRowIndexToModel(selectedRow);
                txtNumeroFactura.setText(tableModel.getValueAt(modelRow, 0).toString());
                
                String proyCodigo = tableModel.getValueAt(modelRow, 1).toString();
                seleccionarProyecto(proyCodigo);
                
                txtMonto.setText(tableModel.getValueAt(modelRow, 2).toString());
                cbMetodo.setSelectedItem(tableModel.getValueAt(modelRow, 3).toString());
                if (tableModel.getValueAt(modelRow, 4) != null && !tableModel.getValueAt(modelRow, 4).toString().isEmpty()) {
                    dpFecha.setDate(LocalDate.parse(tableModel.getValueAt(modelRow, 4).toString()));
                } else {
                    dpFecha.clear();
                }
                cbTipo.setSelectedItem(tableModel.getValueAt(modelRow, 5).toString());
                cbEstado.setSelectedItem(tableModel.getValueAt(modelRow, 6).toString());
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablePagos);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }
    
    private void seleccionarProyecto(String codigo) {
        for (int i = 0; i < cbProyectoCodigo.getItemCount(); i++) {
            if (cbProyectoCodigo.getItemAt(i).startsWith(codigo + " - ")) {
                cbProyectoCodigo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void cargarDatosTabla() {
        tableModel.setRowCount(0);
        try {
            List<Pago> pagos = pagoController.listarPagos();
            if (pagos != null) {
                for (Pago p : pagos) {
                    tableModel.addRow(new Object[]{
                            p.getNumeroFactura(),
                            p.getProyectoCodigo(),
                            p.getMonto(),
                            p.getMetodo(),
                            p.getFecha(),
                            p.getTipo(),
                            p.getEstado()
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar pagos: " + e.getMessage());
        }
    }

    private void guardarPago() {
        if (txtNumeroFactura.getText().trim().isEmpty() || txtMonto.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete los campos obligatorios (Nº Factura y Monto).", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String proySeleccionado = cbProyectoCodigo.getSelectedItem() != null ? cbProyectoCodigo.getSelectedItem().toString() : "";
        String codigoProyecto = "";
        if (!proySeleccionado.isEmpty() && proySeleccionado.contains(" - ")) {
            codigoProyecto = proySeleccionado.split(" - ")[0];
        }
        
        BigDecimal monto;
        try {
            monto = new BigDecimal(txtMonto.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El monto debe ser numérico.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        LocalDate fecha = dpFecha.getDate();
        if (fecha == null) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar una fecha.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pago pago = new Pago(
                txtNumeroFactura.getText().trim(),
                codigoProyecto,
                monto,
                cbMetodo.getSelectedItem().toString(),
                fecha,
                cbTipo.getSelectedItem().toString(),
                cbEstado.getSelectedItem().toString()
        );

        boolean exito = pagoController.insertarPago(pago);
        if (exito) {
            JOptionPane.showMessageDialog(this, "Pago guardado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarDatosTabla();
        } else {
            JOptionPane.showMessageDialog(this, "Error al guardar el pago en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarPago() {
        String num = txtNumeroFactura.getText().trim();
        if (num.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione o ingrese un número de factura a eliminar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar el pago con Nº de factura: " + num + "?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean exito = pagoController.eliminarPago(num);
            if (exito) {
                JOptionPane.showMessageDialog(this, "Pago eliminado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatosTabla();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo eliminar el pago.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarFormulario() {
        txtNumeroFactura.setText("");
        if(cbProyectoCodigo.getItemCount() > 0) cbProyectoCodigo.setSelectedIndex(0);
        txtMonto.setText("");
        cbMetodo.setSelectedIndex(0);
        dpFecha.clear();
        cbTipo.setSelectedIndex(0);
        cbEstado.setSelectedIndex(0);
        tablePagos.clearSelection();
    }
}
