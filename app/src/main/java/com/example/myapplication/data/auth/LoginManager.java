package com.example.myapplication.data.auth;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.example.myapplication.data.entity.AuthSession;
import com.example.myapplication.data.http_models.ApiClient;
import com.example.myapplication.data.http_models.ApiService;
import com.example.myapplication.data.http_models.User;
import com.example.myapplication.data.http_models.UserArray;
import com.example.myapplication.data.repositories.AuthSessionRepo;
import com.example.myapplication.ui.BookingsActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginManager {
    private static final String TAG = "LoginManager";

    private final String providedUsername;
    private final String providedPassword;
    private ArrayList<User> users;
    private final TextView credentialsError;
    private final TextView networkError;
    private final View progressBar;
    private final Button signInButton;
    private final Context context;

    private void setLoading(boolean loading) {
        if (progressBar != null) {
            progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        }
        if (signInButton != null) {
            signInButton.setEnabled(!loading);
        }
    }

    private void setUsers(List<User> users) {
        this.users = users != null ? new ArrayList<>(users) : new ArrayList<>();
    }

    private void createSession(User u) {
        AuthSession session = AuthTokenManager.createSessionObject(u);
        AuthSessionRepo repo = new AuthSessionRepo(this.context);
        repo.createSession(session, sessionId -> {
            setLoading(false);
            if (isActivityGone()) return;
            if (sessionId != null) {
                Log.d(TAG, "Session created id=" + sessionId + " role=" + u.getRole());
                Intent intent = new Intent(this.context, BookingsActivity.class);
                this.context.startActivity(intent);
                if (this.context instanceof Activity) {
                    ((Activity) this.context).finish();
                }
            } else {
                Log.e(TAG, "Failed to insert auth session (sessionId was null)");
                showNetworkError();
            }
        });
    }

    private void validateUser() {
        if (users != null) {
            for (User u : this.users) {
                if (u != null
                        && Objects.equals(u.getUsername(), providedUsername)
                        && Objects.equals(u.getPassword(), providedPassword)) {
                    createSession(u);
                    return;
                }
            }
        }
        setLoading(false);
        Log.d(TAG, "No matching user found for username='" + providedUsername + "'");
        showCredentialsError("Invalid username or password");
    }

    private void showCredentialsError(String message) {
        if (credentialsError != null) {
            credentialsError.setText(message);
            credentialsError.setVisibility(View.VISIBLE);
        }
    }

    private void showNetworkError() {
        if (networkError != null) {
            networkError.setVisibility(View.VISIBLE);
        }
    }

    private boolean isActivityGone() {
        if (context instanceof Activity) {
            Activity activity = (Activity) context;
            return activity.isFinishing() || activity.isDestroyed();
        }
        return false;
    }

    public LoginManager(
            String providedUsername,
            String providedPassword,
            Context context,
            TextView credentialsError,
            TextView networkError,
            View progressBar,
            Button signInButton
    ) {
        this.providedUsername = providedUsername;
        this.providedPassword = providedPassword;
        this.context = context;
        this.credentialsError = credentialsError;
        this.networkError = networkError;
        this.progressBar = progressBar;
        this.signInButton = signInButton;
        this.users = null;

        setLoading(true);
        ApiService api = ApiClient.getService();
        api.getUsers().enqueue(new Callback<UserArray>() {
            @Override
            public void onResponse(Call<UserArray> call, Response<UserArray> response) {
                if (isActivityGone()) return;
                if (response.isSuccessful() && response.body() != null) {
                    setUsers(response.body().getUsersList());
                    Log.d(TAG, "Fetched " + users.size() + " users");
                    validateUser();
                } else {
                    setLoading(false);
                    Log.e(TAG, "An error occurred: HTTP " + response.code());
                    showNetworkError();
                }
            }

            @Override
            public void onFailure(Call<UserArray> call, Throwable throwable) {
                if (isActivityGone()) return;
                setLoading(false);
                Log.e(TAG, "Request failed: " + throwable.getMessage(), throwable);
                showNetworkError();
            }
        });
    }
}
