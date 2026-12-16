package com.example.myapplication.data.entity;

import com.example.myapplication.data.http_models.User;

import java.util.Date;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "auth_sessions",
        indices = {@Index(value = {"id"}, unique = true)}
)
public class AuthSession {
    @primaryKey(autogenerate=true)
    private String id;

    @ColumnInfo(name="user_id")
    private String user_id;
    @ColumnInfo(name="expires_at")
    private Date expiresAt;

}
