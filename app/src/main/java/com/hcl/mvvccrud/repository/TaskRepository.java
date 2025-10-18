package com.hcl.mvvccrud.repository;

import android.os.Handler;
import android.os.Looper;
import com.hcl.mvvccrud.model.Task;
import com.hcl.mvvccrud.utils.SessionManager;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio para manejar operaciones CRUD de tareas
 * Incluye autenticación JWT en las peticiones
 */
public class TaskRepository {

    private static final String BASE_URL = "http://10.0.0.121:3000/tasks";
    // Para dispositivo físico: "http://TU_IP:3000/tasks"

    private Handler mainHandler;
    private SessionManager sessionManager;

    public TaskRepository(SessionManager sessionManager) {
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.sessionManager = sessionManager;
    }

    /**
     * Interface para callbacks de operaciones
     */
    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }

    /**
     * Obtiene todas las tareas con autenticación
     */
    public void getAllTasks(final RepositoryCallback<List<Task>> callback) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String token = sessionManager.getToken();
                    if (token == null || token.isEmpty()) {
                        mainHandler.post(() -> callback.onError("No autenticado"));
                        return;
                    }

                    // Realizar petición GET con token JWT
                    String response = HttpClient.getWithAuth(BASE_URL, token);

                    // Parsear JSON a lista de tareas
                    final List<Task> tasks = parseTaskList(response);

                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onSuccess(tasks);
                        }
                    });

                } catch (final Exception e) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onError("Error al obtener tareas: " + e.getMessage());
                        }
                    });
                }
            }
        }).start();
    }

    /**
     * Obtiene una tarea por ID
     */
    public void getTaskById(final int id, final RepositoryCallback<Task> callback) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String token = sessionManager.getToken();
                    String url = BASE_URL + "/" + id;
                    String response = HttpClient.getWithAuth(url, token);

                    final Task task = parseTask(response);

                    mainHandler.post(() -> callback.onSuccess(task));

                } catch (final Exception e) {
                    mainHandler.post(() -> callback.onError("Error: " + e.getMessage()));
                }
            }
        }).start();
    }

    /**
     * Crea una nueva tarea
     */
    public void createTask(final Task task, final RepositoryCallback<Task> callback) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String token = sessionManager.getToken();
                    String jsonData = taskToJson(task);

                    String response = HttpClient.postWithAuth(BASE_URL, jsonData, token);

                    final Task createdTask = parseTask(response);

                    mainHandler.post(() -> callback.onSuccess(createdTask));

                } catch (final Exception e) {
                    mainHandler.post(() -> callback.onError("Error al crear: " + e.getMessage()));
                }
            }
        }).start();
    }

    /**
     * Actualiza una tarea existente
     */
    public void updateTask(final int id, final Task task,
                           final RepositoryCallback<Task> callback) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String token = sessionManager.getToken();
                    String url = BASE_URL + "/" + id;
                    String jsonData = taskToJson(task);

                    String response = HttpClient.putWithAuth(url, jsonData, token);

                    final Task updatedTask = parseTask(response);

                    mainHandler.post(() -> callback.onSuccess(updatedTask));

                } catch (final Exception e) {
                    mainHandler.post(() -> callback.onError("Error al actualizar: " + e.getMessage()));
                }
            }
        }).start();
    }

    /**
     * Elimina una tarea
     */
    public void deleteTask(final int id, final RepositoryCallback<Void> callback) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String token = sessionManager.getToken();
                    String url = BASE_URL + "/" + id;

                    HttpClient.deleteWithAuth(url, token);

                    mainHandler.post(() -> callback.onSuccess(null));

                } catch (final Exception e) {
                    mainHandler.post(() -> callback.onError("Error al eliminar: " + e.getMessage()));
                }
            }
        }).start();
    }

    /**
     * Convierte Task a JSON
     */
    private String taskToJson(Task task) throws Exception {
        JSONObject json = new JSONObject();
        json.put("title", task.getTitle());
        json.put("description", task.getDescription());
        json.put("priority", task.getPriority());
        json.put("status", task.getStatus());
        json.put("completed", task.isCompleted());
        if (task.getDueDate() != null) {
            json.put("dueDate", task.getDueDate());
        }
        return json.toString();
    }

    /**
     * Parsea JSON a Task
     */
    private Task parseTask(String jsonString) throws Exception {
        JSONObject json = new JSONObject(jsonString);

        Task task = new Task();
        task.setId(json.optInt("id"));
        task.setTitle(json.optString("title"));
        task.setDescription(json.optString("description"));
        task.setPriority(json.optString("priority", "media"));
        task.setStatus(json.optString("status", "pendiente"));
        task.setCompleted(json.optBoolean("completed", false));
        task.setDueDate(json.optString("dueDate"));
        task.setCreatedAt(json.optString("createdAt"));
        task.setUpdatedAt(json.optString("updatedAt"));

        return task;
    }

    /**
     * Parsea JSON Array a List<Task>
     */
    private List<Task> parseTaskList(String jsonString) throws Exception {
        List<Task> tasks = new ArrayList<>();
        JSONArray jsonArray = new JSONArray(jsonString);

        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject json = jsonArray.getJSONObject(i);

            Task task = new Task();
            task.setId(json.optInt("id"));
            task.setTitle(json.optString("title"));
            task.setDescription(json.optString("description"));
            task.setPriority(json.optString("priority", "media"));
            task.setStatus(json.optString("status", "pendiente"));
            task.setCompleted(json.optBoolean("completed", false));
            task.setDueDate(json.optString("dueDate"));
            task.setCreatedAt(json.optString("createdAt"));
            task.setUpdatedAt(json.optString("updatedAt"));

            tasks.add(task);
        }

        return tasks;
    }
}