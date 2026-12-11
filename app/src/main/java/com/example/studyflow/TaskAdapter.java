package com.example.studyflow;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private final ArrayList<Task> tasks;
    private final Context context;

    public TaskAdapter(Context context, ArrayList<Task> tasks) {
        this.context = context;
        this.tasks = tasks;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);

        holder.name.setText(task.getName());
        holder.info.setText(context.getString(
                R.string.task_info_format,
                task.getSubject(),
                task.getPriority(),
                task.getDate()));

        holder.important.setOnCheckedChangeListener(null);
        holder.completed.setOnCheckedChangeListener(null);

        holder.important.setChecked(task.isImportant());
        holder.completed.setChecked(task.isCompleted());

        holder.important.setOnCheckedChangeListener((button, checked) -> {
            task.setImportant(checked);
        });

        holder.completed.setOnCheckedChangeListener((button, checked) -> {
            task.setCompleted(checked);
        });

        holder.details.setOnClickListener(v -> {
            Intent intent = new Intent(context, TaskDetailActivity.class);
            intent.putExtra("task", task);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {

        TextView name, info;
        CheckBox important, completed;
        Button details;

        TaskViewHolder(View itemView) {
            super(itemView);

            name = itemView.findViewById(R.id.txtTaskName);
            info = itemView.findViewById(R.id.txtTaskInfo);
            important = itemView.findViewById(R.id.checkTaskImportant);
            completed = itemView.findViewById(R.id.checkTaskCompleted);
            details = itemView.findViewById(R.id.btnDetails);
        }
    }
}
