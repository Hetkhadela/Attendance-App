package com.hetkhadela.attendance;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "attendance.db";

    // ✅ IMPORTANT: Increased DB version from 1 to 2
    // ✅ IMPORTANT: Increased DB version from 2 to 3
    public DBHelper(Context context) {
        super(context, DB_NAME, null, 3);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // ✅ Subjects Table - Added faculty
        db.execSQL("CREATE TABLE IF NOT EXISTS subjects(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT UNIQUE," +
                "faculty TEXT)");

        // ✅ Students Table - Added unique_id
        db.execSQL("CREATE TABLE IF NOT EXISTS students(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "unique_id TEXT UNIQUE)");

        // ✅ Attendance Table
        db.execSQL("CREATE TABLE IF NOT EXISTS attendance(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "subject TEXT," +
                "date TEXT," +
                "timeslot TEXT," +
                "student_name TEXT," +
                "status TEXT)");

        // ✅ Insert default Students with IDs
        db.execSQL("INSERT INTO students(name, unique_id) VALUES" +
                "('Het Khadela', '101')," +
                "('Rahul Patel', '102')," +
                "('Priya Sharma', '103')," +
                "('Neha Joshi', '104')," +
                "('Aryan Mehta', '105')," +
                "('Riya Singh', '106')");

        // ✅ Insert default Subjects with Faculty
        db.execSQL("INSERT INTO subjects(name, faculty) VALUES ('Eco', 'Prof. Sharma')");
        db.execSQL("INSERT INTO subjects(name, faculty) VALUES ('Maths', 'Dr. Verma')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        // ✅ Drop old tables and recreate
        db.execSQL("DROP TABLE IF EXISTS subjects");
        db.execSQL("DROP TABLE IF EXISTS students");
        db.execSQL("DROP TABLE IF EXISTS attendance");

        onCreate(db);
    }

    // ✅ SUBJECTS
    public boolean addSubject(String name, String faculty) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("faculty", faculty);
        long res = db.insert("subjects", null, cv);
        return res != -1;
    }

    public void deleteSubject(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete subject
        db.delete("subjects", "name=?", new String[]{name});
        // ✅ Also delete attendance records for this subject
        db.delete("attendance", "subject=?", new String[]{name});
    }

    public Cursor getSubjects() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT name, faculty FROM subjects ORDER BY name ASC", null);
    }

    // ✅ STUDENTS
    public Cursor getStudents() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT name, unique_id FROM students ORDER BY id ASC", null);
    }

    // ✅ MARK ATTENDANCE (Insert/Update)
    public void markAttendance(String subject, String date, String timeslot, String studentName, String status) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor c = db.rawQuery(
                "SELECT id FROM attendance WHERE subject=? AND date=? AND timeslot=? AND student_name=?",
                new String[]{subject, date, timeslot, studentName}
        );

        ContentValues cv = new ContentValues();
        cv.put("subject", subject);
        cv.put("date", date);
        cv.put("timeslot", timeslot);
        cv.put("student_name", studentName);
        cv.put("status", status);

        if (c.moveToFirst()) {
            db.update("attendance", cv,
                    "subject=? AND date=? AND timeslot=? AND student_name=?",
                    new String[]{subject, date, timeslot, studentName});
        } else {
            db.insert("attendance", null, cv);
        }

        c.close();
    }

    // ✅ Dashboard summary by date
    public Cursor getSummaryByDate(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT status FROM attendance WHERE date=?", new String[]{date});
    }

    // ✅ Session summary by subject+date+timeslot
    public Cursor getSummaryForSession(String subject, String date, String timeslot) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT status FROM attendance WHERE subject=? AND date=? AND timeslot=?",
                new String[]{subject, date, timeslot});
    }

    // ✅ Register summary subject wise
    public Cursor getSubjectSummary(String subject) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT status FROM attendance WHERE subject=?", new String[]{subject});
    }

    // ✅ Subject wise present/absent count for selected date
    public Cursor getSubjectWiseSummaryByDate(String date) {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT subject, " +
                        "SUM(CASE WHEN status='Present' THEN 1 ELSE 0 END) AS presentCount, " +
                        "SUM(CASE WHEN status='Absent' THEN 1 ELSE 0 END) AS absentCount " +
                        "FROM attendance WHERE date=? " +
                        "GROUP BY subject",
                new String[]{date}
        );
    }

    // ✅ Add Student
    public boolean addStudent(String name, String uniqueId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("unique_id", uniqueId);
        long res = db.insert("students", null, cv);
        return res != -1;
    }

    // ✅ Delete Student
    public void deleteStudent(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("students", "name=?", new String[]{name});
    }

    // ✅ Check student exists (avoid duplicate)
    public boolean isStudentExists(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM students WHERE name=?", new String[]{name});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    // ✅ Get Student Name by ID
    public String getStudentNameById(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT name FROM students WHERE unique_id=?", new String[]{id});
        String name = null;
        if (c.moveToFirst()) {
            name = c.getString(0);
        }
        c.close();
        return name;
    }
    
    // ✅ Get Student ID by Name
    public String getStudentIdByName(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT unique_id FROM students WHERE name=?", new String[]{name});
        String id = null;
        if (c.moveToFirst()) {
            id = c.getString(0);
        }
        c.close();
        return id;
    }

    // ✅ Student wise subject summary
    public Cursor getStudentSubjectWiseAttendance(String studentName) {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT subject, " +
                        "SUM(CASE WHEN status='Present' THEN 1 ELSE 0 END) AS presentCount, " +
                        "SUM(CASE WHEN status='Absent' THEN 1 ELSE 0 END) AS absentCount " +
                        "FROM attendance WHERE student_name=? " +
                        "GROUP BY subject",
                new String[]{studentName}
        );
    }
}
