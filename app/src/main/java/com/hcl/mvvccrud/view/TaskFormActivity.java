package com.hcl.mvvccrud.view;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.hcl.mvvccrud.R;
import com.hcl.mvvccrud.model.Task;
import com.hcl.mvvccrud.repository.TaskRepository;
import com.hcl.mvvccrud.utils.SessionManager;

/**
 * Activity para crear o editar una tarea
 */
public class TaskFormActivity extends AppCompatActivity {

    private EditText etTitle, etDescription;
    private Spinner spinnerPriority, spinnerStatus;
    private Button btnSave;
    private ProgressBar progressBar;

    private TaskRepository taskRepository;
    private SessionManager sessionManager;

    private boolean isEditMode = false;
    private int taskId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_form);

        // Inicializar
        sessionManager = new SessionManager(this);
        taskRepository = new TaskRepository(sessionManager);

        // Inicializar vistas
        initViews();

        // Configurar Spinners
        setupSpinners();

        // Verificar si es modo edición
        checkEditMode();

        // Configurar botón guardar
        btnSave.setOnClickListener(v -> saveTask());

        // Configurar ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnSave = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupSpinners() {
        // Spinner de prioridad
        String[] priorities = {"baja", "media", "alta"};
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, priorities
        );
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);

        // Spinner de estado
        String[] statuses = {"pendiente", "en_progreso", "completada"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, statuses
        );
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);
    }

    private void checkEditMode() {
        if (getIntent().hasExtra("TASK_ID")) {
            isEditMode = true;
            taskId = getIntent().getIntExtra("TASK_ID", -1);

            String title = getIntent().getStringExtra("TASK_TITLE");
            String description = getIntent().getStringExtra("TASK_DESCRIPTION");
            String priority = getIntent().getStringExtra("TASK_PRIORITY");
            String status = getIntent().getStringExtra("TASK_STATUS");

            etTitle.setText(title);
            etDescription.setText(description);

            // Seleccionar prioridad en spinner
            setSpinnerValue(spinnerPriority, priority);

            // Seleccionar estado en spinner
            setSpinnerValue(spinnerStatus, status);

            btnSave.setText("Actualizar");
            setTitle("Editar Tarea");
        } else {
            btnSave.setText("Crear");
            setTitle("Nueva Tarea");
        }
    }

    /**
     * Selecciona un valor en el spinner
     */
    private void setSpinnerValue(Spinner spinner, String value) {
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (adapter.getItem(i).toString().equals(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    /**
     * Guarda la tarea (crear o actualizar)
     */
    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String priority = spinnerPriority.getSelectedItem().toString();
        String status = spinnerStatus.getSelectedItem().toString();

        // Validaciones
        if (title.isEmpty()) {
            etTitle.setError("Ingrese el título");
            etTitle.requestFocus();
            return;
        }

        if (description.isEmpty()) {
            etDescription.setError("Ingrese la descripción");
            etDescription.requestFocus();
            return;
        }

        // Crear objeto Task
        Task task = new Task(title, description, priority, status);

        // Mostrar loading
        showLoading(true);

        if (isEditMode) {
            updateTask(task);
        } else {
            createTask(task);
        }
    }

    /**
     * Crea una nueva tarea en Thread secundario
     */
    private void createTask(Task task) {
        taskRepository.createTask(task, new TaskRepository.RepositoryCallback<Task>() {
            @Override
            public void onSuccess(Task createdTask) {
                // Este código se ejecuta en el hilo principal gracias al Handler
                showLoading(false);
                Toast.makeText(TaskFormActivity.this,
                        "Tarea creada exitosamente", Toast.LENGTH_SHORT).show();
                finish(); // Cerrar activity
            }

            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(TaskFormActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Actualiza una tarea existente en Thread secundario
     */
    private void updateTask(Task task) {
        taskRepository.updateTask(taskId, task, new TaskRepository.RepositoryCallback<Task>() {
            @Override
            public void onSuccess(Task updatedTask) {
                // Este código se ejecuta en el hilo principal gracias al Handler
                showLoading(false);
                Toast.makeText(TaskFormActivity.this,
                        "Tarea actualizada exitosamente", Toast.LENGTH_SHORT).show();
                finish(); // Cerrar activity
            }

            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(TaskFormActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Muestra u oculta el loading
     */
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!show);
        etTitle.setEnabled(!show);
        etDescription.setEnabled(!show);
        spinnerPriority.setEnabled(!show);
        spinnerStatus.setEnabled(!show);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}