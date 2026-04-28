package com.acadhub.app.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.acadhub.app.models.Attendance;
import java.util.List;

@Dao
public interface AttendanceDao {
    @Query("SELECT * FROM attendance")
    List<Attendance> getAllAttendance();

    @Insert
    void insert(Attendance attendance);

    @Update
    void update(Attendance attendance);
}
