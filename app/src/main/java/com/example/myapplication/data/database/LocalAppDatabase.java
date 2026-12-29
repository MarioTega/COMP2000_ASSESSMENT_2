package com.example.myapplication.data.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.myapplication.data.dao.AuthSessionDAO;
import com.example.myapplication.data.dao.MeetingSlotDAO;
import com.example.myapplication.data.dao.RoomDAO;
import com.example.myapplication.data.entity.AuthSession;
import com.example.myapplication.data.entity.MeetingSlots;
import com.example.myapplication.data.entity.Rooms;
import com.example.myapplication.data.utils.Converter;

@Database(
        entities = {AuthSession.class, Rooms.class, MeetingSlots.class},
        version = 2,
        exportSchema = true
)
@TypeConverters({Converter.class})
public abstract class LocalAppDatabase extends RoomDatabase {
    public abstract AuthSessionDAO authSessionDAO();
    public abstract RoomDAO roomDAO();
    public abstract MeetingSlotDAO meetingSlotDAO();
}
