package com.hetkhadela.attendance;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import android.widget.CalendarView;
import java.util.Calendar;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CalendarActivity extends AppCompatActivity {

    android.widget.TextView tvMonthTitle;
    android.widget.GridView calendarGrid;
    android.widget.ImageButton btnPrevMonth, btnNextMonth;
    
    Spinner spinnerTime;
    Button btnContinue;
    android.widget.TextView tvDateStatus;
    com.google.android.material.card.MaterialCardView cardDateStatus;

    Calendar currentCal;
    String subject = "";
    String selectedDate = "";
    
    DBHelper db;
    java.util.List<Date> days = new java.util.ArrayList<>();
    java.util.Map<String, String> attendanceMap = new java.util.HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        tvMonthTitle = findViewById(R.id.tvMonthTitle);
        calendarGrid = findViewById(R.id.calendarGrid);
        btnPrevMonth = findViewById(R.id.btnPrevMonth);
        btnNextMonth = findViewById(R.id.btnNextMonth);
        
        spinnerTime = findViewById(R.id.spinnerTime);
        btnContinue = findViewById(R.id.btnContinue);
        tvDateStatus = findViewById(R.id.tvDateStatus);
        cardDateStatus = findViewById(R.id.cardDateStatus);
        
        db = new DBHelper(this);

        subject = getIntent().getStringExtra("subject");
        
        currentCal = Calendar.getInstance();
        currentCal.set(Calendar.DAY_OF_MONTH, 1);
        
        // TimeSlots
        String[] slots = {"9:00 - 10:00", "10:00 - 11:00", "11:00 - 12:00", "12:00 - 1:00"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, slots);
        spinnerTime.setAdapter(adapter);

        updateCalendar();
        
        btnPrevMonth.setOnClickListener(v -> {
            currentCal.add(Calendar.MONTH, -1);
            updateCalendar();
        });
        
        btnNextMonth.setOnClickListener(v -> {
            currentCal.add(Calendar.MONTH, 1);
            updateCalendar();
        });
        
        calendarGrid.setOnItemClickListener((parent, view, position, id) -> {
             Date date = days.get(position);
             if (date != null) {
                 selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date);
                 showDateStatus(selectedDate);
                 // Highlight verification or Toast? Maybe just show status.
             }
        });

        btnContinue.setOnClickListener(v -> {
            String timeslot = spinnerTime.getSelectedItem().toString();
            if (subject == null || subject.isEmpty()) {
                Toast.makeText(this, "Subject not found", Toast.LENGTH_SHORT).show();
                return;
            }
            if (selectedDate.isEmpty()) {
                 selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            }

            Intent i = new Intent(CalendarActivity.this, MarkAttendanceActivity.class);
            i.putExtra("subject", subject);
            i.putExtra("date", selectedDate);
            i.putExtra("timeslot", timeslot);
            startActivity(i);
        });
        
        // Select today initially
        selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        showDateStatus(selectedDate);
    }
    
    private void updateCalendar() {
        days.clear();
        attendanceMap.clear();
        
        // Header
        tvMonthTitle.setText(new SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(currentCal.getTime()));
        
        Calendar cal = (Calendar) currentCal.clone();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        int firstDay = cal.get(Calendar.DAY_OF_WEEK) - 1; // 0=Sunday
        int maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        
        // Add empty spaces
        for (int i = 0; i < firstDay; i++) {
            days.add(null);
        }
        
        // Add days
        for (int i = 1; i <= maxDays; i++) {
            days.add(cal.getTime());
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        
        // Fetch Attendance for this month
        fetchAttendanceForMonth();
        
        calendarGrid.setAdapter(new CalendarAdapter());
    }
    
    private void fetchAttendanceForMonth() {
        // We want all attendance for SUBJECT in YYYY-MM
        String monthPrefix = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(currentCal.getTime());
        // Simple query
        Cursor c = db.getReadableDatabase().rawQuery(
            "SELECT date, status FROM attendance WHERE subject=? AND date LIKE ?", 
            new String[]{subject, monthPrefix + "%"}
        );
        
        while (c.moveToNext()) {
            String d = c.getString(0);
            String s = c.getString(1); // Present, Absent
            
            // Prioritize: If ANY record is Absent, mark Absent? Or count?
            // User says "give some colour". Simple: 
            // If we have mixed, maybe show Orange? Or show last?
            // Let's assume Present priority or just show status.
            // Map: Date -> Status
            // Logic: If map already has status, handle conflict.
            // If existing is Absent, keep Absent. If new is Absent, overwrite Present.
            
            String existing = attendanceMap.get(d);
            if (existing == null) {
                attendanceMap.put(d, s);
            } else {
                 if (s.equalsIgnoreCase("Absent")) {
                     attendanceMap.put(d, "Absent");
                 }
                 // Else keep existing (Present/Absent)
            }
        }
        c.close();
    }
    
    private void showDateStatus(String date) {
        String status = "None";
        // Check DB for specific date
        Cursor check = db.getReadableDatabase().rawQuery("SELECT status FROM attendance WHERE subject=? AND date=?", new String[]{subject, date});
        int p = 0, a = 0;
        while(check.moveToNext()){
            String s = check.getString(0);
            if(s.equalsIgnoreCase("Present")) p++;
            if(s.equalsIgnoreCase("Absent")) a++;
        }
        check.close();
        
        if (p > 0 || a > 0) {
             if (p >= a) { // Mostly present
                 tvDateStatus.setText("Present (" + date + ")");
                 tvDateStatus.setTextColor(android.graphics.Color.parseColor("#2E7D32")); // Dark Green
                 cardDateStatus.setCardBackgroundColor(android.graphics.Color.parseColor("#E8F5E9")); // Light Green
             } else {
                 tvDateStatus.setText("Absent (" + date + ")");
                 tvDateStatus.setTextColor(android.graphics.Color.parseColor("#C62828")); // Dark Red
                 cardDateStatus.setCardBackgroundColor(android.graphics.Color.parseColor("#FFEBEE")); // Light Red
             }
        } else {
            tvDateStatus.setText("No data for " + date);
            tvDateStatus.setTextColor(getResources().getColor(android.R.color.tab_indicator_text));
            cardDateStatus.setCardBackgroundColor(android.graphics.Color.parseColor("#F5F5F5"));
        }
    }
    
    private class CalendarAdapter extends android.widget.BaseAdapter {
        @Override
        public int getCount() { return days.size(); }
        @Override
        public Object getItem(int position) { return days.get(position); }
        @Override
        public long getItemId(int position) { return position; }
        
        @Override
        public android.view.View getView(int position, android.view.View convertView, android.view.ViewGroup parent) {
            if (convertView == null) {
                convertView = android.view.LayoutInflater.from(CalendarActivity.this).inflate(R.layout.item_calendar_day, parent, false);
            }
            
            android.widget.TextView tv = convertView.findViewById(R.id.tvDay);
            Date date = days.get(position);
            
            if (date == null) {
                tv.setText("");
                tv.setBackground(null);
            } else {
                int day = Integer.parseInt(new SimpleDateFormat("d", Locale.getDefault()).format(date));
                tv.setText(String.valueOf(day));
                
                String dateStr = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date);
                String status = attendanceMap.get(dateStr);
                
                if (status != null) {
                    if (status.equalsIgnoreCase("Present")) {
                        tv.setBackgroundColor(android.graphics.Color.parseColor("#C8E6C9")); // Green 100
                    } else if (status.equalsIgnoreCase("Absent")) {
                        tv.setBackgroundColor(android.graphics.Color.parseColor("#FFCDD2")); // Red 100
                    } else {
                        tv.setBackgroundResource(0);
                    }
                } else {
                    tv.setBackgroundResource(0);
                }
                
                // Highlight selected?
                if (dateStr.equals(selectedDate)) {
                    // Add border or darker color?
                    // Simplicity: just rely on status card text
                }
            }
            return convertView;
        }
    }

}
