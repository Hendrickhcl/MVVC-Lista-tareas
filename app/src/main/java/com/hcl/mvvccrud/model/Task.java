package com.hcl.mvvccrud.model;

/**
 * Modelo de datos para Tarea
 */
public class Task {
    private int id;
    private String title;
    private String description;
    private String priority; // "alta", "media", "baja"
    private String status; // "pendiente", "en_progreso", "completada"
    private boolean completed;
    private String dueDate; // Fecha límite
    private String createdAt;
    private String updatedAt;

    // Constructor vacío
    public Task() {
    }

    // Constructor para crear nueva tarea
    public Task(String title, String description, String priority, String status) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.completed = false;
    }

    // Constructor completo
    public Task(int id, String title, String description, String priority,
                String status, boolean completed, String dueDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.completed = completed;
        this.dueDate = dueDate;
    }

    // Getters y Setters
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

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", priority='" + priority + '\'' +
                ", status='" + status + '\'' +
                ", completed=" + completed +
                ", dueDate='" + dueDate + '\'' +
                '}';
    }
}