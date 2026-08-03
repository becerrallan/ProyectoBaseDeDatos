package org.example.Views;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.Controller.ProveedorController;
import org.example.Model.DAO.ProveedorDAO;
import org.example.Model.Entity.Proveedor;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class ProveedorView extends JPanel {

    private ProveedorController proveedorController;

    private JTable tableProveedores;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField txtSearch;

    // Campos del formulario
    private JTextField txtNit;
    private JTextField txtNombre;
    private JComboBox<String> cbCategoria;
    private JComboBox<String> cbProvincia;
    private JComboBox<String> cbCiudad;
    private JTextField txtTelefono;
    private JTextField txtEmail;
    private JComboBox<String> cbCalificacion;

    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    public ProveedorView() {
        this.proveedorController = new ProveedorController(new ProveedorDAO());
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

        JLabel lblTitle = new JLabel("🚚 Gestión de Proveedores");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(350, 38));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "🔍 Buscar proveedor por nombre o NIT...");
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
                BorderFactory.createTitledBorder(" Datos del Proveedor "),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        txtNit = new JTextField();
        txtNombre = new JTextField();
        cbCategoria = new JComboBox<>(OpcionesFormulario.CATEGORIAS_PROVEEDOR);
        txtTelefono = new JTextField();
        UIUtils.aplicarFiltroNumerico(txtTelefono);
        txtEmail = new JTextField();
        cbCalificacion = new JComboBox<>(OpcionesFormulario.CALIFICACIONES);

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
        // Cargar ciudades del primer departamento por defecto
        cbProvincia.setSelectedIndex(0);

        addFormField(panel, gbc, "NIT:", txtNit);
        addFormField(panel, gbc, "Nombre:", txtNombre);
        addFormField(panel, gbc, "Categoría:", cbCategoria);
        addFormField(panel, gbc, "Provincia:", cbProvincia);
        addFormField(panel, gbc, "Ciudad:", cbCiudad);
        addFormField(panel, gbc, "Teléfono:", txtTelefono);
        addFormField(panel, gbc, "Email:", txtEmail);
        addFormField(panel, gbc, "Calificación:", cbCalificacion);

        // Botones de Acción
        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        btnPanel.setOpaque(false);

        btnGuardar = new JButton("Guardar");
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; bold: true");
        btnGuardar.addActionListener(e -> guardarProveedor());

        btnEliminar = new JButton("Eliminar");
        btnEliminar.putClientProperty(FlatClientProperties.STYLE, "background: #c0392b; foreground: #ffffff; bold: true");
        btnEliminar.addActionListener(e -> eliminarProveedor());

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
        panel.setBorder(BorderFactory.createTitledBorder(" Listado de Proveedores Registrados "));

        String[] columnas = {"NIT", "Nombre", "Categoría", "Ciudad", "Teléfono", "Email", "Calificación"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableProveedores = new JTable(tableModel);
        tableProveedores.setRowHeight(28);
        tableProveedores.getTableHeader().setReorderingAllowed(false);
        tableProveedores.setFont(new Font("SansSerif", Font.PLAIN, 13));

        rowSorter = new TableRowSorter<>(tableModel);
        tableProveedores.setRowSorter(rowSorter);

        // Selección de fila llena el formulario
        tableProveedores.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = tableProveedores.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = tableProveedores.convertRowIndexToModel(selectedRow);
                txtNit.setText(tableModel.getValueAt(modelRow, 0).toString());
                txtNombre.setText(tableModel.getValueAt(modelRow, 1).toString());
                cbCategoria.setSelectedItem(tableModel.getValueAt(modelRow, 2).toString());
                
                String ciudadExistente = tableModel.getValueAt(modelRow, 3).toString();
                seleccionarCiudadEnCascada(ciudadExistente);
                
                txtTelefono.setText(tableModel.getValueAt(modelRow, 4).toString());
                txtEmail.setText(tableModel.getValueAt(modelRow, 5).toString());
                cbCalificacion.setSelectedItem(tableModel.getValueAt(modelRow, 6).toString());
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableProveedores);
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

    private void cargarDatosTabla() {
        tableModel.setRowCount(0);
        try {
            List<Proveedor> proveedores = proveedorController.listarProveedor();
            if (proveedores != null) {
                for (Proveedor p : proveedores) {
                    tableModel.addRow(new Object[]{
                            p.getNit(),
                            p.getNombre(),
                            p.getCategoria(),
                            p.getCiudad(),
                            p.getTelefono(),
                            p.getEmail(),
                            String.valueOf(p.getCalificacion())
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar proveedores: " + e.getMessage());
        }
    }

    private void guardarProveedor() {
        if (txtNit.getText().trim().isEmpty() || txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete los campos obligatorios (NIT y Nombre).", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String ciudadSeleccionada = cbCiudad.getSelectedItem() != null ? cbCiudad.getSelectedItem().toString() : "";
        short calificacion = Short.parseShort(cbCalificacion.getSelectedItem().toString());

        Proveedor proveedor = new Proveedor(
                txtNit.getText().trim(),
                txtNombre.getText().trim(),
                cbCategoria.getSelectedItem().toString(),
                ciudadSeleccionada,
                txtTelefono.getText().trim(),
                txtEmail.getText().trim(),
                calificacion
        );

        boolean exito = proveedorController.insertarProveedor(proveedor);
        if (exito) {
            JOptionPane.showMessageDialog(this, "Proveedor guardado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarDatosTabla();
        } else {
            JOptionPane.showMessageDialog(this, "Error al guardar el proveedor en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarProveedor() {
        String nit = txtNit.getText().trim();
        if (nit.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione o ingrese un NIT a eliminar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar el proveedor con NIT: " + nit + "?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean exito = proveedorController.eliminarProveedor(nit);
            if (exito) {
                JOptionPane.showMessageDialog(this, "Proveedor eliminado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatosTabla();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo eliminar el proveedor.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarFormulario() {
        txtNit.setText("");
        txtNombre.setText("");
        cbCategoria.setSelectedIndex(0);
        cbProvincia.setSelectedIndex(0);
        txtTelefono.setText("");
        txtEmail.setText("");
        cbCalificacion.setSelectedIndex(0);
        tableProveedores.clearSelection();
    }
}
