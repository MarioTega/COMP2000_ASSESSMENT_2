package com.example.myapplication.data.entity;

import com.example.myapplication.data.http_models.User;

import java.time.ZonedDateTime;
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

    @ColumnInfo(name="user_type")
    private String user_type;
    @ColumnInfo(name="expires_at")
    private ZonedDateTime expiresAt;

    public AuthSession(String user_id,ZonedDateTime expiresAt,String user_type){
        this.user_id=user_id;
        this.expiresAt=expiresAt;
        this.user_type=user_type;

    }
    public ZonedDateTime getExpiry(){return this.expiresAt;}

}
