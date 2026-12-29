package com.example.myapplication.data.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.time.ZonedDateTime;

@Entity(
        tableName = "auth_sessions",
        indices = {@Index(value = {"id"}, unique = true)}
)
public class AuthSession {
    @PrimaryKey(autoGenerate = true)
    private Long id;

    @ColumnInfo(name = "user_id")
    private String user_id;

    @ColumnInfo(name = "username")
    private String username;

    @ColumnInfo(name = "user_type")
    private String user_type;

    @ColumnInfo(name = "expires_at")
    private ZonedDateTime expiresAt;

    public AuthSession() {
    }

    public Long getId() { return this.id; }
    public void setId(Long id) { this.id = id; }

    public String getUser_id() { return this.user_id; }
    public void setUser_id(String user_id) { this.user_id = user_id; }

    public String getUsername() { return this.username; }
    public void setUsername(String username) { this.username = username; }

    public String getUser_type() { return this.user_type; }
    public void setUser_type(String user_type) { this.user_type = user_type; }

    public ZonedDateTime getExpiresAt() { return this.expiresAt; }
    public void setExpiresAt(ZonedDateTime expiresAt) { this.expiresAt = expiresAt; }

    public boolean isManager() {
        return "manager".equalsIgnoreCase(this.user_type);
    }
}
