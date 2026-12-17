package com.example.myapplication.data.entity;


import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "rooms",
        indices = {@Index(value = {"id"}, unique = true)}
)
public class Rooms {
    @PrimaryKey(autoGenerate = true)
    private Long id;
    @ColumnInfo(name="room_name")
    private String name;
    @ColumnInfo(name="room_capacity")
    private int capacity;
    @ColumnInfo(name="room_type")
    private String type;


}
