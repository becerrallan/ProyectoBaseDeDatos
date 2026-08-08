package org.example.Views;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

import java.util.function.Consumer;

public class GenericCrudView<T> extends StackPane {

    private static final int PAGE_SIZE = 10;

    private final String titleText;
    private final String subtitleText;
    
    protected TableView<T> table;
    protected final ObservableList<T> masterData = FXCollections.observableArrayList();
    private final FilteredList<T> filteredData = new FilteredList<>(masterData, item -> true);
    private final ObservableList<T> pageData = FXCollections.observableArrayList();
    protected TextField searchField;
    protected ComboBox<String> filterCombo;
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
        searchField.setPromptText("Buscar en registros...");
        searchField.getStyleClass().add("search-field");
        searchField.setPrefWidth(400);
        searchBox.getChildren().addAll(lblSearch, searchField);
        
        VBox filterBox = new VBox(5);
        Label lblFilter = new Label("FILTRAR POR");
        lblFilter.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #9ca3af;");
        filterCombo = new ComboBox<>();
        filterCombo.getItems().add("Todos");
        filterCombo.getSelectionModel().selectFirst();
        filterCombo.setPrefWidth(200);
        filterCombo.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e5e7eb; -fx-border-radius: 5;");
        filterBox.getChildren().addAll(lblFilter, filterCombo);
        
        filtersArea.setLeft(searchBox);
        filtersArea.setRight(filterBox);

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
        searchField.textProperty().addListener((observable, oldValue, newValue) -> aplicarFiltro(newValue));
        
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
        masterData.setAll(data == null ? FXCollections.observableArrayList() : data);
        aplicarFiltro(searchField.getText());
    }

    private void aplicarFiltro(String text) {
        String normalized = text == null ? "" : text.trim().toLowerCase();
        filteredData.setPredicate(item -> normalized.isEmpty()
                || item.toString().toLowerCase().contains(normalized)
                || matchItem(item, normalized));
        currentPage = 0;
        actualizarPagina();
    }
    
    protected boolean matchItem(T item, String lowerCaseFilter) {
        return false;
    }
    
    private int calcularTotalPaginas() {
        return Math.max(1, (int) Math.ceil(filteredData.size() / (double) PAGE_SIZE));
    }

    private void actualizarPagina() {
        if (paginationLabel == null || btnPrev == null || btnPage == null || btnNext == null) return;

        int totalRegistros = filteredData.size();
        int totalPaginas = calcularTotalPaginas();
        currentPage = Math.max(0, Math.min(currentPage, totalPaginas - 1));

        int desde = Math.min(currentPage * PAGE_SIZE, totalRegistros);
        int hasta = Math.min(desde + PAGE_SIZE, totalRegistros);
        pageData.setAll(filteredData.subList(desde, hasta));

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
