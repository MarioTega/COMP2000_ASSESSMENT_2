package com.example.myapplication.data.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.example.myapplication.data.dao.AuthSessionDAO;
import com.example.myapplication.data.entity.AuthSession;


@Database(
        entities = {AuthSession.class},
        version = 1,
        exportSchema = true
)
public abstract class LocalAppDatabase extends RoomDatabase {
    public abstract AuthSessionDAO authSessionDAO();

}
