package com.acadhub.app.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.acadhub.app.models.Assignment;
import java.util.List;

@Dao
public interface AssignmentDao {
    @Query("SELECT * FROM assignments")
    List<Assignment> getAllAssignments();

    @Insert
    void insert(Assignment assignment);

    @Update
    void update(Assignment assignment);

    @Delete
    void delete(Assignment assignment);
}