package com.hetkhadela.attendance;

import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class StudentAttendanceActivity extends AppCompatActivity {

    TextView tvStudentName, tvOverallStatus;
    android.widget.LinearLayout llSubjectContainer;
    String studentName;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_attendance);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        tvStudentName = findViewById(R.id.tvStudentName);
        tvOverallStatus = findViewById(R.id.tvOverallStatus);
        llSubjectContainer = findViewById(R.id.llSubjectContainer);

        db = new DBHelper(this);

        String studentName = getIntent().getStringExtra("STUDENT_NAME");

        if (studentName == null) {
             studentName = "Student";
        }
        
        String id = db.getStudentIdByName(studentName);
        String displayName = studentName;
        if (id != null) {
            displayName += " (ID: " + id + ")";
        }

        tvStudentName.setText(displayName);

        loadAttendance(studentName);
    }

    private void loadAttendance(String name) {
        Cursor c = db.getStudentSubjectWiseAttendance(name);
        
        llSubjectContainer.removeAllViews(); // clear prev

        int totalPresent = 0;
        int totalAbsent = 0;
        
        android.view.LayoutInflater inflater = android.view.LayoutInflater.from(this);

        while (c.moveToNext()) {
            String subject = c.getString(0);
            int present = c.getInt(1);
            int absent = c.getInt(2);

            totalPresent += present;
            totalAbsent += absent;
            
            int total = present + absent;
            int percentage = (total == 0) ? 0 : (present * 100 / total);
            
            // Inflate row
            android.view.View row = inflater.inflate(R.layout.item_subject_attendance, llSubjectContainer, false);
            
            TextView tvSub = row.findViewById(R.id.tvItemSubject);
            TextView tvPerc = row.findViewById(R.id.tvItemPercentage);
            TextView tvPres = row.findViewById(R.id.tvItemPresent);
            TextView tvAbs = row.findViewById(R.id.tvItemAbsent);
            
            tvSub.setText(subject);
            tvPerc.setText(percentage + "%");
            tvPres.setText("Present: " + present);
            tvAbs.setText("Absent: " + absent);
            
            llSubjectContainer.addView(row);
        }
        c.close();

        int grandTotal = totalPresent + totalAbsent;
        int grandPercentage = (grandTotal == 0) ? 0 : (totalPresent * 100 / grandTotal);
        
        tvOverallStatus.setText("Total Present: " + totalPresent + " | Absent: " + totalAbsent + "\nOverall: " + grandPercentage + "%");
        
        if (llSubjectContainer.getChildCount() == 0) {
             TextView empty = new TextView(this);
             empty.setText("No attendance records found.");
             empty.setPadding(20,20,20,20);
             llSubjectContainer.addView(empty);
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
