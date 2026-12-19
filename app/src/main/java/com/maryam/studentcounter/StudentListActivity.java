package com.maryam.studentcounter;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Display screen: reads every document in the "students" collection and shows
 * its ID, name and section. Handles loading, empty and error states.
 */
public class StudentListActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private RecyclerView recyclerStudents;
    private ProgressBar progressLoad;
    private View layoutMessage;
    private TextView tvMessage;
    private Button btnRetry;

    private final List<Student> students = new ArrayList<>();
    private StudentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = FirebaseFirestore.getInstance();

        recyclerStudents = findViewById(R.id.recyclerStudents);
        progressLoad = findViewById(R.id.progressLoad);
        layoutMessage = findViewById(R.id.layoutMessage);
        tvMessage = findViewById(R.id.tvMessage);
        btnRetry = findViewById(R.id.btnRetry);

        adapter = new StudentAdapter(students);
        recyclerStudents.setLayoutManager(new LinearLayoutManager(this));
        recyclerStudents.setAdapter(adapter);

        btnRetry.setOnClickListener(v -> loadStudents());

        loadStudents();
    }

    private void loadStudents() {
        progressLoad.setVisibility(View.VISIBLE);
        layoutMessage.setVisibility(View.GONE);
        recyclerStudents.setVisibility(View.GONE);

        db.collection("students").get()
                .addOnSuccessListener(snapshot -> {
                    progressLoad.setVisibility(View.GONE);
                    students.clear();

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        String name = doc.getString("name");
                        String section = doc.getString("section");
                        students.add(new Student(
                                doc.getId(),
                                name == null ? "" : name,
                                section == null ? "" : section,
                                numberFromId(doc.getId())));
                    }

                    // Sort numerically (Student-02 before Student-10, Student-99 before Student-100)
                    Collections.sort(students, (a, b) -> Long.compare(a.getNumber(), b.getNumber()));
                    adapter.notifyDataSetChanged();

                    if (students.isEmpty()) {
                        showMessage(getString(R.string.msg_empty), false);
                    } else {
                        recyclerStudents.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    progressLoad.setVisibility(View.GONE);
                    showMessage(getString(R.string.msg_load_failed), true);
                });
    }

    private void showMessage(String message, boolean showRetry) {
        tvMessage.setText(message);
        btnRetry.setVisibility(showRetry ? View.VISIBLE : View.GONE);
        layoutMessage.setVisibility(View.VISIBLE);
    }

    /** "Student-07" -> 7. Falls back to a large number if the ID has another format. */
    private long numberFromId(String id) {
        try {
            return Long.parseLong(id.substring(id.lastIndexOf('-') + 1));
        } catch (Exception e) {
            return Long.MAX_VALUE;
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
