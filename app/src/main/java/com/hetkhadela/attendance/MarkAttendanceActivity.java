package com.hetkhadela.attendance;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MarkAttendanceActivity extends AppCompatActivity {

    RecyclerView recyclerStudents;
    TextView tvInfo, tvBottomSummary;
    Button btnDone, btnAddStudent, btnRemoveStudent;

    DBHelper db;
    String subject, date, timeslot;

    ArrayList<Student> studentList;
    StudentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mark_attendance);

        recyclerStudents = findViewById(R.id.recyclerStudents);
        tvInfo = findViewById(R.id.tvInfo);
        tvBottomSummary = findViewById(R.id.tvBottomSummary);

        btnDone = findViewById(R.id.btnDone);
        btnAddStudent = findViewById(R.id.btnAddStudent);
        btnRemoveStudent = findViewById(R.id.btnRemoveStudent);

        db = new DBHelper(this);

        subject = getIntent().getStringExtra("subject");
        date = getIntent().getStringExtra("date");
        timeslot = getIntent().getStringExtra("timeslot");

        if (subject == null || date == null || timeslot == null) {
            Toast.makeText(this, "Data missing!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvInfo.setText("Subject: " + subject + " | Date: " + date + " | Time: " + timeslot);

        recyclerStudents.setLayoutManager(new LinearLayoutManager(this));

        loadStudents();

        // ✅ Add Student
        btnAddStudent.setOnClickListener(v -> showAddStudentDialog());

        // ✅ Remove Student
        btnRemoveStudent.setOnClickListener(v -> showRemoveStudentDialog());

        // ✅ Done → Dashboard
        btnDone.setOnClickListener(v -> {
            Intent i = new Intent(MarkAttendanceActivity.this, DashboardActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            finish();
        });
    }

    private void loadStudents() {
        studentList = new ArrayList<>();

        Cursor c = db.getStudents();
        while (c.moveToNext()) {
            studentList.add(new Student(c.getString(0), "Not Marked"));
        }
        c.close();

        adapter = new StudentAdapter(this, studentList, subject, date, timeslot, this::updateBottomSummary);
        recyclerStudents.setAdapter(adapter);

        updateBottomSummary();
    }

    private void updateBottomSummary() {
        Cursor c = db.getSummaryForSession(subject, date, timeslot);

        int present = 0;
        int absent = 0;

        while (c.moveToNext()) {
            String status = c.getString(0);
            if (status.equalsIgnoreCase("Present")) present++;
            else if (status.equalsIgnoreCase("Absent")) absent++;
        }
        c.close();

        int total = present + absent;
        tvBottomSummary.setText("Present: " + present + " | Absent: " + absent + " | Total: " + total);
    }

    private void showAddStudentDialog() {
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        EditText inputName = new EditText(this);
        inputName.setHint("Enter Student Name");
        layout.addView(inputName);

        EditText inputId = new EditText(this);
        inputId.setHint("Enter Unique ID");
        layout.addView(inputId);

        new AlertDialog.Builder(this)
                .setTitle("Add Student")
                .setView(layout)
                .setPositiveButton("Add", (dialog, which) -> {
                    String name = inputName.getText().toString().trim();
                    String id = inputId.getText().toString().trim();

                    if (name.isEmpty() || id.isEmpty()) {
                        Toast.makeText(this, "Enter Name and ID!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (db.isStudentExists(name)) {
                        Toast.makeText(this, "Student Name already exists!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    // Check if ID exists (need helper or try-catch on unique constraint, or helper)
                    // Simplified: just try add. If unique constraint fails, it returns false.

                    boolean ok = db.addStudent(name, id);
                    if (ok) {
                        Toast.makeText(this, "Student Added ✅", Toast.LENGTH_SHORT).show();
                        loadStudents();
                    } else {
                        Toast.makeText(this, "Failed! ID might be duplicate ❌", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showRemoveStudentDialog() {
        EditText input = new EditText(this);
        input.setHint("Enter Student Name to Remove");

        new AlertDialog.Builder(this)
                .setTitle("Remove Student")
                .setView(input)
                .setPositiveButton("Remove", (dialog, which) -> {
                    String name = input.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(this, "Enter student name!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    db.deleteStudent(name);
                    Toast.makeText(this, "Student Removed ✅", Toast.LENGTH_SHORT).show();
                    loadStudents();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
