package org.example.Views;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.Controller.ClienteController;
import org.example.Model.DAO.ClienteDAO;
import org.example.Model.Entity.Cliente;
import org.example.Model.Entity.TipoCliente;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class ClienteView extends JPanel {

    private ClienteController clienteController;

    private JTable tableClientes;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField txtSearch;

    // Campos del formulario
    private JTextField txtDocumento;
    private JComboBox<String> cbTipoDocumento;
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JComboBox<TipoCliente> cbTipoCliente;
    private JTextField txtTelefono;
    private JTextField txtEmail;
    private JComboBox<String> cbProvincia;
    private JComboBox<String> cbCiudad;
    private JTextField txtDireccion;

    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    public ClienteView() {
        this.clienteController = new ClienteController(new ClienteDAO());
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

        JLabel lblTitle = new JLabel("👥 Gestión de Clientes");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(350, 38));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "🔍 Buscar cliente por nombre, documento o email...");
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
                BorderFactory.createTitledBorder(" Datos del Cliente "),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        txtDocumento = new JTextField();
        cbTipoDocumento = new JComboBox<>(OpcionesFormulario.TIPOS_DOCUMENTO);
        txtNombre = new JTextField();
        txtApellido = new JTextField();
        cbTipoCliente = new JComboBox<>(TipoCliente.values());
        txtTelefono = new JTextField();
        UIUtils.aplicarFiltroNumerico(txtTelefono);
        txtEmail = new JTextField();
        txtDireccion = new JTextField();

        // Cascada Provincia → Ciudad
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
        // Cargar ciudades de la primera provincia por defecto
        cbProvincia.setSelectedIndex(0);

        addFormField(panel, gbc, "Nº Documento:", txtDocumento);
        addFormField(panel, gbc, "Tipo Doc:", cbTipoDocumento);
        addFormField(panel, gbc, "Nombre:", txtNombre);
        addFormField(panel, gbc, "Apellido:", txtApellido);
        addFormField(panel, gbc, "Tipo Cliente:", cbTipoCliente);
        addFormField(panel, gbc, "Teléfono:", txtTelefono);
        addFormField(panel, gbc, "Email:", txtEmail);
        addFormField(panel, gbc, "Provincia:", cbProvincia);
        addFormField(panel, gbc, "Ciudad:", cbCiudad);
        addFormField(panel, gbc, "Dirección:", txtDireccion);

        // Botones de Acción
        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        btnPanel.setOpaque(false);

        btnGuardar = new JButton("Guardar");
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; bold: true");
        btnGuardar.addActionListener(e -> guardarCliente());

        btnEliminar = new JButton("Eliminar");
        btnEliminar.putClientProperty(FlatClientProperties.STYLE, "background: #c0392b; foreground: #ffffff; bold: true");
        btnEliminar.addActionListener(e -> eliminarCliente());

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
        panel.setBorder(BorderFactory.createTitledBorder(" Listado de Clientes Registrados "));

        String[] columnas = {"Documento", "Tipo Doc", "Nombre", "Apellido", "Tipo Cliente", "Teléfono", "Email", "Ciudad", "Dirección", "Fecha"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tabla no editable directamente
            }
        };

        tableClientes = new JTable(tableModel);
        tableClientes.setRowHeight(28);
        tableClientes.getTableHeader().setReorderingAllowed(false);
        tableClientes.setFont(new Font("SansSerif", Font.PLAIN, 13));

        rowSorter = new TableRowSorter<>(tableModel);
        tableClientes.setRowSorter(rowSorter);

        // Selección de fila llena el formulario
        tableClientes.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = tableClientes.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = tableClientes.convertRowIndexToModel(selectedRow);
                txtDocumento.setText(tableModel.getValueAt(modelRow, 0).toString());
                cbTipoDocumento.setSelectedItem(tableModel.getValueAt(modelRow, 1).toString());
                txtNombre.setText(tableModel.getValueAt(modelRow, 2).toString());
                txtApellido.setText(tableModel.getValueAt(modelRow, 3).toString());
                cbTipoCliente.setSelectedItem(TipoCliente.valueOf(tableModel.getValueAt(modelRow, 4).toString()));
                txtTelefono.setText(tableModel.getValueAt(modelRow, 5).toString());
                txtEmail.setText(tableModel.getValueAt(modelRow, 6).toString());

                // Intentar seleccionar la ciudad existente en los combos
                String ciudadExistente = tableModel.getValueAt(modelRow, 7).toString();
                seleccionarCiudadEnCascada(ciudadExistente);

                txtDireccion.setText(tableModel.getValueAt(modelRow, 8).toString());
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableClientes);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Busca la ciudad en todos los departamentos y selecciona
     * automáticamente el departamento y ciudad correspondientes.
     */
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
        // Si no se encontró, seleccionar el primero por defecto
        cbProvincia.setSelectedIndex(0);
    }

    private void cargarDatosTabla() {
        tableModel.setRowCount(0);
        try {
            List<Cliente> clientes = clienteController.obtenerClientes();
            if (clientes != null) {
                for (Cliente c : clientes) {
                    tableModel.addRow(new Object[]{
                            c.getDocumento(),
                            c.getTipoDocumento(),
                            c.getNombre(),
                            c.getApellido(),
                            c.getTipoCliente() != null ? c.getTipoCliente().name() : "",
                            c.getTelefono(),
                            c.getEmail(),
                            c.getCiudad(),
                            c.getDireccion(),
                            c.getFecha()
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar clientes: " + e.getMessage());
        }
    }

    private void guardarCliente() {
        if (txtDocumento.getText().trim().isEmpty() || txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete los campos obligatorios (Documento y Nombre).", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Ciudad se toma del JComboBox en vez de un JTextField libre
        String ciudadSeleccionada = cbCiudad.getSelectedItem() != null ? cbCiudad.getSelectedItem().toString() : "";

        Cliente cliente = new Cliente(
                txtDocumento.getText().trim(),
                cbTipoDocumento.getSelectedItem().toString(),
                txtNombre.getText().trim(),
                txtApellido.getText().trim(),
                (TipoCliente) cbTipoCliente.getSelectedItem(),
                txtTelefono.getText().trim(),
                txtEmail.getText().trim(),
                ciudadSeleccionada,
                txtDireccion.getText().trim(),
                LocalDate.now()
        );

        boolean exito = clienteController.crearCliente(cliente);
        if (exito) {
            JOptionPane.showMessageDialog(this, "Cliente guardado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarDatosTabla();
        } else {
            JOptionPane.showMessageDialog(this, "Error al guardar el cliente en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarCliente() {
        String doc = txtDocumento.getText().trim();
        if (doc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione o ingrese un número de documento a eliminar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar el cliente con documento: " + doc + "?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean exito = clienteController.eliminarCliente(doc);
            if (exito) {
                JOptionPane.showMessageDialog(this, "Cliente eliminado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatosTabla();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo eliminar el cliente.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarFormulario() {
        txtDocumento.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        txtTelefono.setText("");
        txtEmail.setText("");
        cbProvincia.setSelectedIndex(0);
        txtDireccion.setText("");
        tableClientes.clearSelection();
    }
}
