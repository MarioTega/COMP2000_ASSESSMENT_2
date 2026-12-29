package com.example.myapplication.data.entity;

import androidx.room.ColumnInfo;

import java.time.ZonedDateTime;

/** Joined Room projection combining a {@link MeetingSlots} row with its {@link Rooms} details. */
public class BookingSlotDetail {
    @ColumnInfo(name = "id")
    public Long id;

    @ColumnInfo(name = "room_id")
    public Long room_id;

    @ColumnInfo(name = "room_name")
    public String room_name;

    @ColumnInfo(name = "room_capacity")
    public int room_capacity;

    @ColumnInfo(name = "room_type")
    public String room_type;

    @ColumnInfo(name = "meeting_start")
    public ZonedDateTime meeting_start;

    @ColumnInfo(name = "meeting_end")
    public ZonedDateTime meeting_end;

    @ColumnInfo(name = "booked_by")
    public String booked_by;

    @ColumnInfo(name = "booked_by_name")
    public String booked_by_name;

    @ColumnInfo(name = "status")
    public String status;

    @ColumnInfo(name = "reason")
    public String reason;

    @ColumnInfo(name = "updated_at")
    public ZonedDateTime updated_at;
}
