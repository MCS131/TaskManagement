package com.taskmanager;

import com.taskmanager.database.DBManager;
import com.taskmanager.view.TaskView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * タスク管理のメインクラス
 */
public class Main extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        try {
            // データベース初期化
            DBManager.initialize();
            
            // メインビューの作成
            TaskView taskView = new TaskView();
            Scene scene = new Scene(taskView.getRoot(), 1000, 700);
                        
            // ウィンドウ設定
            primaryStage.setTitle("タスク管理システム - Task Management System");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(800);
            primaryStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("アプリケーションの起動に失敗しました: " + e.getMessage());
        }
    }
    
    @Override
    public void stop() {
        // アプリケーション終了時にデータベース接続を閉じる
        DBManager.closeConnection();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}