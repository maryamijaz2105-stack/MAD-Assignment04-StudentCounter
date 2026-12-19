package com.maryam.studentcounter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Binds the list of Student objects to item_student.xml cards.
 */
public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private final List<Student> students;

    public StudentAdapter(List<Student> students) {
        this.students = students;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student s = students.get(position);
        holder.tvDocId.setText(s.getDocumentId());
        holder.tvName.setText(holder.itemView.getContext()
                .getString(R.string.label_name, s.getName()));
        holder.tvSection.setText(holder.itemView.getContext()
                .getString(R.string.label_section, s.getSection()));
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        final TextView tvDocId;
        final TextView tvName;
        final TextView tvSection;

        StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDocId = itemView.findViewById(R.id.tvDocId);
            tvName = itemView.findViewById(R.id.tvName);
            tvSection = itemView.findViewById(R.id.tvSection);
        }
    }
}
