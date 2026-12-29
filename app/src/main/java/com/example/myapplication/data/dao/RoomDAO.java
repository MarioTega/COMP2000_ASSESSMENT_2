package com.example.myapplication.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.myapplication.data.entity.Rooms;

import java.util.List;

@Dao
public interface RoomDAO {
    @Query("SELECT * FROM rooms ORDER BY room_type ASC, room_name ASC")
    List<Rooms> getAllRooms();

    @Query("SELECT * FROM rooms WHERE id = :roomId LIMIT 1")
    Rooms getRoomById(Long roomId);

    @Query("SELECT COUNT(*) FROM rooms")
    int countRooms();

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(Rooms room);

    @Insert(onConflict = OnConflictStrategy.ABORT)
    List<Long> insertAll(List<Rooms> rooms);
}
