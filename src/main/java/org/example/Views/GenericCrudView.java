package org.example.Views;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

import java.util.function.Consumer;

public class GenericCrudView<T> extends StackPane {

    private final String titleText;
    private final String subtitleText;
    
    protected TableView<T> table;
    protected ObservableList<T> masterData = FXCollections.observableArrayList();
    protected TextField searchField;
    protected ComboBox<String> filterCombo;
    protected Label paginationLabel;
    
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
        VBox.setVgrow(table, Priority.ALWAYS);
        
        // 4. Pagination
        BorderPane paginationArea = new BorderPane();
        paginationArea.getStyleClass().add("pagination-container");
        
        paginationLabel = new Label("Mostrando 0 registros");
        paginationLabel.getStyleClass().add("pagination-label");
        
        HBox pageButtons = new HBox(5);
        Button btnPrev = new Button("<");
        btnPrev.getStyleClass().add("pagination-btn");
        Button btnPage = new Button("1");
        btnPage.getStyleClass().add("pagination-btn");
        btnPage.setStyle("-fx-background-color: #f3f4f6; -fx-font-weight: bold;");
        Button btnNext = new Button(">");
        btnNext.getStyleClass().add("pagination-btn");
        pageButtons.getChildren().addAll(btnPrev, btnPage, btnNext);
        
        paginationArea.setLeft(paginationLabel);
        paginationArea.setRight(pageButtons);

        mainCard.getChildren().addAll(header, filtersArea, table, paginationArea);
        this.getChildren().add(mainCard);
    }
    
    public void setActions(Runnable onAdd, Consumer<T> onEdit, Consumer<T> onDelete) {
        this.onAddAction = onAdd;
        this.onEditAction = onEdit;
        this.onDeleteAction = onDelete;
        addActionColumn();
    }
    
    protected void addColumn(String header, String propertyName) {
        TableColumn<T, String> col = new TableColumn<>(header);
        col.setCellValueFactory(new PropertyValueFactory<>(propertyName));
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
        this.masterData = data;
        FilteredList<T> filteredData = new FilteredList<>(masterData, p -> true);
        
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(item -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase();
                // Simple generic search: check if toString contains it
                // Override in subclasses for specific property checks if needed
                return item.toString().toLowerCase().contains(lowerCaseFilter) || matchItem(item, lowerCaseFilter);
            });
            updatePagination(filteredData.size());
        });
        
        table.setItems(filteredData);
        updatePagination(filteredData.size());
    }
    
    protected boolean matchItem(T item, String lowerCaseFilter) {
        return false;
    }
    
    private void updatePagination(int count) {
        paginationLabel.setText("Mostrando " + count + " registros");
    }
}
