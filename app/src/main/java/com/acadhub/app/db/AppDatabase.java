package com.acadhub.app.db;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.acadhub.app.models.Note;
import com.acadhub.app.models.Assignment;
import com.acadhub.app.models.TimetableEntry;
import com.acadhub.app.models.Attendance;

@Database(entities = {Note.class, Assignment.class, TimetableEntry.class, Attendance.class}, version = 5)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract NoteDao noteDao();
    public abstract AssignmentDao assignmentDao();
    public abstract TimetableDao timetableDao();
    public abstract AttendanceDao attendanceDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "acadhub_db")
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build();
        }
        return instance;
    }
}
