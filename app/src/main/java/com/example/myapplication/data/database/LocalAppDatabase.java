package com.example.myapplication.data.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.myapplication.data.dao.AuthSessionDAO;
import com.example.myapplication.data.entity.AuthSession;
import com.example.myapplication.data.utils.Converter;


@Database(
        entities = {AuthSession.class},
        version = 1,
        exportSchema = true
)
@TypeConverters({Converter.class})
public abstract class LocalAppDatabase extends RoomDatabase {
    public abstract AuthSessionDAO authSessionDAO();

}
