package com.taskmanager.controller;

import java.util.List;

import com.taskmanager.dao.TaskDAO;
import com.taskmanager.model.Task;

/**
 * タスクのフローを管理するコントローラークラス
 */
public class TaskController {
    private final TaskDAO taskDAO;
    
    public TaskController() {
        this.taskDAO = new TaskDAO();
    }
    
    /**
     * 新しいタスクを作成
     */
    public boolean createTask(Task task) {
        // バリデーション
        if (task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            System.err.println("タスクタイトルは必須です");
            return false;
        }
        
        return taskDAO.addTask(task);
    }
    
    /**
     * 全タスクを取得
     */
    public List<Task> getAllTasks() {
        return taskDAO.getAllTasks();
    }
    
    /**
     * タスクを更新
     */
    public boolean updateTask(Task task) {
        if (task.getId() <= 0) {
            System.err.println("無効なタスクIDです");
            return false;
        }
        
        if (task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            System.err.println("タスクタイトルは必須です");
            return false;
        }
        
        return taskDAO.updateTask(task);
    }
    
    /**
     * タスクを削除
     */
    public boolean deleteTask(int taskId) {
        if (taskId <= 0) {
            System.err.println("無効なタスクIDです");
            return false;
        }
        
        return taskDAO.deleteTask(taskId);
    }
    
    /**
     * タスクを検索
     */
    public Task getTaskById(int id) {
        return taskDAO.getTaskById(id);
    }
    
    /**
     * ステータスでフィルタリング
     */
    public List<Task> filterByStatus(String status) {
        return taskDAO.getTasksByStatus(status);
    }
    
    /**
     * 優先度でフィルタリング
     */
    public List<Task> filterByPriority(String priority) {
        return taskDAO.getTasksByPriority(priority);
    }
    
    /**
     * タイトルで検索
     */
    public List<Task> searchByTitle(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllTasks();
        }
        return taskDAO.searchTasksByTitle(keyword);
    }
    
    /**
     * タスクの統計情報を取得
     */
    public TaskStatistics getStatistics() {
        List<Task> allTasks = getAllTasks();
        
        int total = allTasks.size();
        long completed = allTasks.stream().filter(t -> "完了".equals(t.getStatus())).count();
        long inProgress = allTasks.stream().filter(t -> "進行中".equals(t.getStatus())).count();
        long notStarted = allTasks.stream().filter(t -> "未着手".equals(t.getStatus())).count();
        long overdue = allTasks.stream().filter(Task::isOverdue).count();
        
        return new TaskStatistics(total, (int)completed, (int)inProgress, (int)notStarted, (int)overdue);
    }
    
    /**
     * タスク統計情報を保持する内部クラス
     */
    public static class TaskStatistics {
        public final int total;
        public final int completed;
        public final int inProgress;
        public final int notStarted;
        public final int overdue;
        
        public TaskStatistics(int total, int completed, int inProgress, int notStarted, int overdue) {
            this.total = total;
            this.completed = completed;
            this.inProgress = inProgress;
            this.notStarted = notStarted;
            this.overdue = overdue;
        }
    }
}