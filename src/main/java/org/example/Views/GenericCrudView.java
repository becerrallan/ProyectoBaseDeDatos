package org.example.Views;

import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.util.List;
import java.util.function.Consumer;

public class GenericCrudView<T> extends StackPane {

    private static final int PAGE_SIZE = 10;

    private final String titleText;
    private final String subtitleText;
    
    protected TableView<T> table;
    protected final ObservableList<T> masterData = FXCollections.observableArrayList();
    private final ObservableList<T> pageData = FXCollections.observableArrayList();
    private final PauseTransition searchDelay = new PauseTransition(Duration.millis(350));
    protected TextField searchField;
    protected Label paginationLabel;
    private Button btnPrev;
    private Button btnPage;
    private Button btnNext;
    private int currentPage = 0;
    
    private Consumer<T> onEditAction;
    private Consumer<T> onDeleteAction;
    private Runnable onAddAction;

    public GenericCrudView(String title, String subtitle) {
        this.titleText = title;
        this.subtitleText = subtitle;
        
        initUI();
    }

    private void initUI() {
        VBox mainCard = new VBox(20);
        mainCard.getStyleClass().add("main-card");

        // 1. Header (Title + Add Button)
        BorderPane header = new BorderPane();
        
        VBox titleBox = new VBox(5);
        Label titleLabel = new Label(titleText);
        titleLabel.getStyleClass().add("card-title");
        Label subtitleLabel = new Label(subtitleText);
        subtitleLabel.getStyleClass().add("card-subtitle");
        titleBox.getChildren().addAll(titleLabel, subtitleLabel);
        
        Button btnAdd = new Button("+ Añadir Nuevo");
        btnAdd.getStyleClass().add("btn-primary");
        btnAdd.setOnAction(e -> {
            if (onAddAction != null) onAddAction.run();
        });
        
        header.setLeft(titleBox);
        header.setRight(btnAdd);
        BorderPane.setAlignment(btnAdd, Pos.CENTER_RIGHT);

        // 2. Search & Filters
        BorderPane filtersArea = new BorderPane();
        filtersArea.setPadding(new Insets(15, 0, 15, 0));
        
        VBox searchBox = new VBox(5);
        Label lblSearch = new Label("BUSCAR");
        lblSearch.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #9ca3af;");
        searchField = new TextField();
        searchField.setPromptText("Buscar mediante PostgreSQL...");
        searchField.getStyleClass().add("search-field");
        searchField.setPrefWidth(400);
        searchBox.getChildren().addAll(lblSearch, searchField);
        
        filtersArea.setLeft(searchBox);

        // 3. Table
        table = new TableView<>();
        table.getStyleClass().add("table-view");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No hay registros para mostrar"));
        table.setRowFactory(view -> {
            TableRow<T> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2
                        && !row.isEmpty() && onEditAction != null) {
                    onEditAction.accept(row.getItem());
                }
            });
            return row;
        });
        table.setItems(pageData);
        VBox.setVgrow(table, Priority.ALWAYS);
        searchDelay.setOnFinished(event -> ejecutarBusquedaEnPostgreSQL(searchField.getText()));
        searchField.textProperty().addListener((observable, oldValue, newValue) ->
                searchDelay.playFromStart());
        
        // 4. Pagination
        BorderPane paginationArea = new BorderPane();
        paginationArea.getStyleClass().add("pagination-container");
        
        paginationLabel = new Label("Mostrando 0 registros");
        paginationLabel.getStyleClass().add("pagination-label");
        
        HBox pageButtons = new HBox(5);
        btnPrev = new Button("<");
        btnPrev.getStyleClass().add("pagination-btn");
        btnPrev.setOnAction(event -> {
            if (currentPage > 0) {
                currentPage--;
                actualizarPagina();
            }
        });

        btnPage = new Button("1 / 1");
        btnPage.getStyleClass().add("pagination-btn");
        btnPage.setStyle("-fx-background-color: #f3f4f6; -fx-font-weight: bold;");
        btnPage.setFocusTraversable(false);

        btnNext = new Button(">");
        btnNext.getStyleClass().add("pagination-btn");
        btnNext.setOnAction(event -> {
            if (currentPage + 1 < calcularTotalPaginas()) {
                currentPage++;
                actualizarPagina();
            }
        });
        pageButtons.getChildren().addAll(btnPrev, btnPage, btnNext);
        
        paginationArea.setLeft(paginationLabel);
        paginationArea.setRight(pageButtons);

        mainCard.getChildren().addAll(header, filtersArea, table, paginationArea);
        this.getChildren().add(mainCard);
        actualizarPagina();
    }
    
    public void setActions(Runnable onAdd, Consumer<T> onEdit, Consumer<T> onDelete) {
        this.onAddAction = onAdd;
        this.onEditAction = onEdit;
        this.onDeleteAction = onDelete;
        addActionColumn();
    }
    
    protected void addColumn(String header, String propertyName) {
        TableColumn<T, Object> col = new TableColumn<>(header);
        col.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        table.getColumns().add(col);
    }

    protected void addMoneyColumn(String header, String propertyName) {
        TableColumn<T, Object> col = new TableColumn<>(header);
        col.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        col.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : UIValidationUtils.formatearMoneda(item));
            }
        });
        table.getColumns().add(col);
    }

    protected void addDateColumn(String header, String propertyName) {
        TableColumn<T, Object> col = new TableColumn<>(header);
        col.setCellValueFactory(new PropertyValueFactory<>(propertyName));
        col.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : UIValidationUtils.formatearFecha(item));
            }
        });
        table.getColumns().add(col);
    }
    
    private void addActionColumn() {
        TableColumn<T, Void> actionCol = new TableColumn<>("ACCIONES");
        actionCol.setCellFactory(param -> new HoverActionTableCell<>(onEditAction, onDeleteAction));
        actionCol.setPrefWidth(120);
        actionCol.setMaxWidth(150);
        actionCol.setMinWidth(100);
        table.getColumns().add(actionCol);
    }
    
    public void setData(ObservableList<T> data) {
        if (searchField != null && !searchField.getText().isBlank()) {
            ejecutarBusquedaEnPostgreSQL(searchField.getText());
            return;
        }
        masterData.setAll(data == null ? FXCollections.observableArrayList() : data);
        currentPage = 0;
        actualizarPagina();
    }

    private void ejecutarBusquedaEnPostgreSQL(String text) {
        try {
            List<T> resultados = buscarEnBaseDeDatos(text == null ? "" : text.trim());
            if (resultados != null) {
                masterData.setAll(resultados);
                currentPage = 0;
                actualizarPagina();
            }
        } catch (RuntimeException error) {
            UIValidationUtils.error(error.getMessage());
        }
    }

    /**
     * Cada módulo sobrescribe este método y llama a su función fn_buscar_*.
     * Devolver null mantiene los datos actuales y evita cualquier filtrado local.
     */
    protected List<T> buscarEnBaseDeDatos(String termino) {
        return null;
    }
    
    private int calcularTotalPaginas() {
        return Math.max(1, (int) Math.ceil(masterData.size() / (double) PAGE_SIZE));
    }

    private void actualizarPagina() {
        if (paginationLabel == null || btnPrev == null || btnPage == null || btnNext == null) return;

        int totalRegistros = masterData.size();
        int totalPaginas = calcularTotalPaginas();
        currentPage = Math.max(0, Math.min(currentPage, totalPaginas - 1));

        int desde = Math.min(currentPage * PAGE_SIZE, totalRegistros);
        int hasta = Math.min(desde + PAGE_SIZE, totalRegistros);
        pageData.setAll(masterData.subList(desde, hasta));

        if (totalRegistros == 0) {
            paginationLabel.setText("Mostrando 0 registros");
        } else {
            paginationLabel.setText("Mostrando " + (desde + 1) + "-" + hasta
                    + " de " + totalRegistros + " registros");
        }

        btnPage.setText((currentPage + 1) + " / " + totalPaginas);
        btnPrev.setDisable(currentPage == 0);
        btnNext.setDisable(currentPage >= totalPaginas - 1);
    }
}
