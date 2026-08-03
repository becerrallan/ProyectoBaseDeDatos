package org.example.Views;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.Controller.FotografoController;
import org.example.Model.DAO.FotografoDAO;
import org.example.Model.Entity.Fotografo;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import org.example.Views.UIUtils;

public class FotografoView extends JPanel {

    private FotografoController fotografoController;

    private JTable tableFotografos;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField txtSearch;

    // Campos del formulario
    private JTextField txtDocumento;
    private JTextField txtNombre;
    private JTextField txtTelefono;
    private JTextField txtEmail;
    private JTextField txtTarifaSesion;
    private JTextField txtPortafolioUrl;

    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    public FotografoView() {
        this.fotografoController = new FotografoController(new FotografoDAO());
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

        JLabel lblTitle = new JLabel("📷 Gestión de Fotógrafos");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(350, 38));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "🔍 Buscar fotógrafo...");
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
                BorderFactory.createTitledBorder(" Datos del Fotógrafo "),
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
        txtTelefono = new JTextField();
        UIUtils.aplicarFiltroNumerico(txtTelefono);
        txtEmail = new JTextField();
        txtTarifaSesion = new JTextField();
        UIUtils.aplicarFiltroDecimal(txtTarifaSesion);
        txtPortafolioUrl = new JTextField();

        addFormField(panel, gbc, "Documento:", txtDocumento);
        addFormField(panel, gbc, "Nombre:", txtNombre);
        addFormField(panel, gbc, "Teléfono:", txtTelefono);
        addFormField(panel, gbc, "Email:", txtEmail);
        addFormField(panel, gbc, "Tarifa Sesión:", txtTarifaSesion);
        addFormField(panel, gbc, "Portafolio URL:", txtPortafolioUrl);

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        btnPanel.setOpaque(false);

        btnGuardar = new JButton("Guardar");
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; bold: true");
        btnGuardar.addActionListener(e -> guardarFotografo());

        btnEliminar = new JButton("Eliminar");
        btnEliminar.putClientProperty(FlatClientProperties.STYLE, "background: #c0392b; foreground: #ffffff; bold: true");
        btnEliminar.addActionListener(e -> eliminarFotografo());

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
        panel.setBorder(BorderFactory.createTitledBorder(" Listado de Fotógrafos "));

        String[] columnas = {"Documento", "Nombre", "Teléfono", "Email", "Tarifa Sesión", "Portafolio URL"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableFotografos = new JTable(tableModel);
        tableFotografos.setRowHeight(28);
        tableFotografos.getTableHeader().setReorderingAllowed(false);
        tableFotografos.setFont(new Font("SansSerif", Font.PLAIN, 13));

        rowSorter = new TableRowSorter<>(tableModel);
        tableFotografos.setRowSorter(rowSorter);

        tableFotografos.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = tableFotografos.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = tableFotografos.convertRowIndexToModel(selectedRow);
                txtDocumento.setText(tableModel.getValueAt(modelRow, 0).toString());
                txtNombre.setText(tableModel.getValueAt(modelRow, 1).toString());
                txtTelefono.setText(tableModel.getValueAt(modelRow, 2).toString());
                txtEmail.setText(tableModel.getValueAt(modelRow, 3).toString());
                txtTarifaSesion.setText(tableModel.getValueAt(modelRow, 4).toString());
                txtPortafolioUrl.setText(tableModel.getValueAt(modelRow, 5).toString());
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableFotografos);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void cargarDatosTabla() {
        tableModel.setRowCount(0);
        try {
            List<Fotografo> fotografos = fotografoController.listarFotografos();
            if (fotografos != null) {
                for (Fotografo f : fotografos) {
                    tableModel.addRow(new Object[]{
                            f.getDocumento(),
                            f.getNombre(),
                            f.getTelefono(),
                            f.getEmail(),
                            f.getTarifaSesion(),
                            f.getPortafolioUrl()
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar fotógrafos: " + e.getMessage());
        }
    }

    private void guardarFotografo() {
        if (txtDocumento.getText().trim().isEmpty() || txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete los campos obligatorios (Documento y Nombre).", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Fotografo fotografo = new Fotografo(
                    txtDocumento.getText().trim(),
                    txtNombre.getText().trim(),
                    txtTelefono.getText().trim(),
                    txtEmail.getText().trim(),
                    new BigDecimal(txtTarifaSesion.getText().trim().isEmpty() ? "0" : txtTarifaSesion.getText().trim()),
                    txtPortafolioUrl.getText().trim()
            );

            boolean exito = fotografoController.insertarFotografo(fotografo);
            if (!exito) {
                exito = fotografoController.actualizarFotografo(fotografo);
            }

            if (exito) {
                JOptionPane.showMessageDialog(this, "Fotógrafo guardado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatosTabla();
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar el fotógrafo.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error en los datos ingresados: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarFotografo() {
        String doc = txtDocumento.getText().trim();
        if (doc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un documento a eliminar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar fotógrafo con documento: " + doc + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean exito = fotografoController.eliminarFotografo(doc);
            if (exito) {
                JOptionPane.showMessageDialog(this, "Fotógrafo eliminado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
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
        txtTelefono.setText("");
        txtEmail.setText("");
        txtTarifaSesion.setText("");
        txtPortafolioUrl.setText("");
        tableFotografos.clearSelection();
    }
}
