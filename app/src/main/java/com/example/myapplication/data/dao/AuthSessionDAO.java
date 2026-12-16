package com.example.myapplication.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.myapplication.data.entity.AuthSession;

import java.util.ArrayList;
import java.util.List;

@Dao
public interface AuthSessionDAO {
    @Query("SELECT * FROM auth_sessions WHERE id=:sessionId")
    AuthSession getSessionById(Long sessionId);

    @Query("SELECT * FROM auth_sessions ORDER BY expires_at DESC")
    List<AuthSession> getAllSessions();

    @Query("SELECT * FROM auth_sessions ORDER BY expires_at DESC LIMIT 1")
    AuthSession getSessionFirst();

    @Insert(onConflict = OnConflictStrategy.ABORT)
    Long insert(AuthSession authSession);

    @Update
    int update(AuthSession authSession);

    @Delete
    int delete(AuthSession authSession);

    @Query("DELETE FROM auth_sessions WHERE id=:sessionId")
    int deleteSessionById(Long sessionId);


}
