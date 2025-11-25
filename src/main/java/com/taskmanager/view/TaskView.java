package com.taskmanager.view;

import java.time.LocalDate;
import java.util.Optional;

import com.taskmanager.controller.TaskController;
import com.taskmanager.model.Task;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * タスク管理のビュークラス
 */
public class TaskView {
    private final BorderPane root;
    private final TaskController controller;
    private final TableView<Task> taskTable;
    private final ObservableList<Task> taskList;
    
    // フィルター用コントロール
    private ComboBox<String> statusFilter;
    private ComboBox<String> priorityFilter;
    private TextField searchField;
    
    // 統計表示ラベル
    private Label totalLabel, completedLabel, inProgressLabel, notStartedLabel, overdueLabel;
    
    public TaskView() {
        this.root = new BorderPane();
        this.controller = new TaskController();
        this.taskList = FXCollections.observableArrayList();
        this.taskTable = createTaskTable();
        
        setupUI();
        loadTasks();
        updateStatistics();
    }
    
    /**
     * UIのセットアップ
     */
    private void setupUI() {
        // ヘッダー部分
        root.setTop(createHeader());
        
        // 中央部分（テーブル）
        VBox centerBox = new VBox(10);
        centerBox.setPadding(new Insets(10));
        centerBox.getChildren().addAll(createFilterPanel(), taskTable);
        VBox.setVgrow(taskTable, Priority.ALWAYS);
        root.setCenter(centerBox);
        
        // 右側パネル（統計とボタン）
        root.setRight(createRightPanel());
        
        // 下部（ステータスバー）
        root.setBottom(createStatusBar());
    }
    
    /**
     * ヘッダー作成
     */
    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: #2196F3;");
        
        Label titleLabel = new Label("タスク管理システム");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);
        
        Label subtitleLabel = new Label("Task Management System");
        subtitleLabel.setFont(Font.font("System", 14));
        subtitleLabel.setTextFill(Color.WHITE);
        
        header.getChildren().addAll(titleLabel, subtitleLabel);
        return header;
    }
    
    /**
     * フィルターパネル作成
     */
    private HBox createFilterPanel() {
        HBox filterPanel = new HBox(15);
        filterPanel.setPadding(new Insets(10));
        filterPanel.setAlignment(Pos.CENTER_LEFT);
        filterPanel.setStyle("-fx-background-color: #f5f5f5; -fx-background-radius: 5;");
        
        // 検索フィールド
        Label searchLabel = new Label("検索:");
        searchField = new TextField();
        searchField.setPromptText("タスクタイトルで検索...");
        searchField.setPrefWidth(200);
        searchField.textProperty().addListener((obs, old, newVal) -> applyFilters());
        
        // ステータスフィルター
        Label statusLabel = new Label("ステータス:");
        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("全て", "未着手", "進行中", "完了");
        statusFilter.setValue("全て");
        statusFilter.setOnAction(e -> applyFilters());
        
        // 優先度フィルター
        Label priorityLabel = new Label("優先度:");
        priorityFilter = new ComboBox<>();
        priorityFilter.getItems().addAll("全て", "高", "中", "低");
        priorityFilter.setValue("全て");
        priorityFilter.setOnAction(e -> applyFilters());
        
        // リセットボタン
        Button resetButton = new Button("リセット");
        resetButton.setOnAction(e -> resetFilters());
        
        filterPanel.getChildren().addAll(
            searchLabel, searchField,
            statusLabel, statusFilter,
            priorityLabel, priorityFilter,
            resetButton
        );
        
        return filterPanel;
    }
    
    /**
     * タスクテーブル作成
     */
    private TableView<Task> createTaskTable() {
        TableView<Task> table = new TableView<>();
        table.setItems(taskList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        // ID列
        TableColumn<Task, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setMaxWidth(50);
        
        // タイトル列
        TableColumn<Task, String> titleCol = new TableColumn<>("タイトル");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setMinWidth(200);
        
        // 説明列
        TableColumn<Task, String> descCol = new TableColumn<>("説明");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descCol.setMinWidth(250);
        
        // 優先度列（色付き）
        TableColumn<Task, String> priorityCol = new TableColumn<>("優先度");
        priorityCol.setCellValueFactory(new PropertyValueFactory<>("priority"));
        priorityCol.setCellFactory(col -> new TableCell<Task, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item) {
                        case "高" -> setStyle("-fx-background-color: #ffcdd2; -fx-text-fill: #c62828;");
                        case "中" -> setStyle("-fx-background-color: #fff9c4; -fx-text-fill: #f57f17;");
                        case "低" -> setStyle("-fx-background-color: #c8e6c9; -fx-text-fill: #2e7d32;");
                    }
                }
            }
        });
        
        // ステータス列（色付き）
        TableColumn<Task, String> statusCol = new TableColumn<>("ステータス");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(col -> new TableCell<Task, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item) {
                        case "未着手" -> setStyle("-fx-background-color: #e0e0e0;");
                        case "進行中" -> setStyle("-fx-background-color: #bbdefb; -fx-text-fill: #1565c0;");
                        case "完了" -> setStyle("-fx-background-color: #a5d6a7; -fx-text-fill: #1b5e20;");
                    }
                }
            }
        });
        
        // 期限列
        TableColumn<Task, LocalDate> dueDateCol = new TableColumn<>("期限");
        dueDateCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        dueDateCol.setCellFactory(col -> new TableCell<Task, LocalDate>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    Task task = getTableView().getItems().get(getIndex());
                    if (task.isOverdue()) {
                        setStyle("-fx-background-color: #ef5350; -fx-text-fill: white;");
                    }
                }
            }
        });
        
        // 作成日列
        TableColumn<Task, LocalDate> createdCol = new TableColumn<>("作成日");
        createdCol.setCellValueFactory(new PropertyValueFactory<>("createdDate"));
        
        table.getColumns().addAll(idCol, titleCol, descCol, priorityCol, statusCol, dueDateCol, createdCol);
        
        // ダブルクリックで編集
        table.setRowFactory(tv -> {
            TableRow<Task> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    showEditTaskDialog(row.getItem());
                }
            });
            return row;
        });
        
        return table;
    }
    
    /**
     * 右側パネル作成
     */
    private VBox createRightPanel() {
        VBox rightPanel = new VBox(15);
        rightPanel.setPadding(new Insets(10));
        rightPanel.setPrefWidth(250);
        rightPanel.setStyle("-fx-background-color: #fafafa;");
        
        // 統計情報
        Label statsLabel = new Label("統計情報");
        statsLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        
        totalLabel = new Label("合計: 0");
        completedLabel = new Label("完了: 0");
        inProgressLabel = new Label("進行中: 0");
        notStartedLabel = new Label("未着手: 0");
        overdueLabel = new Label("期限切れ: 0");
        overdueLabel.setTextFill(Color.RED);
        
        VBox statsBox = new VBox(5);
        statsBox.getChildren().addAll(totalLabel, completedLabel, inProgressLabel, notStartedLabel, overdueLabel);
        statsBox.setStyle("-fx-background-color: white; -fx-padding: 10; -fx-background-radius: 5;");
        
        // ボタン
        Button addButton = new Button("+ 新規タスク");
        addButton.setPrefWidth(Double.MAX_VALUE);
        addButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14;");
        addButton.setOnAction(e -> showAddTaskDialog());
        
        Button editButton = new Button("編集");
        editButton.setPrefWidth(Double.MAX_VALUE);
        editButton.setOnAction(e -> {
            Task selected = taskTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showEditTaskDialog(selected);
            } else {
                showAlert("タスクを選択してください", Alert.AlertType.WARNING);
            }
        });
        
        Button deleteButton = new Button("削除");
        deleteButton.setPrefWidth(Double.MAX_VALUE);
        deleteButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        deleteButton.setOnAction(e -> deleteSelectedTask());
        
        Button refreshButton = new Button("更新");
        refreshButton.setPrefWidth(Double.MAX_VALUE);
        refreshButton.setOnAction(e -> {
            loadTasks();
            updateStatistics();
        });
        
        rightPanel.getChildren().addAll(
            statsLabel, statsBox,
            new Separator(),
            addButton, editButton, deleteButton, refreshButton
        );
        
        return rightPanel;
    }
    
    /**
     * ステータスバー作成
     */
    private HBox createStatusBar() {
        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(5, 10, 5, 10));
        statusBar.setStyle("-fx-background-color: #e0e0e0;");
        
        Label statusLabel = new Label("準備完了");
        statusBar.getChildren().add(statusLabel);
        
        return statusBar;
    }
    
    /**
     * タスク追加ダイアログ
     */
    private void showAddTaskDialog() {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle("新規タスク追加");
        dialog.setHeaderText("新しいタスクの情報を入力してください");
        
        ButtonType addButtonType = new ButtonType("追加", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);
        
        GridPane grid = createTaskFormGrid(null);
        dialog.getDialogPane().setContent(grid);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                return extractTaskFromForm(grid, new Task());
            }
            return null;
        });
        
        Optional<Task> result = dialog.showAndWait();
        result.ifPresent(task -> {
            if (controller.createTask(task)) {
                showAlert("タスクを追加しました", Alert.AlertType.INFORMATION);
                loadTasks();
                updateStatistics();
            } else {
                showAlert("タスクの追加に失敗しました", Alert.AlertType.ERROR);
            }
        });
    }
    
    /**
     * タスク編集ダイアログ
     */
    private void showEditTaskDialog(Task task) {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle("タスク編集");
        dialog.setHeaderText("タスク情報を編集してください");
        
        ButtonType updateButtonType = new ButtonType("更新", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateButtonType, ButtonType.CANCEL);
        
        GridPane grid = createTaskFormGrid(task);
        dialog.getDialogPane().setContent(grid);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == updateButtonType) {
                return extractTaskFromForm(grid, task);
            }
            return null;
        });
        
        Optional<Task> result = dialog.showAndWait();
        result.ifPresent(updatedTask -> {
            if (controller.updateTask(updatedTask)) {
                showAlert("タスクを更新しました", Alert.AlertType.INFORMATION);
                loadTasks();
                updateStatistics();
            } else {
                showAlert("タスクの更新に失敗しました", Alert.AlertType.ERROR);
            }
        });
    }
    
    /**
     * タスクフォームグリッド作成
     */
    private GridPane createTaskFormGrid(Task task) {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField titleField = new TextField(task != null ? task.getTitle() : "");
        titleField.setPromptText("タスクタイトル");
        titleField.setId("titleField");
        
        TextArea descArea = new TextArea(task != null ? task.getDescription() : "");
        descArea.setPromptText("詳細説明");
        descArea.setPrefRowCount(3);
        descArea.setId("descArea");
        
        ComboBox<String> priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll("高", "中", "低");
        priorityBox.setValue(task != null ? task.getPriority() : "中");
        priorityBox.setId("priorityBox");
        
        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("未着手", "進行中", "完了");
        statusBox.setValue(task != null ? task.getStatus() : "未着手");
        statusBox.setId("statusBox");
        
        DatePicker dueDatePicker = new DatePicker(task != null ? task.getDueDate() : null);
        dueDatePicker.setPromptText("期限を選択");
        dueDatePicker.setId("dueDatePicker");
        
        grid.add(new Label("タイトル:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("説明:"), 0, 1);
        grid.add(descArea, 1, 1);
        grid.add(new Label("優先度:"), 0, 2);
        grid.add(priorityBox, 1, 2);
        grid.add(new Label("ステータス:"), 0, 3);
        grid.add(statusBox, 1, 3);
        grid.add(new Label("期限:"), 0, 4);
        grid.add(dueDatePicker, 1, 4);
        
        return grid;
    }
    
    /**
     * フォームからTaskオブジェクトを抽出
     */
    @SuppressWarnings("unchecked")
    private Task extractTaskFromForm(GridPane grid, Task task) {
        TextField titleField = (TextField) grid.lookup("#titleField");
        TextArea descArea = (TextArea) grid.lookup("#descArea");
        ComboBox<String> priorityBox = (ComboBox<String>) grid.lookup("#priorityBox");
        ComboBox<String> statusBox = (ComboBox<String>) grid.lookup("#statusBox");
        DatePicker dueDatePicker = (DatePicker) grid.lookup("#dueDatePicker");
        
        task.setTitle(titleField.getText());
        task.setDescription(descArea.getText());
        task.setPriority(priorityBox.getValue());
        task.setStatus(statusBox.getValue());
        task.setDueDate(dueDatePicker.getValue());
        
        return task;
    }
    
    /**
     * 選択されたタスクを削除
     */
    private void deleteSelectedTask() {
        Task selected = taskTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("タスクを選択してください", Alert.AlertType.WARNING);
            return;
        }
        
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("削除確認");
        confirmAlert.setHeaderText("タスクを削除しますか?");
        confirmAlert.setContentText("タスク: " + selected.getTitle());
        
        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (controller.deleteTask(selected.getId())) {
                showAlert("タスクを削除しました", Alert.AlertType.INFORMATION);
                loadTasks();
                updateStatistics();
            } else {
                showAlert("タスクの削除に失敗しました", Alert.AlertType.ERROR);
            }
        }
    }
    
    /**
     * タスクを読み込み
     */
    private void loadTasks() {
        taskList.clear();
        taskList.addAll(controller.getAllTasks());
    }
    
    /**
     * フィルター適用
     */
    private void applyFilters() {
        String searchText = searchField.getText();
        String status = statusFilter.getValue();
        String priority = priorityFilter.getValue();
        
        taskList.clear();
        
        // 検索
        if (searchText != null && !searchText.trim().isEmpty()) {
            taskList.addAll(controller.searchByTitle(searchText));
            return;
        }
        
        // ステータスフィルター
        if (status != null && !"全て".equals(status)) {
            taskList.addAll(controller.filterByStatus(status));
            return;
        }
        
        // 優先度フィルター
        if (priority != null && !"全て".equals(priority)) {
            taskList.addAll(controller.filterByPriority(priority));
            return;
        }
        
        // フィルターなし
        loadTasks();
    }
    
    /**
     * フィルターリセット
     */
    private void resetFilters() {
        searchField.clear();
        statusFilter.setValue("全て");
        priorityFilter.setValue("全て");
        loadTasks();
    }
    
    /**
     * 統計情報更新
     */
    private void updateStatistics() {
        TaskController.TaskStatistics stats = controller.getStatistics();
        totalLabel.setText("合計: " + stats.total);
        completedLabel.setText("完了: " + stats.completed);
        inProgressLabel.setText("進行中: " + stats.inProgress);
        notStartedLabel.setText("未着手: " + stats.notStarted);
        overdueLabel.setText("期限切れ: " + stats.overdue);
    }
    
    /**
     * アラート表示
     */
    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public BorderPane getRoot() {
        return root;
    }
}