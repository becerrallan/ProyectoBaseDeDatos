package org.example.Views;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.Controller.DisenadoraController;
import org.example.Model.DAO.DisenadoraDAO;
import org.example.Model.Entity.Disenadora;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import com.github.lgooddatepicker.components.DatePicker;
import org.example.Views.UIUtils;

public class DisenadoraView extends JPanel {

    private DisenadoraController disenadoraController;

    private JTable tableDisenadoras;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField txtSearch;

    // Campos del formulario
    private JTextField txtDocumento;
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JComboBox<String> cbEspecialidad;
    private JTextField txtTelefono;
    private JTextField txtEmail;
    private DatePicker dpFechaIngreso;
    private JTextField txtTarifaHora;

    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    public DisenadoraView() {
        this.disenadoraController = new DisenadoraController(new DisenadoraDAO());
        initUI();
        cargarDatosTabla();
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.WEST);

        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        JLabel lblTitle = new JLabel("👩🎨 Gestión de Diseñadoras");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(350, 38));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "🔍 Buscar diseñadora...");
        txtSearch.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, null);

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
                BorderFactory.createTitledBorder(" Datos de la Diseñadora "),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        txtDocumento = new JTextField();
        txtNombre = new JTextField();
        txtApellido = new JTextField();
        cbEspecialidad = new JComboBox<>(OpcionesFormulario.ESPECIALIDADES_DISENADORA);
        txtTelefono = new JTextField();
        UIUtils.aplicarFiltroNumerico(txtTelefono);
        txtEmail = new JTextField();
        
        dpFechaIngreso = new DatePicker();
        
        txtTarifaHora = new JTextField();
        UIUtils.aplicarFiltroDecimal(txtTarifaHora);

        addFormField(panel, gbc, "Documento:", txtDocumento);
        addFormField(panel, gbc, "Nombre:", txtNombre);
        addFormField(panel, gbc, "Apellido:", txtApellido);
        addFormField(panel, gbc, "Especialidad:", cbEspecialidad);
        addFormField(panel, gbc, "Teléfono:", txtTelefono);
        addFormField(panel, gbc, "Email:", txtEmail);
        addFormField(panel, gbc, "Fecha Ingreso:", dpFechaIngreso);
        addFormField(panel, gbc, "Tarifa Hora:", txtTarifaHora);

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        btnPanel.setOpaque(false);

        btnGuardar = new JButton("Guardar");
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; bold: true");
        btnGuardar.addActionListener(e -> guardarDisenadora());

        btnEliminar = new JButton("Eliminar");
        btnEliminar.putClientProperty(FlatClientProperties.STYLE, "background: #c0392b; foreground: #ffffff; bold: true");
        btnEliminar.addActionListener(e -> eliminarDisenadora());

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
        panel.setBorder(BorderFactory.createTitledBorder(" Listado de Diseñadoras "));

        String[] columnas = {"Documento", "Nombre", "Apellido", "Especialidad", "Teléfono", "Email", "Fecha Ingreso", "Tarifa Hora"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableDisenadoras = new JTable(tableModel);
        tableDisenadoras.setRowHeight(28);
        tableDisenadoras.getTableHeader().setReorderingAllowed(false);
        tableDisenadoras.setFont(new Font("SansSerif", Font.PLAIN, 13));

        rowSorter = new TableRowSorter<>(tableModel);
        tableDisenadoras.setRowSorter(rowSorter);

        tableDisenadoras.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = tableDisenadoras.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = tableDisenadoras.convertRowIndexToModel(selectedRow);
                txtDocumento.setText(tableModel.getValueAt(modelRow, 0).toString());
                txtNombre.setText(tableModel.getValueAt(modelRow, 1).toString());
                txtApellido.setText(tableModel.getValueAt(modelRow, 2).toString());
                cbEspecialidad.setSelectedItem(tableModel.getValueAt(modelRow, 3).toString());
                txtTelefono.setText(tableModel.getValueAt(modelRow, 4).toString());
                txtEmail.setText(tableModel.getValueAt(modelRow, 5).toString());
                
                Object fecha = tableModel.getValueAt(modelRow, 6);
                if (fecha != null && !fecha.toString().isEmpty()) {
                    dpFechaIngreso.setDate(LocalDate.parse(fecha.toString()));
                } else {
                    dpFechaIngreso.clear();
                }
                
                txtTarifaHora.setText(tableModel.getValueAt(modelRow, 7).toString());
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableDisenadoras);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void cargarDatosTabla() {
        tableModel.setRowCount(0);
        try {
            List<Disenadora> disenadoras = disenadoraController.listarDisenadoras();
            if (disenadoras != null) {
                for (Disenadora d : disenadoras) {
                    tableModel.addRow(new Object[]{
                            d.getDocumento(),
                            d.getNombre(),
                            d.getApellido(),
                            d.getEspecialidad(),
                            d.getTelefono(),
                            d.getEmail(),
                            d.getFechaIngreso(),
                            d.getTarifaHora()
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar diseñadoras: " + e.getMessage());
        }
    }

    private void guardarDisenadora() {
        if (txtDocumento.getText().trim().isEmpty() || txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete los campos obligatorios (Documento y Nombre).", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            LocalDate fechaSeleccionada = dpFechaIngreso.getDate();
            Disenadora disenadora = new Disenadora(
                    txtDocumento.getText().trim(),
                    txtNombre.getText().trim(),
                    txtApellido.getText().trim(),
                    cbEspecialidad.getSelectedItem().toString(),
                    txtTelefono.getText().trim(),
                    txtEmail.getText().trim(),
                    fechaSeleccionada != null ? fechaSeleccionada : LocalDate.now(),
                    Integer.parseInt(txtTarifaHora.getText().trim().isEmpty() ? "0" : txtTarifaHora.getText().trim())
            );

            boolean exito;
            // Se asume que si el documento existe en la lista, se actualiza, sino se inserta
            // Para simplificar, intentaremos actualizar y si falla insertar, o verificar existencia:
            // Por simplicidad del UI de prueba asumo insercion directa o manejar logica basica.
            // Aqui lo ideal es insertar y si el documento ya está, lanzar error, pero usaremos insertar.
            exito = disenadoraController.insertarDisenadora(disenadora);
            if (!exito) {
                exito = disenadoraController.actualizarDisenadora(disenadora);
            }

            if (exito) {
                JOptionPane.showMessageDialog(this, "Diseñadora guardada con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatosTabla();
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar la diseñadora.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error en los datos ingresados: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarDisenadora() {
        String doc = txtDocumento.getText().trim();
        if (doc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un documento a eliminar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar diseñadora con documento: " + doc + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean exito = disenadoraController.eliminarDisenadora(doc);
            if (exito) {
                JOptionPane.showMessageDialog(this, "Diseñadora eliminada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatosTabla();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo eliminar.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarFormulario() {
        txtDocumento.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        cbEspecialidad.setSelectedIndex(0);
        txtTelefono.setText("");
        txtEmail.setText("");
        dpFechaIngreso.clear();
        txtTarifaHora.setText("");
        tableDisenadoras.clearSelection();
    }
}
