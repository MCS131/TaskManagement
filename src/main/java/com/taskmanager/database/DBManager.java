package com.taskmanager.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * データベース接続とスキーマ管理を担当するクラス
 */
public class DBManager {
    private static final String DATABASE_URL = "jdbc:sqlite:taskmanager.db";
    private static Connection connection;
    
    /**
     * データベース接続を取得
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DATABASE_URL);
        }
        return connection;
    }
    
    /**
     * データベースとテーブルを初期化
     */
    public static void initialize() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // タスクテーブル作成
            String createTableSQL = """
                CREATE TABLE IF NOT EXISTS tasks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    description TEXT,
                    priority TEXT NOT NULL DEFAULT '中',
                    status TEXT NOT NULL DEFAULT '未着手',
                    due_date TEXT,
                    created_date TEXT NOT NULL,
                    CHECK(priority IN ('高', '中', '低')),
                    CHECK(status IN ('未着手', '進行中', '完了'))
                )
                """;
            
            stmt.execute(createTableSQL);
            
            // インデックス作成（検索パフォーマンス向上）
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_status ON tasks(status)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_priority ON tasks(priority)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_due_date ON tasks(due_date)");
            
            System.out.println("データベース初期化完了");
            
        } catch (SQLException e) {
            System.err.println("データベース初期化エラー: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * データベース接続をクローズ
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("データベース接続をクローズしました");
            }
        } catch (SQLException e) {
            System.err.println("接続クローズエラー: " + e.getMessage());
        }
    }
}