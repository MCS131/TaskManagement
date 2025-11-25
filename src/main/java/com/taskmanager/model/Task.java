package com.taskmanager.model;

import java.time.LocalDate;

/**
 * タスクのデータモデルクラス
 */
public class Task {
    private int id;
    private String title;
    private String description;
    private String priority;      // "高", "中", "低"
    private String status;        // "未着手", "進行中", "完了"
    private LocalDate dueDate;
    private LocalDate createdDate;
    
    // コンストラクタ
    public Task() {
        this.createdDate = LocalDate.now();
        this.status = "未着手";
        this.priority = "中";
    }
    
    public Task(int id, String title, String description, String priority, 
                String status, LocalDate dueDate, LocalDate createdDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.dueDate = dueDate;
        this.createdDate = createdDate;
    }

    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDate getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
    
    public LocalDate getCreatedDate() {
        return createdDate;
    }
    
    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }
    
    /**
     * タスクが期限のチェック
     */
    public boolean isOverdue() {
        if (dueDate == null || "完了".equals(status)) {
            return false;
        }
        return LocalDate.now().isAfter(dueDate);
    }
    
    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", priority='" + priority + '\'' +
                ", status='" + status + '\'' +
                ", dueDate=" + dueDate +
                '}';
    }
}