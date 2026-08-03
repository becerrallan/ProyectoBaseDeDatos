package org.example.Views;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.Controller.ProyectoController;
import org.example.Model.DAO.DisenadoraDAO;
import org.example.Model.DAO.PropiedadDAO;
import org.example.Model.DAO.ProyectoDAO;
import org.example.Model.Entity.Disenadora;
import org.example.Model.Entity.Propiedad;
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

public class ProyectoView extends JPanel {

    private ProyectoController proyectoController;
    private PropiedadDAO propiedadDAO;
    private DisenadoraDAO disenadoraDAO;

    private JTable tableProyectos;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField txtSearch;

    // Campos del formulario
    private JTextField txtCodigo;
    private JComboBox<String> cbIdPropiedad;
    private JComboBox<String> cbDisenadoraDocumento;
    private DatePicker dpFechaSolicitud;
    private DatePicker dpFechaVisita;
    private DatePicker dpFechaInicio;
    private DatePicker dpFechaFin;
    private JComboBox<String> cbEstado;
    private JTextField txtPresupuesto;
    private JTextField txtCostoFinal;
    private JComboBox<String> cbPrioridad;
    private JTextField txtObservaciones;

    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    public ProyectoView() {
        this.proyectoController = new ProyectoController(new ProyectoDAO());
        this.propiedadDAO = new PropiedadDAO();
        this.disenadoraDAO = new DisenadoraDAO();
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

        JLabel lblTitle = new JLabel("📁 Gestión de Proyectos");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(350, 38));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "🔍 Buscar proyecto...");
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
        panel.setPreferredSize(new Dimension(350, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(" Datos del Proyecto "),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        txtCodigo = new JTextField();
        cbIdPropiedad = new JComboBox<>();
        cargarOpcionesPropiedad();

        cbDisenadoraDocumento = new JComboBox<>();
        cargarOpcionesDisenadora();

        dpFechaSolicitud = new DatePicker();

        dpFechaVisita = new DatePicker();

        dpFechaInicio = new DatePicker();

        dpFechaFin = new DatePicker();

        cbEstado = new JComboBox<>(OpcionesFormulario.ESTADOS_PROYECTO);
        txtPresupuesto = new JTextField();
        UIUtils.aplicarFiltroDecimal(txtPresupuesto);
        txtCostoFinal = new JTextField();
        UIUtils.aplicarFiltroDecimal(txtCostoFinal);
        cbPrioridad = new JComboBox<>(OpcionesFormulario.PRIORIDADES_PROYECTO);
        txtObservaciones = new JTextField();

        addFormField(panel, gbc, "Código:", txtCodigo);
        addFormField(panel, gbc, "Propiedad:", cbIdPropiedad);
        addFormField(panel, gbc, "Diseñadora:", cbDisenadoraDocumento);
        addFormField(panel, gbc, "Fecha Solicitud:", dpFechaSolicitud);
        addFormField(panel, gbc, "Fecha Visita:", dpFechaVisita);
        addFormField(panel, gbc, "Fecha Inicio:", dpFechaInicio);
        addFormField(panel, gbc, "Fecha Fin:", dpFechaFin);
        addFormField(panel, gbc, "Estado:", cbEstado);
        addFormField(panel, gbc, "Presupuesto:", txtPresupuesto);
        addFormField(panel, gbc, "Costo Final:", txtCostoFinal);
        addFormField(panel, gbc, "Prioridad:", cbPrioridad);
        addFormField(panel, gbc, "Observaciones:", txtObservaciones);

        // Botones de Acción
        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        btnPanel.setOpaque(false);

        btnGuardar = new JButton("Guardar");
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; bold: true");
        btnGuardar.addActionListener(e -> guardarProyecto());

        btnEliminar = new JButton("Eliminar");
        btnEliminar.putClientProperty(FlatClientProperties.STYLE, "background: #c0392b; foreground: #ffffff; bold: true");
        btnEliminar.addActionListener(e -> eliminarProyecto());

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
        gbc.weightx = 0.35;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(comp, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
    }

    private void cargarOpcionesPropiedad() {
        cbIdPropiedad.removeAllItems();
        List<Propiedad> propiedades = propiedadDAO.listarPropiedades();
        if (propiedades != null) {
            for (Propiedad p : propiedades) {
                cbIdPropiedad.addItem(p.getIdPropiedad() + " - " + p.getDireccion());
            }
        }
    }

    private void cargarOpcionesDisenadora() {
        cbDisenadoraDocumento.removeAllItems();
        List<Disenadora> disenadoras = disenadoraDAO.listarDisenadoras();
        if (disenadoras != null) {
            for (Disenadora d : disenadoras) {
                cbDisenadoraDocumento.addItem(d.getDocumento() + " - " + d.getNombre() + " " + d.getApellido());
            }
        }
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(" Listado de Proyectos "));

        String[] columnas = {"Código", "ID Propiedad", "Diseñadora", "F. Solicitud", "F. Visita", "F. Inicio", "F. Fin", "Estado", "Presupuesto", "Costo Final", "Prioridad", "Observaciones"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableProyectos = new JTable(tableModel);
        tableProyectos.setRowHeight(28);
        tableProyectos.getTableHeader().setReorderingAllowed(false);
        tableProyectos.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tableProyectos.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        rowSorter = new TableRowSorter<>(tableModel);
        tableProyectos.setRowSorter(rowSorter);

        // Selección de fila llena el formulario
        tableProyectos.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = tableProyectos.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = tableProyectos.convertRowIndexToModel(selectedRow);
                txtCodigo.setText(tableModel.getValueAt(modelRow, 0) != null ? tableModel.getValueAt(modelRow, 0).toString() : "");
                seleccionarItemComboBox(cbIdPropiedad, tableModel.getValueAt(modelRow, 1).toString());
                seleccionarItemComboBox(cbDisenadoraDocumento, tableModel.getValueAt(modelRow, 2).toString());
                if (tableModel.getValueAt(modelRow, 3) != null && !tableModel.getValueAt(modelRow, 3).toString().isEmpty()) dpFechaSolicitud.setDate(LocalDate.parse(tableModel.getValueAt(modelRow, 3).toString())); else dpFechaSolicitud.clear();
                if (tableModel.getValueAt(modelRow, 4) != null && !tableModel.getValueAt(modelRow, 4).toString().isEmpty()) dpFechaVisita.setDate(LocalDate.parse(tableModel.getValueAt(modelRow, 4).toString())); else dpFechaVisita.clear();
                if (tableModel.getValueAt(modelRow, 5) != null && !tableModel.getValueAt(modelRow, 5).toString().isEmpty()) dpFechaInicio.setDate(LocalDate.parse(tableModel.getValueAt(modelRow, 5).toString())); else dpFechaInicio.clear();
                if (tableModel.getValueAt(modelRow, 6) != null && !tableModel.getValueAt(modelRow, 6).toString().isEmpty()) dpFechaFin.setDate(LocalDate.parse(tableModel.getValueAt(modelRow, 6).toString())); else dpFechaFin.clear();
                cbEstado.setSelectedItem(tableModel.getValueAt(modelRow, 7) != null ? tableModel.getValueAt(modelRow, 7).toString() : "");
                txtPresupuesto.setText(tableModel.getValueAt(modelRow, 8) != null ? tableModel.getValueAt(modelRow, 8).toString() : "");
                txtCostoFinal.setText(tableModel.getValueAt(modelRow, 9) != null ? tableModel.getValueAt(modelRow, 9).toString() : "");
                cbPrioridad.setSelectedItem(tableModel.getValueAt(modelRow, 10) != null ? tableModel.getValueAt(modelRow, 10).toString() : "");
                txtObservaciones.setText(tableModel.getValueAt(modelRow, 11) != null ? tableModel.getValueAt(modelRow, 11).toString() : "");
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableProyectos);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void seleccionarItemComboBox(JComboBox<String> comboBox, String prefix) {
        if (prefix == null || prefix.isEmpty()) return;
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            String item = comboBox.getItemAt(i);
            if (item != null && item.startsWith(prefix)) {
                comboBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private void cargarDatosTabla() {
        tableModel.setRowCount(0);
        try {
            List<Proyecto> proyectos = proyectoController.listarProyectos();
            if (proyectos != null) {
                for (Proyecto p : proyectos) {
                    tableModel.addRow(new Object[]{
                            p.getCodigo(),
                            p.getIdPropiedad(),
                            p.getDisenadoraDocumento(),
                            p.getFechaSolicitud(),
                            p.getFechaVisita(),
                            p.getFechaInicio(),
                            p.getFechaFin(),
                            p.getEstado(),
                            p.getPresupuesto(),
                            p.getCostoFinal(),
                            p.getPrioridad(),
                            p.getObservaciones()
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar proyectos: " + e.getMessage());
        }
    }

    private void guardarProyecto() {
        if (txtCodigo.getText().trim().isEmpty() || cbIdPropiedad.getSelectedItem() == null || cbDisenadoraDocumento.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Por favor complete los campos obligatorios (Código, Propiedad, Diseñadora).", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String codigo = txtCodigo.getText().trim();
            int idPropiedad = Integer.parseInt(((String) cbIdPropiedad.getSelectedItem()).split(" - ")[0]);
            String disenadoraDoc = ((String) cbDisenadoraDocumento.getSelectedItem()).split(" - ")[0];
            
            LocalDate fSolicitud = dpFechaSolicitud.getDate();
            LocalDate fVisita = dpFechaVisita.getDate();
            LocalDate fInicio = dpFechaInicio.getDate();
            LocalDate fFin = dpFechaFin.getDate();

            String estado = cbEstado.getSelectedItem().toString();
            BigDecimal presupuesto = txtPresupuesto.getText().trim().isEmpty() ? BigDecimal.ZERO : new BigDecimal(txtPresupuesto.getText().trim());
            BigDecimal costoFinal = txtCostoFinal.getText().trim().isEmpty() ? BigDecimal.ZERO : new BigDecimal(txtCostoFinal.getText().trim());
            String prioridad = cbPrioridad.getSelectedItem().toString();
            String observaciones = txtObservaciones.getText().trim();

            Proyecto proyecto = new Proyecto(codigo, idPropiedad, disenadoraDoc, fSolicitud, fVisita, fInicio, fFin, estado, presupuesto, costoFinal, prioridad, observaciones);

            // Intentamos insertar o actualizar. Para simplicidad, podemos usar actualizar si ya existe o manejarlo por DAO,
            // pero dado que no hay validación de existencia en la interfaz explícitamente y el código es manual, usamos la UI del ejemplo
            // En un flujo real habría que verificar si ya existe. Asumimos que insertar sirve. 
            // Podríamos intentar insertar y si falla actualizar, o usar los métodos del controlador dependiendo del caso de uso
            boolean exito = proyectoController.insertarProyecto(proyecto);
            if (!exito) {
                // Si la inserción falló, probemos con actualización (común si la PK ya existe)
                exito = proyectoController.actualizarProyecto(proyecto);
            }

            if (exito) {
                JOptionPane.showMessageDialog(this, "Proyecto guardado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatosTabla();
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar el proyecto en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Formato de fecha inválido. Utilice YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese valores numéricos válidos en presupuesto y costo.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarProyecto() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione o ingrese un código de proyecto a eliminar.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar el proyecto con código: " + codigo + "?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean exito = proyectoController.eliminarProyecto(codigo);
            if (exito) {
                JOptionPane.showMessageDialog(this, "Proyecto eliminado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarDatosTabla();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo eliminar el proyecto.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarFormulario() {
        txtCodigo.setText("");
        if (cbIdPropiedad.getItemCount() > 0) cbIdPropiedad.setSelectedIndex(0);
        if (cbDisenadoraDocumento.getItemCount() > 0) cbDisenadoraDocumento.setSelectedIndex(0);
        dpFechaSolicitud.clear();
        dpFechaVisita.clear();
        dpFechaInicio.clear();
        dpFechaFin.clear();
        if (cbEstado.getItemCount() > 0) cbEstado.setSelectedIndex(0);
        txtPresupuesto.setText("");
        txtCostoFinal.setText("");
        if (cbPrioridad.getItemCount() > 0) cbPrioridad.setSelectedIndex(0);
        txtObservaciones.setText("");
        tableProyectos.clearSelection();
    }
}
