package com.example.myapplication.data.entity;


import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.time.ZonedDateTime;

@Entity(
        tableName = "meeting_slots",
        indices = {@Index(value = {"id"}, unique = true)}
)
public class MeetingSlots {
    @PrimaryKey(autoGenerate = true)
    private Long id;
    @ColumnInfo(name="meeting_start")
    private ZonedDateTime meeting_start;
    @ColumnInfo(name="meeting_end")
    private ZonedDateTime meeting_end;
    @ColumnInfo(name="room_id")
    private Long room_id;
    @ColumnInfo(name="booked_by")
    private Long user_id;
    @ColumnInfo(name="status")
    private String status;
    @ColumnInfo(name="reason")
    private String reason;
    @ColumnInfo(name="locked_by")
    private Long sessionId;
    @ColumnInfo(name="locked_expiry")
    private ZonedDateTime locked_expiry;
    



}
