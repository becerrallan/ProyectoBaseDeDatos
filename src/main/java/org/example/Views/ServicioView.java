package org.example.Views;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.Controller.ServicioController;
import org.example.Model.DAO.ServicioDAO;
import org.example.Model.Entity.Servicio;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class ServicioView extends JPanel {

    private ServicioController servicioController;

    private JTable tableServicios;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField txtSearch;

    // Campos del formulario
    private JTextField txtIdServicio;
    private JTextField txtNombre;
    private JComboBox<String> cbCategoria;
    private JTextField txtPrecioBase;
    private JTextField txtDuracionEstimadaDias;

    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    public ServicioView() {
        this.servicioController = new ServicioController(new ServicioDAO());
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

        JLabel lblTitle = new JLabel("🛠️ Gestión de Servicios");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(350, 38));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "🔍 Buscar servicio...");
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
                BorderFactory.createTitledBorder(" Datos del Servicio "),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        txtIdServicio = new JTextField();
        txtIdServicio.setEnabled(false); // ID autogenerado o no editable usualmente
        txtNombre = new JTextField();
        cbCategoria = new JComboBox<>(OpcionesFormulario.CATEGORIAS_SERVICIO);
        txtPrecioBase = new JTextField();
        UIUtils.aplicarFiltroDecimal(txtPrecioBase);
        txtDuracionEstimadaDias = new JTextField();
        UIUtils.aplicarFiltroNumerico(txtDuracionEstimadaDias);

        addFormField(panel, gbc, "ID Servicio:", txtIdServicio);
        addFormField(panel, gbc, "Nombre:", txtNombre);
        addFormField(panel, gbc, "Categoría:", cbCategoria);
        addFormField(panel, gbc, "Precio Base:", txtPrecioBase);
        addFormField(panel, gbc, "Duración (Días):", txtDuracionEstimadaDias);

        // Botones de Acción
        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        btnPanel.setOpaque(false);

        btnGuardar = new JButton("Guardar");
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; bold: true");
        btnGuardar.addActionListener(e -> guardarServicio());

        btnEliminar = new JButton("Eliminar");
        btnEliminar.putClientProperty(FlatClientProperties.STYLE, "background: #c0392b; foreground: #ffffff; bold: true");
        btnEliminar.addActionListener(e -> eliminarServicio());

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
        panel.setBorder(BorderFactory.createTitledBorder(" Listado de Servicios "));

        String[] columnas = {"ID", "Nombre", "Categoría", "Precio Base", "Duración (Días)"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableServicios = new JTable(tableModel);
        tableServicios.setRowHeight(28);
        tableServicios.getTableHeader().setReorderingAllowed(false);
        tableServicios.setFont(new Font("SansSerif", Font.PLAIN, 13));

        rowSorter = new TableRowSorter<>(tableModel);
        tableServicios.setRowSorter(rowSorter);

        // Selección de fila llena el formulario
        tableServicios.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = tableServicios.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = tableServicios.convertRowIndexToModel(selectedRow);
                txtIdServicio.setText(tableModel.getValueAt(modelRow, 0).toString());
                txtNombre.setText(tableModel.getValueAt(modelRow, 1).toString());
                cbCategoria.setSelectedItem(tableModel.getValueAt(modelRow, 2).toString());
                txtPrecioBase.setText(tableModel.getValueAt(modelRow, 3).toString());
                txtDuracionEstimadaDias.setText(tableModel.getValueAt(modelRow, 4).toString());
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableServicios);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void cargarDatosTabla() {
        tableModel.setRowCount(0);
        try {
            List<Servicio> servicios = servicioController.listarServicio();
            if (servicios != null) {
                for (Servicio s : servicios) {
                    tableModel.addRow(new Object[]{
                            s.getIdServicio(),
                            s.getNombre(),
                            s.getCategoria(),
                            s.getPrecioBase(),
                            s.getDuracionEstimadaDias()
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar servicios: " + e.getMessage());
        }
    }

    private void guardarServicio() {
        if (txtNombre.getText().trim().isEmpty() || txtPrecioBase.getText().trim().isEmpty() || txtDuracionEstimadaDias.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete los campos obligatorios.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int idServicio = txtIdServicio.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtIdServicio.getText().trim());
            String nombre = txtNombre.getText().trim();
            String categoria = cbCategoria.getSelectedItem().toString();
            BigDecimal precioBase = new BigDecimal(txtPrecioBase.getText().trim());
            int duracion = Integer.parseInt(txtDuracionEstimadaDias.getText().trim());

            Servicio servicio = new Servicio(idServicio, nombre, categoria, precioBase, duracion);

            boolean exito;
            if (idServicio == 0) {
                exito = servicioController.insertarServicio(servicio);
            } else {
                exito = servicioController.actualizarServicio(servicio);
            }
            
            if (exito) {
                JOptionPane.showMessageDialog(this, "Servicio guardado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatosTabla();
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar el servicio.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese valores numéricos válidos para precio y duración.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarServicio() {
        String idStr = txtIdServicio.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un servicio de la tabla para eliminar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int idServicio = Integer.parseInt(idStr);
            int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar el servicio ID: " + idServicio + "?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                boolean exito = servicioController.eliminarServicio(idServicio);
                if (exito) {
                    JOptionPane.showMessageDialog(this, "Servicio eliminado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    limpiarFormulario();
                    cargarDatosTabla();
                } else {
                    JOptionPane.showMessageDialog(this, "No se pudo eliminar el servicio.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID de servicio inválido.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarFormulario() {
        txtIdServicio.setText("");
        txtNombre.setText("");
        cbCategoria.setSelectedIndex(0);
        txtPrecioBase.setText("");
        txtDuracionEstimadaDias.setText("");
        tableServicios.clearSelection();
    }
}
