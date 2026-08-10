package org.example.Views;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.Controller.FotografoController;
import org.example.Model.DAO.BusquedaDAO;
import org.example.Model.DAO.FotografoDAO;
import org.example.Model.Entity.Fotografo;

import java.math.BigDecimal;
import java.util.List;

public class FotografoView extends GenericCrudView<Fotografo> {

    private final FotografoController fotografoController;
    private final BusquedaDAO busquedaDAO = new BusquedaDAO();

    private TextField txtDocumento;
    private TextField txtNombre;
    private TextField txtTelefono;
    private TextField txtEmail;
    private TextField txtTarifaSesion;
    private TextField txtPortafolioUrl;

    private Stage formStage;

    public FotografoView() {
        super("Gestión de Fotógrafos", "Ver, buscar y administrar registros");
        this.fotografoController = new FotografoController(new FotografoDAO());

        setupColumns();
        setupActions();
        crearDialogoFormulario();
        cargarDatosTabla();
    }

    private void setupColumns() {
        addColumn("DOCUMENTO", "documento");
        addColumn("NOMBRE", "nombre");
        addColumn("TELÉFONO", "telefono");
        addColumn("EMAIL", "email");
        addMoneyColumn("TARIFA SESIÓN", "tarifaSesion");
        addColumn("PORTAFOLIO", "portafolioUrl");
    }

    private void setupActions() {
        setActions(
            () -> mostrarDialogoFormulario(null),
            f -> mostrarDialogoFormulario(f),
            f -> eliminarFotografo(f)
        );
    }

    @Override
    protected List<Fotografo> buscarEnBaseDeDatos(String termino) {
        return busquedaDAO.buscarFotografos(termino);
    }

    private void crearDialogoFormulario() {
        formStage = new Stage();
        formStage.initModality(Modality.APPLICATION_MODAL);
        formStage.setTitle("Formulario de Fotógrafo");
        formStage.setResizable(false);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(12);
        grid.setHgap(10);
        grid.setStyle("-fx-background-color: #ffffff;");

        txtDocumento = new TextField();
        txtNombre = new TextField();
        txtTelefono = new TextField();
        txtEmail = new TextField();
        txtTarifaSesion = new TextField();
        txtPortafolioUrl = new TextField();
        UIValidationUtils.ejemplo(txtDocumento, "Ej.: 0912345678");
        UIValidationUtils.ejemplo(txtNombre, "Ej.: Andrea Pérez");
        UIValidationUtils.ejemplo(txtTelefono, "Ej.: 0987654321");
        UIValidationUtils.ejemplo(txtEmail, "Ej.: foto@correo.com");
        UIValidationUtils.ejemplo(txtTarifaSesion, "Ej.: 150,00");
        UIValidationUtils.ejemplo(txtPortafolioUrl, "Ej.: https://portafolio.com");
        UIValidationUtils.soloEnteros(txtDocumento, 13);
        UIValidationUtils.soloLetras(txtNombre, 100);
        UIValidationUtils.telefono(txtTelefono);
        UIValidationUtils.limitarTexto(txtEmail, 100);
        UIValidationUtils.soloDecimales(txtTarifaSesion, 10, 2);
        UIValidationUtils.limitarTexto(txtPortafolioUrl, 100);

        int row = 0;
        addFormField(grid, "Documento *:", txtDocumento, row++);
        addFormField(grid, "Nombre *:", txtNombre, row++);
        addFormField(grid, "Teléfono:", txtTelefono, row++);
        addFormField(grid, "Email:", txtEmail, row++);
        addFormField(grid, "Tarifa Sesión *:", txtTarifaSesion, row++);
        addFormField(grid, "Portafolio URL:", txtPortafolioUrl, row++);

        HBox btnBox = new HBox(10);
        btnBox.setPadding(new Insets(15, 0, 0, 0));
        
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnCancelar.setOnAction(e -> formStage.close());
        
        Button btnGuardar = new Button("Guardar");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnGuardar.setOnAction(e -> guardarFotografo());
        UIValidationUtils.desactivarSiInvalido(btnGuardar, () ->
                        UIValidationUtils.documentoNumericoValido(txtDocumento.getText(), 6, 13)
                        && UIValidationUtils.textoValido(txtNombre.getText(), 2, 100)
                        && UIValidationUtils.nombreValido(txtNombre.getText())
                        && UIValidationUtils.telefonoValido(txtTelefono.getText())
                        && UIValidationUtils.emailValido(txtEmail.getText())
                        && UIValidationUtils.decimalPositivo(txtTarifaSesion.getText()) != null
                        && UIValidationUtils.urlValida(txtPortafolioUrl.getText()),
                txtDocumento.textProperty(), txtNombre.textProperty(), txtTelefono.textProperty(),
                txtEmail.textProperty(), txtTarifaSesion.textProperty(), txtPortafolioUrl.textProperty());

        btnBox.getChildren().addAll(btnCancelar, btnGuardar);
        grid.add(btnBox, 0, row, 2, 1);

        Scene scene = new Scene(grid, 400, 320);
        formStage.setScene(scene);
    }

    private void addFormField(GridPane grid, String label, Control control, int row) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 13px;");
        control.setPrefWidth(220);
        if (control instanceof TextField || control instanceof ComboBox) {
            control.setStyle("-fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #e5e7eb; -fx-background-color: #ffffff;");
        }
        grid.add(lbl, 0, row);
        grid.add(control, 1, row);
    }

    private void mostrarDialogoFormulario(Fotografo f) {
        if (f != null) {
            txtDocumento.setEditable(false);
            txtDocumento.setText(f.getDocumento());
            txtNombre.setText(f.getNombre());
            txtTelefono.setText(f.getTelefono());
            txtEmail.setText(f.getEmail());
            txtTarifaSesion.setText(f.getTarifaSesion() != null ? f.getTarifaSesion().toString() : "");
            txtPortafolioUrl.setText(f.getPortafolioUrl());
        } else {
            txtDocumento.setEditable(true);
            txtDocumento.clear();
            txtNombre.clear();
            txtTelefono.clear();
            txtEmail.clear();
            txtTarifaSesion.clear();
            txtPortafolioUrl.clear();
        }
        if (formStage.getOwner() == null && this.getScene() != null) {
            formStage.initOwner(this.getScene().getWindow());
        }
        formStage.showAndWait();
    }

    private void cargarDatosTabla() {
        try {
            var fotografos = fotografoController.listarFotografos();
            if (fotografos != null) {
                setData(FXCollections.observableArrayList(fotografos));
            }
        } catch (Exception e) {
            System.err.println("Error al cargar fotógrafos: " + e.getMessage());
        }
    }

    private void guardarFotografo() {
        if (!UIValidationUtils.documentoNumericoValido(txtDocumento.getText().trim(), 6, 13)) {
            UIValidationUtils.advertencia("El documento debe contener entre 6 y 13 dígitos."); return;
        }
        if (!UIValidationUtils.nombreValido(txtNombre.getText().trim())) {
            UIValidationUtils.advertencia("El nombre solo puede contener letras y separadores habituales."); return;
        }
        if (!UIValidationUtils.telefonoValido(txtTelefono.getText().trim())) {
            UIValidationUtils.advertencia("El teléfono debe contener entre 7 y 15 dígitos."); return;
        }
        if (!UIValidationUtils.emailValido(txtEmail.getText().trim())) {
            UIValidationUtils.advertencia("Ingrese un correo electrónico válido."); return;
        }
        if (!UIValidationUtils.urlValida(txtPortafolioUrl.getText().trim())) {
            UIValidationUtils.advertencia("El portafolio debe comenzar con http:// o https://."); return;
        }
        BigDecimal tarifa = UIValidationUtils.decimalPositivo(txtTarifaSesion.getText());
        if (tarifa == null) { UIValidationUtils.advertencia("La tarifa debe ser mayor que cero."); return; }
        String portafolio = txtPortafolioUrl.getText().trim();
        if (!portafolio.isEmpty() && !portafolio.matches("https?://.+")) {
            UIValidationUtils.advertencia("La URL del portafolio debe comenzar con http:// o https://."); return;
        }

        Fotografo f = new Fotografo();
        f.setDocumento(txtDocumento.getText().trim());
        f.setNombre(txtNombre.getText().trim());
        f.setTelefono(txtTelefono.getText().trim());
        f.setEmail(txtEmail.getText().trim());
        f.setTarifaSesion(tarifa);
        f.setPortafolioUrl(portafolio);

        boolean exito;
        if (txtDocumento.isEditable()) {
            exito = fotografoController.insertarFotografo(f);
        } else {
            exito = fotografoController.actualizarFotografo(f);
        }

        if (exito) {
            formStage.close();
            cargarDatosTabla();
            UIValidationUtils.exito("Fotógrafo guardado correctamente.");
        } else {
            UIValidationUtils.error("No se pudo guardar el fotógrafo. Verifique que el documento no esté duplicado.");
        }
    }

    private void eliminarFotografo(Fotografo f) {
        if (!UIValidationUtils.confirmarEliminacion("al fotógrafo " + f.getNombre())) return;
        if (fotografoController.eliminarFotografo(f.getDocumento())) {
            cargarDatosTabla();
            UIValidationUtils.exito("Fotógrafo eliminado correctamente.");
        } else {
            UIValidationUtils.error("No se pudo eliminar porque puede estar asignado a un servicio.");
        }
    }
}
