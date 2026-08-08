package org.example.Views;

import javafx.geometry.Pos;
import javafx.scene.control.TableCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;
import java.util.function.Consumer;

public class HoverActionTableCell<T> extends TableCell<T, Void> {

    private final HBox pane;
    
    public HoverActionTableCell(Consumer<T> onEdit, Consumer<T> onDelete) {
        pane = new HBox(15);
        pane.setAlignment(Pos.CENTER);
        
        // Edit Button (Blue Pencil)
        StackPane editBtn = new StackPane();
        editBtn.getStyleClass().add("action-btn-edit");
        
        SVGPath editIcon = new SVGPath();
        editIcon.setContent("M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z");
        editIcon.getStyleClass().add("glyph-icon");
        // Default color blueish
        editIcon.setStyle("-fx-fill: #387BFF;");
        // scale down
        editIcon.setScaleX(0.7);
        editIcon.setScaleY(0.7);
        
        editBtn.getChildren().add(editIcon);
        editBtn.setOnMouseClicked(e -> {
            T item = getTableView().getItems().get(getIndex());
            if (onEdit != null) onEdit.accept(item);
        });

        // Delete Button (Red Trash)
        StackPane deleteBtn = new StackPane();
        deleteBtn.getStyleClass().add("action-btn-delete");
        
        SVGPath deleteIcon = new SVGPath();
        deleteIcon.setContent("M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z");
        deleteIcon.getStyleClass().add("glyph-icon");
        // Default color reddish
        deleteIcon.setStyle("-fx-fill: #ef4444;");
        deleteIcon.setScaleX(0.7);
        deleteIcon.setScaleY(0.7);
        
        deleteBtn.getChildren().add(deleteIcon);
        deleteBtn.setOnMouseClicked(e -> {
            T item = getTableView().getItems().get(getIndex());
            if (onDelete != null) onDelete.accept(item);
        });

        pane.getChildren().addAll(editBtn, deleteBtn);
        
        // Initially hide the action buttons
        pane.setVisible(false);
        
        // Setup row hover visibility
        this.tableRowProperty().addListener((obs, oldRow, newRow) -> {
            if (newRow != null) {
                newRow.hoverProperty().addListener((o, wasHovered, isHovered) -> {
                    if (newRow.getItem() != null) {
                        pane.setVisible(isHovered);
                    }
                });
            }
        });
    }

    @Override
    protected void updateItem(Void item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || getTableRow() == null || getTableRow().getItem() == null) {
            setGraphic(null);
        } else {
            setGraphic(pane);
            // Check current hover state of the row just in case
            pane.setVisible(getTableRow().isHover());
        }
    }
}
