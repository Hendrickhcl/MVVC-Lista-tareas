package com.hcl.mvvccrud.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.hcl.mvvccrud.R;
import com.hcl.mvvccrud.model.Task;
import java.util.ArrayList;
import java.util.List;

/**
 * Adaptador para mostrar lista de tareas en RecyclerView
 */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> taskList;
    private OnTaskClickListener listener;

    public interface OnTaskClickListener {
        void onEditClick(Task task);
        void onDeleteClick(Task task);
        void onItemClick(Task task);
        void onCompleteToggle(Task task);
    }

    public TaskAdapter() {
        this.taskList = new ArrayList<>();
    }

    public void setOnTaskClickListener(OnTaskClickListener listener) {
        this.listener = listener;
    }

    public void setTaskList(List<Task> tasks) {
        this.taskList = tasks;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.bind(task, listener);
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    /**
     * ViewHolder para cada item de tarea
     */
    static class TaskViewHolder extends RecyclerView.ViewHolder {

        private TextView tvTitle;
        private TextView tvDescription;
        private TextView tvPriority;
        private TextView tvStatus;
        private CheckBox checkboxCompleted;
        private ImageButton btnEdit;
        private ImageButton btnDelete;
        private View priorityIndicator;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            checkboxCompleted = itemView.findViewById(R.id.checkboxCompleted);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            priorityIndicator = itemView.findViewById(R.id.priorityIndicator);
        }

        public void bind(final Task task, final OnTaskClickListener listener) {
            tvTitle.setText(task.getTitle());
            tvDescription.setText(task.getDescription());
            tvPriority.setText("Prioridad: " + task.getPriority());
            tvStatus.setText("Estado: " + task.getStatus());
            checkboxCompleted.setChecked(task.isCompleted());

            // Color del indicador según prioridad
            setPriorityColor(task.getPriority());

            // Click en el item completo
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(task);
                }
            });

            // Click en checkbox
            checkboxCompleted.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCompleteToggle(task);
                }
            });

            // Click en editar
            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(task);
                }
            });

            // Click en eliminar
            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(task);
                }
            });
        }

        /**
         * Establece el color del indicador según la prioridad
         */
        private void setPriorityColor(String priority) {
            int color;
            switch (priority.toLowerCase()) {
                case "alta":
                    color = Color.parseColor("#F44336"); // Rojo
                    break;
                case "media":
                    color = Color.parseColor("#FF9800"); // Naranja
                    break;
                case "baja":
                    color = Color.parseColor("#4CAF50"); // Verde
                    break;
                default:
                    color = Color.parseColor("#9E9E9E"); // Gris
                    break;
            }
            priorityIndicator.setBackgroundColor(color);
        }
    }
}