package com.taskmanager.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.taskmanager.database.DBManager;
import com.taskmanager.model.Task;

/**
 * タスクのデータベース操作を担当するDAOクラス
 */
public class TaskDAO {
    
    /**
     * 新しいタスクを追加
     */
    public boolean addTask(Task task) {
        String sql = "INSERT INTO tasks (title, description, priority, status, due_date, created_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setString(3, task.getPriority());
            pstmt.setString(4, task.getStatus());
            pstmt.setString(5, task.getDueDate() != null ? task.getDueDate().toString() : null);
            pstmt.setString(6, task.getCreatedDate().toString());
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("タスク追加エラー: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 全タスクを取得
     */
    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks ORDER BY created_date DESC";
        
        try (Connection conn = DBManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                tasks.add(extractTaskFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("タスク取得エラー: " + e.getMessage());
        }
        
        return tasks;
    }
    
    /**
     * タスクを更新
     */
    public boolean updateTask(Task task) {
        String sql = "UPDATE tasks SET title = ?, description = ?, priority = ?, " +
                     "status = ?, due_date = ? WHERE id = ?";
        
        try (Connection conn = DBManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setString(3, task.getPriority());
            pstmt.setString(4, task.getStatus());
            pstmt.setString(5, task.getDueDate() != null ? task.getDueDate().toString() : null);
            pstmt.setInt(6, task.getId());
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("タスク更新エラー: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * タスクを削除
     */
    public boolean deleteTask(int taskId) {
        String sql = "DELETE FROM tasks WHERE id = ?";
        
        try (Connection conn = DBManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, taskId);
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("タスク削除エラー: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * IDでタスクを検索
     */
    public Task getTaskById(int id) {
        String sql = "SELECT * FROM tasks WHERE id = ?";
        
        try (Connection conn = DBManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractTaskFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("タスク検索エラー: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * ステータスでフィルタリング
     */
    public List<Task> getTasksByStatus(String status) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE status = ? ORDER BY created_date DESC";
        
        try (Connection conn = DBManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                tasks.add(extractTaskFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("タスクフィルタエラー: " + e.getMessage());
        }
        
        return tasks;
    }
    
    /**
     * 優先度でフィルタリング
     */
    public List<Task> getTasksByPriority(String priority) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE priority = ? ORDER BY created_date DESC";
        
        try (Connection conn = DBManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, priority);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                tasks.add(extractTaskFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("タスクフィルタエラー: " + e.getMessage());
        }
        
        return tasks;
    }
    
    /**
     * タイトルで検索
     */
    public List<Task> searchTasksByTitle(String keyword) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE title LIKE ? ORDER BY created_date DESC";
        
        try (Connection conn = DBManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + keyword + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                tasks.add(extractTaskFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("タスク検索エラー: " + e.getMessage());
        }
        
        return tasks;
    }
    
    /**
     * ResultSetからTaskオブジェクトを生成
     */
    private Task extractTaskFromResultSet(ResultSet rs) throws SQLException {
        Task task = new Task();
        task.setId(rs.getInt("id"));
        task.setTitle(rs.getString("title"));
        task.setDescription(rs.getString("description"));
        task.setPriority(rs.getString("priority"));
        task.setStatus(rs.getString("status"));
        
        String dueDateStr = rs.getString("due_date");
        if (dueDateStr != null && !dueDateStr.isEmpty()) {
            task.setDueDate(LocalDate.parse(dueDateStr));
        }
        
        String createdDateStr = rs.getString("created_date");
        if (createdDateStr != null && !createdDateStr.isEmpty()) {
            task.setCreatedDate(LocalDate.parse(createdDateStr));
        }
        
        return task;
    }
}