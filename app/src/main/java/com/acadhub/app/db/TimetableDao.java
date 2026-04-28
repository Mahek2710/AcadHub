package com.acadhub.app.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.acadhub.app.models.TimetableEntry;
import java.util.List;

@Dao
public interface TimetableDao {
    @Query("SELECT * FROM timetable WHERE day = :day ORDER BY time ASC")
    List<TimetableEntry> getEntriesByDay(String day);

    @Query("SELECT * FROM timetable")
    List<TimetableEntry> getAllEntries();

    @Insert
    void insert(TimetableEntry entry);

    @Update
    void update(TimetableEntry entry);

    @Delete
    void delete(TimetableEntry entry);
}
