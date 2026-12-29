package com.example.myapplication.data.auth;

import com.example.myapplication.data.entity.AuthSession;
import com.example.myapplication.data.http_models.User;

import java.time.ZonedDateTime;

public class AuthTokenManager {

    public AuthTokenManager() {
    }

    public static boolean validateSession(AuthSession authSession) {
        if (authSession == null || authSession.getExpiresAt() == null) {
            return false;
        }
        return authSession.getExpiresAt().isAfter(ZonedDateTime.now());
    }

    public static AuthSession createSessionObject(User user) {
        ZonedDateTime oneHourLater = ZonedDateTime.now().plusHours(1);
        AuthSession authSession = new AuthSession();
        authSession.setExpiresAt(oneHourLater);
        authSession.setUser_id(user.getId());
        authSession.setUsername(user.getUsername());
        authSession.setUser_type(user.getRole());
        return authSession;
    }
}
