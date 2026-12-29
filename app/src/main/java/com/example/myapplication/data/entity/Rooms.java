package com.example.myapplication.data.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "rooms",
        indices = {@Index(value = {"id"}, unique = true)}
)
public class Rooms {
    @PrimaryKey(autoGenerate = true)
    private Long id;

    @ColumnInfo(name = "room_name")
    private String name;

    @ColumnInfo(name = "room_capacity")
    private int capacity;

    @ColumnInfo(name = "room_type")
    private String type;

    public Rooms() {
    }

    @Ignore
    public Rooms(String name, int capacity, String type) {
        this.name = name;
        this.capacity = capacity;
        this.type = type;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
