package com.hetkhadela.attendance;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    TextView tvEco, tvMaths;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        tvEco = findViewById(R.id.tvEco);
        tvMaths = findViewById(R.id.tvMaths);

        db = new DBHelper(this);

        // ✅ Calculate Percentage subject wise (All dates + all timeslots)
        tvEco.setText("Eco - " + getPercentBySubject("Eco") + "%");
        tvMaths.setText("Maths - " + getPercentBySubject("Maths") + "%");
    }

    // ✅ Calculate overall percentage of subject from database
    private int getPercentBySubject(String subject) {

        // ✅ This query will fetch statuses of subject (All sessions)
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

        return total == 0 ? 0 : (present * 100 / total);
    }
}
