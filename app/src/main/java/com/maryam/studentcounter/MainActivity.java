package com.maryam.studentcounter;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Input screen: validates the form and saves a student to Firestore with a
 * sequential document ID (Student-01, Student-02, ...).
 *
 * COUNTER APPROACH
 * ----------------
 * The next number is stored in Firestore, in the document counters/students
 * (field "nextNumber"). Because it lives in the cloud and not in memory, it
 * survives closing the app, rebooting the phone, or reinstalling the app.
 *
 * Reading the counter, writing the student document and updating the counter
 * happen inside ONE Firestore transaction. A transaction is all-or-nothing:
 * if the student write fails, the counter is NOT incremented. It also stops
 * two devices from receiving the same number at the same time.
 */
public class MainActivity extends AppCompatActivity {

    private static final String STUDENTS_COLLECTION = "students";
    private static final String COUNTERS_COLLECTION = "counters";
    private static final String COUNTER_DOC = "students";
    private static final String FIELD_NEXT_NUMBER = "nextNumber";

    private FirebaseFirestore db;

    private TextInputLayout layoutName;
    private TextInputLayout layoutSection;
    private TextInputEditText etName;
    private TextInputEditText etSection;
    private Button btnSave;
    private Button btnView;
    private ProgressBar progressSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();

        layoutName = findViewById(R.id.layoutName);
        layoutSection = findViewById(R.id.layoutSection);
        etName = findViewById(R.id.etName);
        etSection = findViewById(R.id.etSection);
        btnSave = findViewById(R.id.btnSave);
        btnView = findViewById(R.id.btnView);
        progressSave = findViewById(R.id.progressSave);

        btnSave.setOnClickListener(v -> onSaveClicked());
        btnView.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, StudentListActivity.class)));
    }

    /** Validates the inputs, then starts the save. */
    private void onSaveClicked() {
        String name = getText(etName);
        String section = getText(etSection);

        // Clear old errors first
        layoutName.setError(null);
        layoutSection.setError(null);

        boolean valid = true;
        if (name.isEmpty()) {
            layoutName.setError(getString(R.string.err_name_required));
            valid = false;
        }
        if (section.isEmpty()) {
            layoutSection.setError(getString(R.string.err_section_required));
            valid = false;
        }
        if (!valid) {
            // Nothing is written to Firestore and the counter is untouched
            Toast.makeText(this, R.string.msg_fill_all, Toast.LENGTH_LONG).show();
            return;
        }

        saveStudent(name, section);
    }

    /**
     * Reads the counter, builds the next ID, writes the student and bumps the
     * counter - all in a single transaction.
     */
    private void saveStudent(String name, String section) {
        setSaving(true);

        final DocumentReference counterRef =
                db.collection(COUNTERS_COLLECTION).document(COUNTER_DOC);

        db.runTransaction(transaction -> {
            // 1) READ the counter (reads must come before writes)
            DocumentSnapshot counterSnap = transaction.get(counterRef);
            Long stored = counterSnap.exists() ? counterSnap.getLong(FIELD_NEXT_NUMBER) : null;
            long number = (stored == null) ? 1L : stored;

            // 2) Build the document ID: Student-01, Student-02, ... Student-10, ...
            String documentId = String.format(Locale.US, "Student-%02d", number);

            // 3) WRITE the student document
            Map<String, Object> student = new HashMap<>();
            student.put("name", name);
            student.put("section", section);
            student.put("number", number);
            student.put("createdAt", FieldValue.serverTimestamp());
            DocumentReference studentRef =
                    db.collection(STUDENTS_COLLECTION).document(documentId);
            transaction.set(studentRef, student);

            // 4) WRITE the incremented counter (only committed if step 3 succeeds)
            Map<String, Object> counter = new HashMap<>();
            counter.put(FIELD_NEXT_NUMBER, number + 1);
            transaction.set(counterRef, counter);

            return documentId;
        }).addOnSuccessListener(documentId -> {
            setSaving(false);
            Toast.makeText(this,
                    getString(R.string.msg_saved, documentId), Toast.LENGTH_LONG).show();
            // Clear fields only after a successful save
            etName.setText("");
            etSection.setText("");
            etName.requestFocus();
        }).addOnFailureListener(e -> {
            setSaving(false);
            // Fields are kept so the user can simply retry
            Toast.makeText(this, R.string.msg_save_failed, Toast.LENGTH_LONG).show();
        });
    }

    private void setSaving(boolean saving) {
        btnSave.setEnabled(!saving);
        progressSave.setVisibility(saving ? View.VISIBLE : View.INVISIBLE);
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
