package com.cole.todolist;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.sql.SQLException;

public class Main extends Application {
    private final TaskRepository repository = new TaskRepository();
    private final ListView<Task> taskList = new ListView<>();
    private final TextField titleField = new TextField();
    private final TextArea descriptionArea = new TextArea();
    private final CheckBox completedBox = new CheckBox("Completed");
    private final Label statusLabel = new Label("Add a task to get started.");

    @Override
    public void start(Stage stage) {
        Database.initialize();
        Label heading = new Label("My To-Do List");
        heading.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #243247;");
        titleField.setPromptText("Task title");
        descriptionArea.setPromptText("Description (optional)");
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setWrapText(true);

        Button addButton = new Button("Add Task");
        Button updateButton = new Button("Save Changes");
        Button deleteButton = new Button("Delete");
        Button clearButton = new Button("Clear");
        addButton.setOnAction(e -> addTask());
        updateButton.setOnAction(e -> updateTask());
        deleteButton.setOnAction(e -> deleteTask());
        clearButton.setOnAction(e -> clearForm());
        taskList.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldTask, selectedTask) -> showSelectedTask(selectedTask));

        VBox editor = new VBox(10, new Label("Task details"), titleField, descriptionArea,
                completedBox, new HBox(8, addButton, updateButton),
                new HBox(8, deleteButton, clearButton));
        editor.setPadding(new Insets(15));
        editor.setPrefWidth(300);
        editor.setStyle("-fx-background-color: #f1f5f9; -fx-background-radius: 10;");
        VBox listPanel = new VBox(10, new Label("Your tasks"), taskList);
        VBox.setVgrow(taskList, Priority.ALWAYS);
        HBox content = new HBox(18, listPanel, editor);
        HBox.setHgrow(listPanel, Priority.ALWAYS);
        statusLabel.setStyle("-fx-text-fill: #526174;");
        VBox root = new VBox(18, heading, content, statusLabel);
        root.setPadding(new Insets(22));
        root.setStyle("-fx-background-color: white;");
        stage.setTitle("To-Do List");
        stage.setScene(new Scene(root, 760, 500));
        stage.show();
        refreshTasks();
    }

    private void addTask() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            showMessage("Please enter a task title.");
            titleField.requestFocus();
            return;
        }
        try {
            repository.addTask(title, descriptionArea.getText().trim());
            clearForm(); refreshTasks(); showMessage("Task added.");
        } catch (SQLException e) {
            showMessage("Could not add task: " + e.getMessage());
        }
    }

    private void updateTask() {
        Task selected = taskList.getSelectionModel().getSelectedItem();
        if (selected == null) { showMessage("Select a task before saving changes."); return; }
        String title = titleField.getText().trim();
        if (title.isEmpty()) { showMessage("Task title cannot be empty."); return; }
        selected.setTitle(title);
        selected.setDescription(descriptionArea.getText().trim());
        selected.setCompleted(completedBox.isSelected());
        try {
            repository.updateTask(selected);
            refreshTasks(); clearForm(); showMessage("Task updated.");
        } catch (SQLException e) {
            showMessage("Could not update task: " + e.getMessage());
        }
    }

    private void deleteTask() {
        Task selected = taskList.getSelectionModel().getSelectedItem();
        if (selected == null) { showMessage("Select a task to delete."); return; }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete Task");
        confirmation.setHeaderText("Delete \"" + selected.getTitle() + "\"?");
        confirmation.setContentText("This action cannot be undone.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        try {
            repository.deleteTask(selected.getId());
            clearForm(); refreshTasks(); showMessage("Task deleted.");
        } catch (SQLException e) {
            showMessage("Could not delete task: " + e.getMessage());
        }
    }

    private void showSelectedTask(Task task) {
        if (task == null) return;
        titleField.setText(task.getTitle());
        descriptionArea.setText(task.getDescription());
        completedBox.setSelected(task.isCompleted());
    }

    private void refreshTasks() {
        try {
            taskList.setItems(FXCollections.observableArrayList(repository.getAllTasks()));
        } catch (SQLException e) {
            showMessage("Could not load tasks: " + e.getMessage());
        }
    }

    private void clearForm() {
        taskList.getSelectionModel().clearSelection();
        titleField.clear(); descriptionArea.clear(); completedBox.setSelected(false);
    }

    private void showMessage(String message) { statusLabel.setText(message); }

    public static void main(String[] args) { launch(args); }
}
