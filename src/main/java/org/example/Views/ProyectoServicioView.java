package org.example.Views;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.Controller.ProyectoServicioController;
import org.example.Model.DAO.FotografoDAO;
import org.example.Model.DAO.ProyectoDAO;
import org.example.Model.DAO.ProyectoServicioDAO;
import org.example.Model.DAO.ServicioDAO;
import org.example.Model.Entity.Fotografo;
import org.example.Model.Entity.Proyecto;
import org.example.Model.Entity.ProyectoServicio;
import org.example.Model.Entity.Servicio;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import com.github.lgooddatepicker.components.DatePicker;
import org.example.Views.UIUtils;

public class ProyectoServicioView extends JPanel {

    private ProyectoServicioController proyectoServicioController;
    private ProyectoDAO proyectoDAO;
    private ServicioDAO servicioDAO;
    private FotografoDAO fotografoDAO;

    private JTable tableProyectoServicios;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField txtSearch;

    // Campos del formulario
    private JTextField txtIdProyectoServicio;
    private JComboBox<String> cbProyectoCodigo;
    private JComboBox<String> cbIdServicio;
    private JTextField txtCosto;
    private DatePicker dpFechaEjecucion;
    private JComboBox<String> cbEstado;
    private JComboBox<String> cbFotografoDocumento;

    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    public ProyectoServicioView() {
        this.proyectoServicioController = new ProyectoServicioController(new ProyectoServicioDAO());
        this.proyectoDAO = new ProyectoDAO();
        this.servicioDAO = new ServicioDAO();
        this.fotografoDAO = new FotografoDAO();
        
        initUI();
        cargarDatosComboBox();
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

        JLabel lblTitle = new JLabel("🔗 Gestión de Proyecto-Servicio");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(350, 38));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "🔍 Buscar asignación...");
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
        panel.setPreferredSize(new Dimension(350, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(" Datos Asignación "),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        txtIdProyectoServicio = new JTextField();
        txtIdProyectoServicio.setEnabled(false); // ID auto-generado usualmente, o para actualizar
        
        cbProyectoCodigo = new JComboBox<>();
        cbIdServicio = new JComboBox<>();
        txtCosto = new JTextField();
        UIUtils.aplicarFiltroDecimal(txtCosto);
        
        dpFechaEjecucion = new DatePicker();
        
        cbEstado = new JComboBox<>(OpcionesFormulario.ESTADOS_PROYECTO_SERVICIO);
        cbFotografoDocumento = new JComboBox<>();

        addFormField(panel, gbc, "ID Asignación:", txtIdProyectoServicio);
        addFormField(panel, gbc, "Proyecto:", cbProyectoCodigo);
        addFormField(panel, gbc, "Servicio:", cbIdServicio);
        addFormField(panel, gbc, "Costo:", txtCosto);
        addFormField(panel, gbc, "Fecha Ejecución:", dpFechaEjecucion);
        addFormField(panel, gbc, "Estado:", cbEstado);
        addFormField(panel, gbc, "Fotógrafo:", cbFotografoDocumento);

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        btnPanel.setOpaque(false);

        btnGuardar = new JButton("Guardar");
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; bold: true");
        btnGuardar.addActionListener(e -> guardarProyectoServicio());

        btnEliminar = new JButton("Eliminar");
        btnEliminar.putClientProperty(FlatClientProperties.STYLE, "background: #c0392b; foreground: #ffffff; bold: true");
        btnEliminar.addActionListener(e -> eliminarProyectoServicio());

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
        panel.setBorder(BorderFactory.createTitledBorder(" Listado de Asignaciones "));

        String[] columnas = {"ID", "Proyecto", "Servicio ID", "Costo", "Fecha Ejecución", "Estado", "Fotógrafo"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableProyectoServicios = new JTable(tableModel);
        tableProyectoServicios.setRowHeight(28);
        tableProyectoServicios.getTableHeader().setReorderingAllowed(false);
        tableProyectoServicios.setFont(new Font("SansSerif", Font.PLAIN, 13));

        rowSorter = new TableRowSorter<>(tableModel);
        tableProyectoServicios.setRowSorter(rowSorter);

        tableProyectoServicios.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = tableProyectoServicios.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = tableProyectoServicios.convertRowIndexToModel(selectedRow);
                txtIdProyectoServicio.setText(tableModel.getValueAt(modelRow, 0).toString());
                seleccionarItemComboBox(cbProyectoCodigo, tableModel.getValueAt(modelRow, 1).toString());
                
                String servicioId = tableModel.getValueAt(modelRow, 2).toString();
                seleccionarServicioComboBox(servicioId);
                
                txtCosto.setText(tableModel.getValueAt(modelRow, 3).toString());
                
                Object fecha = tableModel.getValueAt(modelRow, 4);
                if (fecha != null && !fecha.toString().isEmpty()) {
                    dpFechaEjecucion.setDate(LocalDate.parse(fecha.toString()));
                } else {
                    dpFechaEjecucion.clear();
                }
                
                cbEstado.setSelectedItem(tableModel.getValueAt(modelRow, 5).toString());
                
                Object fotografo = tableModel.getValueAt(modelRow, 6);
                if (fotografo != null && !fotografo.toString().isEmpty()) {
                    seleccionarFotografoComboBox(fotografo.toString());
                } else {
                    if (cbFotografoDocumento.getItemCount() > 0) cbFotografoDocumento.setSelectedIndex(0);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableProyectoServicios);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void cargarDatosComboBox() {
        cbProyectoCodigo.removeAllItems();
        List<Proyecto> proyectos = proyectoDAO.listarProyectos();
        for (Proyecto p : proyectos) {
            cbProyectoCodigo.addItem(p.getCodigo());
        }

        cbIdServicio.removeAllItems();
        List<Servicio> servicios = servicioDAO.listarServicios();
        for (Servicio s : servicios) {
            cbIdServicio.addItem(s.getIdServicio() + " - " + s.getNombre());
        }

        cbFotografoDocumento.removeAllItems();
        cbFotografoDocumento.addItem("Ninguno"); // Opción vacía
        List<Fotografo> fotografos = fotografoDAO.listarFotografos();
        for (Fotografo f : fotografos) {
            cbFotografoDocumento.addItem(f.getDocumento() + " - " + f.getNombre());
        }
    }
    
    private void seleccionarItemComboBox(JComboBox<String> cb, String item) {
        for (int i = 0; i < cb.getItemCount(); i++) {
            if (cb.getItemAt(i).equals(item)) {
                cb.setSelectedIndex(i);
                return;
            }
        }
    }
    
    private void seleccionarServicioComboBox(String id) {
        for (int i = 0; i < cbIdServicio.getItemCount(); i++) {
            if (cbIdServicio.getItemAt(i).startsWith(id + " -")) {
                cbIdServicio.setSelectedIndex(i);
                return;
            }
        }
    }
    
    private void seleccionarFotografoComboBox(String documento) {
        for (int i = 0; i < cbFotografoDocumento.getItemCount(); i++) {
            if (cbFotografoDocumento.getItemAt(i).startsWith(documento + " -")) {
                cbFotografoDocumento.setSelectedIndex(i);
                return;
            }
        }
    }

    private void cargarDatosTabla() {
        tableModel.setRowCount(0);
        try {
            List<ProyectoServicio> psList = proyectoServicioController.listarProyectoServicio();
            if (psList != null) {
                for (ProyectoServicio ps : psList) {
                    tableModel.addRow(new Object[]{
                            ps.getIdProyectoServicio(),
                            ps.getProyectoCodigo(),
                            ps.getIdServicio(),
                            ps.getCosto(),
                            ps.getFechaEjecucion(),
                            ps.getEstado(),
                            ps.getFotografoDocumento()
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar asignaciones: " + e.getMessage());
        }
    }

    private void guardarProyectoServicio() {
        if (cbProyectoCodigo.getSelectedItem() == null || cbIdServicio.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Complete los campos obligatorios.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String idServicioStr = cbIdServicio.getSelectedItem().toString().split(" - ")[0];
            String fotografoDoc = null;
            if (cbFotografoDocumento.getSelectedIndex() > 0) {
                fotografoDoc = cbFotografoDocumento.getSelectedItem().toString().split(" - ")[0];
            }
            
            int id = txtIdProyectoServicio.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtIdProyectoServicio.getText().trim());

            LocalDate fechaEjec = dpFechaEjecucion.getDate();
            ProyectoServicio ps = new ProyectoServicio(
                    id,
                    cbProyectoCodigo.getSelectedItem().toString(),
                    Integer.parseInt(idServicioStr),
                    new BigDecimal(txtCosto.getText().trim().isEmpty() ? "0" : txtCosto.getText().trim()),
                    fechaEjec != null ? fechaEjec : LocalDate.now(),
                    cbEstado.getSelectedItem().toString(),
                    fotografoDoc
            );

            boolean exito;
            if (id == 0) {
                exito = proyectoServicioController.insertarProyectoServicio(ps);
            } else {
                exito = proyectoServicioController.actualizarProyectoServi(ps);
            }

            if (exito) {
                JOptionPane.showMessageDialog(this, "Asignación guardada con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatosTabla();
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar la asignación.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error en los datos ingresados: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarProyectoServicio() {
        String idStr = txtIdProyectoServicio.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione una asignación a eliminar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = Integer.parseInt(idStr);
        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar asignación con ID: " + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean exito = proyectoServicioController.eliminarProyectoServi(id);
            if (exito) {
                JOptionPane.showMessageDialog(this, "Asignación eliminada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatosTabla();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo eliminar.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarFormulario() {
        txtIdProyectoServicio.setText("");
        if (cbProyectoCodigo.getItemCount() > 0) cbProyectoCodigo.setSelectedIndex(0);
        if (cbIdServicio.getItemCount() > 0) cbIdServicio.setSelectedIndex(0);
        txtCosto.setText("");
        dpFechaEjecucion.clear();
        if (cbEstado.getItemCount() > 0) cbEstado.setSelectedIndex(0);
        if (cbFotografoDocumento.getItemCount() > 0) cbFotografoDocumento.setSelectedIndex(0);
        tableProyectoServicios.clearSelection();
    }
}
