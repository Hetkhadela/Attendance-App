package com.hetkhadela.attendance;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class SubjectActivity extends AppCompatActivity {

    Button btnAddSubject;
    ListView listSubjects;

    DBHelper db;
    ArrayList<String> subjects;        // subject names (Eco, Maths...)
    ArrayList<String> displayList;     // display list (Eco - 50%)
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject);

        btnAddSubject = findViewById(R.id.btnAddSubject);
        listSubjects = findViewById(R.id.listSubjects);

        db = new DBHelper(this);

        subjects = new ArrayList<>();
        displayList = new ArrayList<>();

        loadSubjectsWithPercent();

        // ✅ Add subject
        btnAddSubject.setOnClickListener(v -> showAddDialog());

        // ✅ Click subject → open CalendarActivity
        listSubjects.setOnItemClickListener((parent, view, position, id) -> {
            String subjectName = subjects.get(position); // real subject name

            Intent i = new Intent(SubjectActivity.this, CalendarActivity.class);
            i.putExtra("subject", subjectName);
            startActivity(i);
        });

        // ✅ Long press → delete subject
        listSubjects.setOnItemLongClickListener((parent, view, position, id) -> {
            String subjectName = subjects.get(position);

            new AlertDialog.Builder(this)
                    .setTitle("Remove Subject")
                    .setMessage("Do you want to remove \"" + subjectName + "\" ?")
                    .setPositiveButton("Remove", (dialog, which) -> {
                        db.deleteSubject(subjectName);
                        loadSubjectsWithPercent();
                        Toast.makeText(this, "Subject Removed ✅", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();

            return true;
        });
    }

    // ✅ Load subject + show % like "Eco - 50%"
    private void loadSubjectsWithPercent() {
        subjects.clear();
        displayList.clear();

        Cursor c = db.getSubjects();
        while (c.moveToNext()) {
            String subjectName = c.getString(0);
            subjects.add(subjectName);

            int percent = getPercentBySubject(subjectName);
            displayList.add(subjectName + " - " + percent + "%");
        }
        c.close();

        // ✅ Display like register page
        adapter = new ArrayAdapter<>(this, R.layout.subject_row, R.id.tvRow, displayList);
        listSubjects.setAdapter(adapter);
    }

    // ✅ Calculate percentage for each subject
    private int getPercentBySubject(String subject) {

        Cursor c = db.getSubjectSummary(subject);

        int present = 0;
        int total = 0;

        while (c.moveToNext()) {
            String status = c.getString(0);
            total++;

            if (status.equalsIgnoreCase("Present")) {
                present++;
            }
        }

        c.close();

        return (total == 0) ? 0 : (present * 100 / total);
    }

    private void showAddDialog() {
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        EditText inputSubject = new EditText(this);
        inputSubject.setHint("Enter Subject Name");
        layout.addView(inputSubject);

        EditText inputFaculty = new EditText(this);
        inputFaculty.setHint("Enter Faculty Name");
        layout.addView(inputFaculty);

        new AlertDialog.Builder(this)
                .setTitle("Add Subject")
                .setView(layout)
                .setPositiveButton("Add", (dialog, which) -> {
                    String name = inputSubject.getText().toString().trim();
                    String faculty = inputFaculty.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(this, "Enter subject name", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (faculty.isEmpty()) faculty = "Unknown";

                    boolean ok = db.addSubject(name, faculty);
                    if (ok) {
                        loadSubjectsWithPercent();
                        Toast.makeText(this, "Subject Added ✅", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Subject already exists ❌", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ✅ Refresh after attendance marking
    @Override
    protected void onResume() {
        super.onResume();
        loadSubjectsWithPercent();
    }
}
