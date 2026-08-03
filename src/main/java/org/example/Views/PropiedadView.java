package org.example.Views;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.Controller.PropiedadController;
import org.example.Model.DAO.PropiedadDAO;
import org.example.Model.Entity.Propiedad;
import org.example.Model.DAO.ClienteDAO;
import org.example.Model.Entity.Cliente;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class PropiedadView extends JPanel {

    private PropiedadController propiedadController;
    private ClienteDAO clienteDAO;

    private JTable tablePropiedades;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField txtSearch;

    // Campos del formulario
    private JTextField txtIdPropiedad;
    private JTextField txtDireccion;
    private JComboBox<String> cbProvincia;
    private JComboBox<String> cbCiudad;
    private JTextField txtBarrio;
    private JComboBox<String> cbTipo;
    private JTextField txtM2;
    private JTextField txtHabitaciones;
    private JTextField txtBanos;
    private JComboBox<String> cbEstrato;
    private JComboBox<String> cbEstado;
    private JComboBox<String> cbAmoblada;
    private JComboBox<String> cbObjetivo;
    private JTextField txtValorEstimado;
    private JComboBox<String> cbClienteDocumento;

    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    public PropiedadView() {
        this.propiedadController = new PropiedadController(new PropiedadDAO());
        this.clienteDAO = new ClienteDAO();
        initUI();
        cargarDatosTabla();
        cargarClientes();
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

        JLabel lblTitle = new JLabel("🏠 Gestión de Propiedades");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(350, 38));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "🔍 Buscar propiedad por dirección, ciudad o cliente...");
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
                BorderFactory.createTitledBorder(" Datos de la Propiedad "),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        txtIdPropiedad = new JTextField();
        txtIdPropiedad.setEditable(false);
        txtDireccion = new JTextField();
        
        // Cascada Provincia -> Ciudad
        cbProvincia = new JComboBox<>(OpcionesFormulario.getProvincias());
        cbCiudad = new JComboBox<>();
        cbProvincia.addActionListener(e -> {
            String provinciaSeleccionada = (String) cbProvincia.getSelectedItem();
            cbCiudad.removeAllItems();
            if (provinciaSeleccionada != null) {
                for (String ciudad : OpcionesFormulario.getCiudadesPorProvincia(provinciaSeleccionada)) {
                    cbCiudad.addItem(ciudad);
                }
            }
        });
        // Cargar ciudades del primer departamento por defecto
        cbProvincia.setSelectedIndex(0);

        txtBarrio = new JTextField();
        cbTipo = new JComboBox<>(OpcionesFormulario.TIPOS_PROPIEDAD);
        txtM2 = new JTextField();
        UIUtils.aplicarFiltroDecimal(txtM2);
        txtHabitaciones = new JTextField();
        UIUtils.aplicarFiltroNumerico(txtHabitaciones);
        txtBanos = new JTextField();
        UIUtils.aplicarFiltroNumerico(txtBanos);
        cbEstrato = new JComboBox<>(OpcionesFormulario.ESTRATOS);
        cbEstado = new JComboBox<>(OpcionesFormulario.ESTADOS_PROPIEDAD);
        cbAmoblada = new JComboBox<>(OpcionesFormulario.SI_NO);
        cbObjetivo = new JComboBox<>(OpcionesFormulario.OBJETIVOS_PROPIEDAD);
        txtValorEstimado = new JTextField();
        UIUtils.aplicarFiltroDecimal(txtValorEstimado);
        cbClienteDocumento = new JComboBox<>();

        addFormField(panel, gbc, "ID Propiedad:", txtIdPropiedad);
        addFormField(panel, gbc, "Dirección:", txtDireccion);
        addFormField(panel, gbc, "Provincia:", cbProvincia);
        addFormField(panel, gbc, "Ciudad:", cbCiudad);
        addFormField(panel, gbc, "Barrio:", txtBarrio);
        addFormField(panel, gbc, "Tipo:", cbTipo);
        addFormField(panel, gbc, "M2:", txtM2);
        addFormField(panel, gbc, "Habitaciones:", txtHabitaciones);
        addFormField(panel, gbc, "Baños:", txtBanos);
        addFormField(panel, gbc, "Estrato:", cbEstrato);
        addFormField(panel, gbc, "Estado:", cbEstado);
        addFormField(panel, gbc, "Amoblada:", cbAmoblada);
        addFormField(panel, gbc, "Objetivo:", cbObjetivo);
        addFormField(panel, gbc, "Valor Estimado:", txtValorEstimado);
        addFormField(panel, gbc, "Cliente:", cbClienteDocumento);

        // Botones de Acción
        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        btnPanel.setOpaque(false);

        btnGuardar = new JButton("Guardar");
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; bold: true");
        btnGuardar.addActionListener(e -> guardarPropiedad());

        btnEliminar = new JButton("Eliminar");
        btnEliminar.putClientProperty(FlatClientProperties.STYLE, "background: #c0392b; foreground: #ffffff; bold: true");
        btnEliminar.addActionListener(e -> eliminarPropiedad());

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
        panel.setBorder(BorderFactory.createTitledBorder(" Listado de Propiedades "));

        String[] columnas = {"ID", "Dirección", "Ciudad", "Barrio", "Tipo", "M2", "Habitaciones", "Baños", "Estrato", "Estado", "Amoblada", "Objetivo", "Valor", "Cliente"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablePropiedades = new JTable(tableModel);
        tablePropiedades.setRowHeight(28);
        tablePropiedades.getTableHeader().setReorderingAllowed(false);
        tablePropiedades.setFont(new Font("SansSerif", Font.PLAIN, 13));

        rowSorter = new TableRowSorter<>(tableModel);
        tablePropiedades.setRowSorter(rowSorter);

        tablePropiedades.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = tablePropiedades.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = tablePropiedades.convertRowIndexToModel(selectedRow);
                txtIdPropiedad.setText(tableModel.getValueAt(modelRow, 0).toString());
                txtDireccion.setText(tableModel.getValueAt(modelRow, 1).toString());
                
                String ciudadExistente = tableModel.getValueAt(modelRow, 2).toString();
                seleccionarCiudadEnCascada(ciudadExistente);

                txtBarrio.setText(tableModel.getValueAt(modelRow, 3).toString());
                cbTipo.setSelectedItem(tableModel.getValueAt(modelRow, 4).toString());
                txtM2.setText(tableModel.getValueAt(modelRow, 5).toString());
                txtHabitaciones.setText(tableModel.getValueAt(modelRow, 6).toString());
                txtBanos.setText(tableModel.getValueAt(modelRow, 7).toString());
                cbEstrato.setSelectedItem(tableModel.getValueAt(modelRow, 8).toString());
                cbEstado.setSelectedItem(tableModel.getValueAt(modelRow, 9).toString());
                cbAmoblada.setSelectedItem(tableModel.getValueAt(modelRow, 10).toString().equals("true") ? "Sí" : "No");
                cbObjetivo.setSelectedItem(tableModel.getValueAt(modelRow, 11).toString());
                txtValorEstimado.setText(tableModel.getValueAt(modelRow, 12).toString());
                
                String clienteDoc = tableModel.getValueAt(modelRow, 13).toString();
                seleccionarClientePorDocumento(clienteDoc);
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablePropiedades);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void seleccionarCiudadEnCascada(String ciudad) {
        for (String prov : OpcionesFormulario.getProvincias()) {
            for (String c : OpcionesFormulario.getCiudadesPorProvincia(prov)) {
                if (c.equalsIgnoreCase(ciudad)) {
                    cbProvincia.setSelectedItem(prov);
                    cbCiudad.setSelectedItem(c);
                    return;
                }
            }
        }
        cbProvincia.setSelectedIndex(0);
    }
    
    private void seleccionarClientePorDocumento(String documento) {
        for (int i = 0; i < cbClienteDocumento.getItemCount(); i++) {
            String item = cbClienteDocumento.getItemAt(i);
            if (item.startsWith(documento + " -")) {
                cbClienteDocumento.setSelectedIndex(i);
                return;
            }
        }
    }

    private void cargarClientes() {
        cbClienteDocumento.removeAllItems();
        try {
            List<Cliente> clientes = clienteDAO.listarClientes();
            if (clientes != null) {
                for (Cliente c : clientes) {
                    cbClienteDocumento.addItem(c.getDocumento() + " - " + c.getNombre() + " " + c.getApellido());
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar clientes: " + e.getMessage());
        }
    }

    private void cargarDatosTabla() {
        tableModel.setRowCount(0);
        try {
            List<Propiedad> propiedades = propiedadController.listarPropiedad();
            if (propiedades != null) {
                for (Propiedad p : propiedades) {
                    tableModel.addRow(new Object[]{
                            p.getIdPropiedad(),
                            p.getDireccion(),
                            p.getCiudad(),
                            p.getBarrio(),
                            p.getTipo(),
                            p.getM2(),
                            p.getHabitaciones(),
                            p.getBanos(),
                            p.getEstrato(),
                            p.getEstado(),
                            p.isAmoblada(),
                            p.getObjetivo(),
                            p.getValorEstimado(),
                            p.getClienteDocumento()
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar propiedades: " + e.getMessage());
        }
    }

    private void guardarPropiedad() {
        if (txtDireccion.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete la dirección.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int idPropiedad = txtIdPropiedad.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtIdPropiedad.getText().trim());
            String direccion = txtDireccion.getText().trim();
            String ciudad = cbCiudad.getSelectedItem() != null ? cbCiudad.getSelectedItem().toString() : "";
            String barrio = txtBarrio.getText().trim();
            String tipo = cbTipo.getSelectedItem().toString();
            double m2 = Double.parseDouble(txtM2.getText().trim());
            int habitaciones = Integer.parseInt(txtHabitaciones.getText().trim());
            int banos = Integer.parseInt(txtBanos.getText().trim());
            int estrato = Integer.parseInt(cbEstrato.getSelectedItem().toString());
            String estado = cbEstado.getSelectedItem().toString();
            boolean amoblada = cbAmoblada.getSelectedItem().toString().equals("Sí");
            String objetivo = cbObjetivo.getSelectedItem().toString();
            long valorEstimado = Long.parseLong(txtValorEstimado.getText().trim());
            
            String clienteItem = (String) cbClienteDocumento.getSelectedItem();
            String clienteDocumento = "";
            if (clienteItem != null && clienteItem.contains(" - ")) {
                clienteDocumento = clienteItem.split(" - ")[0];
            }

            Propiedad propiedad = new Propiedad(idPropiedad, direccion, ciudad, barrio, tipo, m2, habitaciones, banos, estrato, estado, amoblada, objetivo, valorEstimado, clienteDocumento);

            boolean exito;
            if (idPropiedad == 0) {
                exito = propiedadController.insertarPropiedad(propiedad);
            } else {
                exito = propiedadController.actualizarPropiedad(propiedad);
            }

            if (exito) {
                JOptionPane.showMessageDialog(this, "Propiedad guardada con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatosTabla();
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar la propiedad.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor verifique que los campos numéricos (M2, Habitaciones, Baños, Valor) sean correctos.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarPropiedad() {
        String idStr = txtIdPropiedad.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione una propiedad para eliminar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idPropiedad = Integer.parseInt(idStr);
        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar la propiedad con ID: " + idPropiedad + "?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean exito = propiedadController.eliminarPropiedad(idPropiedad);
            if (exito) {
                JOptionPane.showMessageDialog(this, "Propiedad eliminada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatosTabla();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo eliminar la propiedad.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarFormulario() {
        txtIdPropiedad.setText("");
        txtDireccion.setText("");
        cbProvincia.setSelectedIndex(0);
        txtBarrio.setText("");
        cbTipo.setSelectedIndex(0);
        txtM2.setText("");
        txtHabitaciones.setText("");
        txtBanos.setText("");
        cbEstrato.setSelectedIndex(0);
        cbEstado.setSelectedIndex(0);
        cbAmoblada.setSelectedIndex(0);
        cbObjetivo.setSelectedIndex(0);
        txtValorEstimado.setText("");
        if (cbClienteDocumento.getItemCount() > 0) {
            cbClienteDocumento.setSelectedIndex(0);
        }
        tablePropiedades.clearSelection();
    }
}
