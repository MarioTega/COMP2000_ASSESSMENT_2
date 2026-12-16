package com.example.myapplication.data.database;

import androidx.room.Room;

import java.util.concurrent.ExecutorService;

public final class LocalDatabaseProvider {
    private static volatile LocalAppDatabase instance;
    private static ExecutorService dbExecutor;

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
    public static ExecutorService executor() {
        return dbExecutor;
    }

    public static void runOnMain(Runnable runnable) {
        mainHandler.post(runnable);
    }
}
