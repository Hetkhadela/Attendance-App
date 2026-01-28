package com.hetkhadela.attendance;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    Button btnViewRegister, btnMarkAttendance;
    TextView tvSummary, tvFacultyList;
    android.widget.LinearLayout llDashboardSubjectContainer;
    
    // ✅ Search
    android.widget.EditText etSearchStudent;
    android.widget.ImageButton btnSearch;

    DBHelper db;
    String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        btnMarkAttendance = findViewById(R.id.btnMarkAttendance);
        tvSummary = findViewById(R.id.tvSummary);
        tvFacultyList = findViewById(R.id.tvFacultyList);
        llDashboardSubjectContainer = findViewById(R.id.llDashboardSubjectContainer);

        
        etSearchStudent = findViewById(R.id.etSearchStudent);
        btnSearch = findViewById(R.id.btnSearch);

        db = new DBHelper(this);

        // For summary, default to today
        selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        btnMarkAttendance.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, SubjectActivity.class))
        );
        
        // ✅ Search Button Click
        btnSearch.setOnClickListener(v -> {
            String input = etSearchStudent.getText().toString().trim();
            if (!input.isEmpty()) {
                String studentName = null;
                
                // 1. Check if input is Name
                if (db.isStudentExists(input)) {
                    studentName = input;
                } 
                // 2. Check if input is ID
                else {
                    studentName = db.getStudentNameById(input);
                }
                
                if (studentName != null) {
                    Intent i = new Intent(DashboardActivity.this, StudentAttendanceActivity.class);
                    i.putExtra("STUDENT_NAME", studentName);
                    startActivity(i);
                } else {
                    android.widget.Toast.makeText(DashboardActivity.this, "Student not found by Name or ID", android.widget.Toast.LENGTH_SHORT).show();
                }
            } else {
                android.widget.Toast.makeText(DashboardActivity.this, "Please enter Name or ID", android.widget.Toast.LENGTH_SHORT).show();
            }
        });


        loadFacultyDetails();
    }



    private void loadFacultyDetails() {
        Cursor c = db.getSubjects();
        StringBuilder sb = new StringBuilder();

        while (c.moveToNext()) {
            String subject = c.getString(0);
            String faculty = c.getString(1); // 1 is index of faculty column

            if (faculty == null || faculty.isEmpty()) {
                faculty = "N/A";
            }

            sb.append("• ").append(subject).append(" - ").append(faculty).append("\n");
        }
        c.close();

        if (sb.length() == 0) {
            tvFacultyList.setText("No subjects found.");
        } else {
            tvFacultyList.setText(sb.toString().trim());
        }
    }

    private void updateOverallSummary(String date) {
        Cursor c = db.getSummaryByDate(date);

        int present = 0;
        int absent = 0;

        while (c.moveToNext()) {
            String status = c.getString(0);
            if (status.equalsIgnoreCase("Present")) present++;
            else if (status.equalsIgnoreCase("Absent")) absent++;
        }
        c.close();

        int total = present + absent;
        int percentage = (total == 0) ? 0 : (present * 100 / total);

        tvSummary.setText("Present: " + present + " | Absent: " + absent +
                "\nTotal: " + total +
                "\nPercentage: " + percentage + "%");
    }

    // ✅ NEW: Subject wise summary
    private void updateSubjectWiseSummary(String date) {

        Cursor c = db.getSubjectWiseSummaryByDate(date);
        
        llDashboardSubjectContainer.removeAllViews();
        
        android.view.LayoutInflater inflater = android.view.LayoutInflater.from(this);
        boolean hasData = false;

        while (c.moveToNext()) {
            hasData = true;
            String subject = c.getString(0);
            int present = c.getInt(1);
            int absent = c.getInt(2);

            int total = present + absent;
            int percent = (total == 0) ? 0 : (present * 100 / total);

            // Inflate row
            android.view.View row = inflater.inflate(R.layout.item_subject_attendance, llDashboardSubjectContainer, false);
            
            TextView tvSub = row.findViewById(R.id.tvItemSubject);
            TextView tvPerc = row.findViewById(R.id.tvItemPercentage);
            TextView tvPres = row.findViewById(R.id.tvItemPresent);
            TextView tvAbs = row.findViewById(R.id.tvItemAbsent);
            
            tvSub.setText(subject);
            tvPerc.setText(percent + "%");
            tvPres.setText("Present: " + present);
            tvAbs.setText("Absent: " + absent);
            
            llDashboardSubjectContainer.addView(row);
        }

        c.close();
        
        if (!hasData) {
             TextView empty = new TextView(this);
             empty.setText("No attendance marked for today.");
             empty.setPadding(0,10,0,10);
             empty.setTextColor(getResources().getColor(android.R.color.darker_gray));
             llDashboardSubjectContainer.addView(empty);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateOverallSummary(selectedDate);
        updateSubjectWiseSummary(selectedDate);
    }
}
