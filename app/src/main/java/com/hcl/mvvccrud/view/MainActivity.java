package com.hcl.mvvccrud.view;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.hcl.mvvccrud.R;
import com.hcl.mvvccrud.adapter.TaskAdapter;
import com.hcl.mvvccrud.model.Task;
import com.hcl.mvvccrud.repository.TaskRepository;
import com.hcl.mvvccrud.utils.SessionManager;
import java.util.List;

/**
 * Activity principal - Lista de tareas
 * Carga datos en Thread secundario y actualiza UI via Handler
 */
public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TaskAdapter adapter;
    private ProgressBar progressBar;
    private FloatingActionButton fabAdd;

    private TaskRepository taskRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar
        sessionManager = new SessionManager(this);
        taskRepository = new TaskRepository(sessionManager);

        // Verificar autenticación
        if (!sessionManager.isLoggedIn()) {
            goToLogin();
            return;
        }

        // Configurar ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Mis Tareas");
        }

        // Inicializar vistas
        initViews();

        // Configurar RecyclerView
        setupRecyclerView();

        // Configurar botón agregar
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, TaskFormActivity.class);
            startActivity(intent);
        });

        // Cargar tareas
        loadTasks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar tareas al volver a la activity
        loadTasks();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        fabAdd = findViewById(R.id.fabAdd);
    }

    private void setupRecyclerView() {
        adapter = new TaskAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Configurar listeners
        adapter.setOnTaskClickListener(new TaskAdapter.OnTaskClickListener() {
            @Override
            public void onEditClick(Task task) {
                // Ir a formulario de edición
                Intent intent = new Intent(MainActivity.this, TaskFormActivity.class);
                intent.putExtra("TASK_ID", task.getId());
                intent.putExtra("TASK_TITLE", task.getTitle());
                intent.putExtra("TASK_DESCRIPTION", task.getDescription());
                intent.putExtra("TASK_PRIORITY", task.getPriority());
                intent.putExtra("TASK_STATUS", task.getStatus());
                intent.putExtra("TASK_COMPLETED", task.isCompleted());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Task task) {
                showDeleteConfirmDialog(task);
            }

            @Override
            public void onItemClick(Task task) {
                showTaskDetails(task);
            }

            @Override
            public void onCompleteToggle(Task task) {
                toggleTaskComplete(task);
            }
        });
    }

    /**
     * Carga todas las tareas en Thread secundario
     */
    private void loadTasks() {
        progressBar.setVisibility(View.VISIBLE);

        // El Repository ejecuta esto en Thread secundario
        taskRepository.getAllTasks(new TaskRepository.RepositoryCallback<List<Task>>() {
            @Override
            public void onSuccess(List<Task> tasks) {
                // Este código se ejecuta en el hilo principal gracias al Handler
                progressBar.setVisibility(View.GONE);
                adapter.setTaskList(tasks);

                if (tasks.isEmpty()) {
                    Toast.makeText(MainActivity.this, "No hay tareas", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String error) {
                // Este código se ejecuta en el hilo principal gracias al Handler
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Alterna el estado completado de una tarea
     */
    private void toggleTaskComplete(final Task task) {
        task.setCompleted(!task.isCompleted());
        task.setStatus(task.isCompleted() ? "completada" : "pendiente");

        progressBar.setVisibility(View.VISIBLE);

        taskRepository.updateTask(task.getId(), task, new TaskRepository.RepositoryCallback<Task>() {
            @Override
            public void onSuccess(Task updatedTask) {
                progressBar.setVisibility(View.GONE);
                String message = updatedTask.isCompleted() ? "Tarea completada" : "Tarea pendiente";
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                loadTasks(); // Recargar lista
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show();
                // Revertir cambio en caso de error
                task.setCompleted(!task.isCompleted());
            }
        });
    }

    /**
     * Muestra diálogo de confirmación para eliminar
     */
    private void showDeleteConfirmDialog(final Task task) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Tarea")
                .setMessage("¿Está seguro de eliminar '" + task.getTitle() + "'?")
                .setPositiveButton("Eliminar", (dialog, which) -> deleteTask(task))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /**
     * Elimina una tarea
     */
    private void deleteTask(Task task) {
        progressBar.setVisibility(View.VISIBLE);

        taskRepository.deleteTask(task.getId(), new TaskRepository.RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Tarea eliminada", Toast.LENGTH_SHORT).show();
                loadTasks(); // Recargar lista
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Muestra detalles de la tarea
     */
    private void showTaskDetails(Task task) {
        String details = "Título: " + task.getTitle() + "\n\n" +
                "Descripción: " + task.getDescription() + "\n\n" +
                "Prioridad: " + task.getPriority() + "\n" +
                "Estado: " + task.getStatus() + "\n" +
                "Completada: " + (task.isCompleted() ? "Sí" : "No");

        new AlertDialog.Builder(this)
                .setTitle("Detalles de la Tarea")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }

    /**
     * Crear menú de opciones
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    /**
     * Manejar clicks en el menú
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Cerrar sesión
     */
    private void logout() {
        new AlertDialog.Builder(this)
                .setTitle("Cerrar Sesión")
                .setMessage("¿Está seguro de cerrar sesión?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    sessionManager.logout();
                    goToLogin();
                })
                .setNegativeButton("No", null)
                .show();
    }

    /**
     * Navegar a Login
     */
    private void goToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}