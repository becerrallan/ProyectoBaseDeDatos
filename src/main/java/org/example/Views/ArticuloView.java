package org.example.Views;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.Controller.ArticuloController;
import org.example.Model.DAO.ArticuloDAO;
import org.example.Model.DAO.ProveedorDAO;
import org.example.Model.DAO.ProyectoServicioDAO;
import org.example.Model.Entity.Articulo;
import org.example.Model.Entity.Proveedor;
import org.example.Model.Entity.ProyectoServicio;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import org.example.Views.UIUtils;

public class ArticuloView extends JPanel {

    private ArticuloController articuloController;
    private ProyectoServicioDAO proyectoServicioDAO;
    private ProveedorDAO proveedorDAO;

    private JTable tableArticulos;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField txtSearch;

    // Campos del formulario
    private JTextField txtIdArticulo;
    private JTextField txtNombre;
    private JComboBox<String> cbCategoria;
    private JComboBox<String> cbAmbiente;
    private JTextField txtCantidad;
    private JTextField txtPrecioUnitario;
    private JComboBox<String> cbEstadoCompra;
    private JComboBox<String> cbIdProyectoServicio;
    private JComboBox<String> cbProveedorNit;

    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    public ArticuloView() {
        this.articuloController = new ArticuloController(new ArticuloDAO());
        this.proyectoServicioDAO = new ProyectoServicioDAO();
        this.proveedorDAO = new ProveedorDAO();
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

        JLabel lblTitle = new JLabel("🛋️ Gestión de Artículos");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(350, 38));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "🔍 Buscar artículo por nombre o categoría...");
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
                BorderFactory.createTitledBorder(" Datos del Artículo "),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        txtIdArticulo = new JTextField();
        txtNombre = new JTextField();
        cbCategoria = new JComboBox<>(OpcionesFormulario.CATEGORIAS_ARTICULO);
        cbAmbiente = new JComboBox<>(OpcionesFormulario.AMBIENTES_ARTICULO);
        txtCantidad = new JTextField();
        UIUtils.aplicarFiltroNumerico(txtCantidad);
        txtPrecioUnitario = new JTextField();
        UIUtils.aplicarFiltroDecimal(txtPrecioUnitario);
        cbEstadoCompra = new JComboBox<>(OpcionesFormulario.ESTADOS_COMPRA_ARTICULO);
        
        cbIdProyectoServicio = new JComboBox<>();
        cargarProyectosServicios();
        
        cbProveedorNit = new JComboBox<>();
        cargarProveedores();

        addFormField(panel, gbc, "ID Artículo:", txtIdArticulo);
        addFormField(panel, gbc, "Nombre:", txtNombre);
        addFormField(panel, gbc, "Categoría:", cbCategoria);
        addFormField(panel, gbc, "Ambiente:", cbAmbiente);
        addFormField(panel, gbc, "Cantidad:", txtCantidad);
        addFormField(panel, gbc, "Precio U.:", txtPrecioUnitario);
        addFormField(panel, gbc, "Estado C.:", cbEstadoCompra);
        addFormField(panel, gbc, "Proy. Servicio:", cbIdProyectoServicio);
        addFormField(panel, gbc, "Proveedor:", cbProveedorNit);

        // Botones de Acción
        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        btnPanel.setOpaque(false);

        btnGuardar = new JButton("Guardar");
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; bold: true");
        btnGuardar.addActionListener(e -> guardarArticulo());

        btnEliminar = new JButton("Eliminar");
        btnEliminar.putClientProperty(FlatClientProperties.STYLE, "background: #c0392b; foreground: #ffffff; bold: true");
        btnEliminar.addActionListener(e -> eliminarArticulo());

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

    private void cargarProyectosServicios() {
        cbIdProyectoServicio.removeAllItems();
        try {
            List<ProyectoServicio> lista = proyectoServicioDAO.listarProyectoServicios();
            if (lista != null) {
                for (ProyectoServicio ps : lista) {
                    cbIdProyectoServicio.addItem(String.valueOf(ps.getIdProyectoServicio()));
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar proyecto servicios: " + e.getMessage());
        }
    }

    private void cargarProveedores() {
        cbProveedorNit.removeAllItems();
        try {
            List<Proveedor> lista = proveedorDAO.listarProveedores();
            if (lista != null) {
                for (Proveedor p : lista) {
                    cbProveedorNit.addItem(p.getNit() + " - " + p.getNombre());
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar proveedores: " + e.getMessage());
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
        panel.setBorder(BorderFactory.createTitledBorder(" Listado de Artículos Registrados "));

        String[] columnas = {"ID", "Nombre", "Categoría", "Ambiente", "Cantidad", "Precio Unitario", "Estado Compra", "ID Proy. Servicio", "Proveedor NIT"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableArticulos = new JTable(tableModel);
        tableArticulos.setRowHeight(28);
        tableArticulos.getTableHeader().setReorderingAllowed(false);
        tableArticulos.setFont(new Font("SansSerif", Font.PLAIN, 13));

        rowSorter = new TableRowSorter<>(tableModel);
        tableArticulos.setRowSorter(rowSorter);

        // Selección de fila llena el formulario
        tableArticulos.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = tableArticulos.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = tableArticulos.convertRowIndexToModel(selectedRow);
                txtIdArticulo.setText(tableModel.getValueAt(modelRow, 0).toString());
                txtNombre.setText(tableModel.getValueAt(modelRow, 1).toString());
                cbCategoria.setSelectedItem(tableModel.getValueAt(modelRow, 2).toString());
                cbAmbiente.setSelectedItem(tableModel.getValueAt(modelRow, 3).toString());
                txtCantidad.setText(tableModel.getValueAt(modelRow, 4).toString());
                txtPrecioUnitario.setText(tableModel.getValueAt(modelRow, 5).toString());
                cbEstadoCompra.setSelectedItem(tableModel.getValueAt(modelRow, 6).toString());
                cbIdProyectoServicio.setSelectedItem(tableModel.getValueAt(modelRow, 7).toString());
                
                String provNit = tableModel.getValueAt(modelRow, 8).toString();
                seleccionarProveedor(provNit);
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableArticulos);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }
    
    private void seleccionarProveedor(String nit) {
        for (int i = 0; i < cbProveedorNit.getItemCount(); i++) {
            if (cbProveedorNit.getItemAt(i).startsWith(nit + " - ")) {
                cbProveedorNit.setSelectedIndex(i);
                return;
            }
        }
    }

    private void cargarDatosTabla() {
        tableModel.setRowCount(0);
        try {
            List<Articulo> articulos = articuloController.listarArticulos();
            if (articulos != null) {
                for (Articulo a : articulos) {
                    tableModel.addRow(new Object[]{
                            a.getIdArticulo(),
                            a.getNombre(),
                            a.getCategoria(),
                            a.getAmbiente(),
                            a.getCantidad(),
                            a.getPrecioUnitario(),
                            a.getEstadoCompra(),
                            a.getIdProyectoServicio(),
                            a.getProveedorNit()
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar articulos: " + e.getMessage());
        }
    }

    private void guardarArticulo() {
        if (txtIdArticulo.getText().trim().isEmpty() || txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete los campos obligatorios (ID y Nombre).", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String provSeleccionado = cbProveedorNit.getSelectedItem() != null ? cbProveedorNit.getSelectedItem().toString() : "";
        String nitProveedor = "";
        if (!provSeleccionado.isEmpty() && provSeleccionado.contains(" - ")) {
            nitProveedor = provSeleccionado.split(" - ")[0];
        }
        
        int idArticulo;
        int cantidad;
        int idProyectoServicio;
        BigDecimal precio;
        try {
            idArticulo = Integer.parseInt(txtIdArticulo.getText().trim());
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
            idProyectoServicio = Integer.parseInt(cbIdProyectoServicio.getSelectedItem().toString());
            precio = new BigDecimal(txtPrecioUnitario.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Valores numéricos inválidos.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Articulo articulo = new Articulo(
                idArticulo,
                txtNombre.getText().trim(),
                cbCategoria.getSelectedItem().toString(),
                cbAmbiente.getSelectedItem().toString(),
                cantidad,
                precio,
                cbEstadoCompra.getSelectedItem().toString(),
                idProyectoServicio,
                nitProveedor
        );

        boolean exito = articuloController.insertarArticulo(articulo);
        if (exito) {
            JOptionPane.showMessageDialog(this, "Artículo guardado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarDatosTabla();
        } else {
            JOptionPane.showMessageDialog(this, "Error al guardar el artículo en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarArticulo() {
        String idStr = txtIdArticulo.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione o ingrese un ID de artículo a eliminar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id;
        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El ID debe ser numérico.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar el artículo con ID: " + id + "?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean exito = articuloController.eliminarArticulo(id);
            if (exito) {
                JOptionPane.showMessageDialog(this, "Artículo eliminado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatosTabla();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo eliminar el artículo.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarFormulario() {
        txtIdArticulo.setText("");
        txtNombre.setText("");
        cbCategoria.setSelectedIndex(0);
        cbAmbiente.setSelectedIndex(0);
        txtCantidad.setText("");
        txtPrecioUnitario.setText("");
        cbEstadoCompra.setSelectedIndex(0);
        if(cbIdProyectoServicio.getItemCount() > 0) cbIdProyectoServicio.setSelectedIndex(0);
        if(cbProveedorNit.getItemCount() > 0) cbProveedorNit.setSelectedIndex(0);
        tableArticulos.clearSelection();
    }
}
