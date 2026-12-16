package com.example.myapplication.data.database;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.room.OnConflictStrategy;
import androidx.room.Room;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class LocalDatabaseProvider {
    private static volatile LocalAppDatabase instance;
    private static final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    private LocalDatabaseProvider() {}

    public static LocalAppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (LocalDatabaseProvider.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            LocalAppDatabase.class,
                            "app.db"
                    ).build();
                }
            }
        }
        return instance;
    }
    public static ExecutorService executor(){

            return dbExecutor;

    }

    public static void runOnMain(Runnable runnable) {
        mainHandler.post(runnable);
    }
}
