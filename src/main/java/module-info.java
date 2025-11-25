module com.taskmanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    
    opens com.taskmanager to javafx.fxml;
    opens com.taskmanager.view to javafx.fxml;
    opens com.taskmanager.model to javafx.base;
    
    exports com.taskmanager;
    exports com.taskmanager.controller;
    exports com.taskmanager.model;
    exports com.taskmanager.view;
}