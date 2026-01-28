package com.hetkhadela.attendance;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.ViewHolder> {

    Context context;
    List<Student> list;
    DBHelper db;

    String subject, date, timeslot;
    Runnable refreshSummary;

    public StudentAdapter(Context context, List<Student> list,
                          String subject, String date, String timeslot,
                          Runnable refreshSummary) {
        this.context = context;
        this.list = list;
        this.subject = subject;
        this.date = date;
        this.timeslot = timeslot;
        this.refreshSummary = refreshSummary;
        db = new DBHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.student_item, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Student s = list.get(position);

        holder.tvName.setText((position + 1) + ". " + s.getName());
        holder.tvStatus.setText("Status: " + s.getStatus());

        holder.btnPresent.setOnClickListener(v -> {
            s.setStatus("Present");
            holder.tvStatus.setText("Status: Present");

            db.markAttendance(subject, date, timeslot, s.getName(), "Present");
            Toast.makeText(context, s.getName() + " marked Present ✅", Toast.LENGTH_SHORT).show();

            if (refreshSummary != null) refreshSummary.run();
        });

        holder.btnAbsent.setOnClickListener(v -> {
            s.setStatus("Absent");
            holder.tvStatus.setText("Status: Absent");

            db.markAttendance(subject, date, timeslot, s.getName(), "Absent");
            Toast.makeText(context, s.getName() + " marked Absent ❌", Toast.LENGTH_SHORT).show();

            if (refreshSummary != null) refreshSummary.run();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvStatus;
        Button btnPresent, btnAbsent;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tvName);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnPresent = itemView.findViewById(R.id.btnPresent);
            btnAbsent = itemView.findViewById(R.id.btnAbsent);
        }
    }
}
