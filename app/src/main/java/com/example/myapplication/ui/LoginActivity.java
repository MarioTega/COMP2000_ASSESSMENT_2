
package com.example.myapplication.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.R;
import com.example.myapplication.data.auth.LoginManager;


public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        EditText username = findViewById(R.id.usernameField);
        EditText password = findViewById(R.id.passwordField);

        TextView credentialsError = findViewById(R.id.credentialsError);
        TextView networkError = findViewById(R.id.networkError);
        View loginProgress = findViewById(R.id.loginProgress);

        // Hide username error as soon as the user starts typing
        username.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                if (!s.toString().trim().isEmpty()) {
                    credentialsError.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Hide password error as soon as the user starts typing
        password.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                if (!s.toString().isEmpty()) {
                    credentialsError.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        Button signInButton = findViewById(R.id.signInButton);

        signInButton.setOnClickListener(v -> {
            boolean usernameEmpty =
                    username.getText().toString().trim().isEmpty();

            boolean passwordEmpty =
                    password.getText().toString().isEmpty();

            if (usernameEmpty || passwordEmpty) {
                credentialsError.setText("Username and Password are required");
                credentialsError.setVisibility(View.VISIBLE);
                return;
            }

            credentialsError.setVisibility(View.GONE);
            networkError.setVisibility(View.GONE);
            try {
                new LoginManager(
                        username.getText().toString().trim(),
                        password.getText().toString(),
                        LoginActivity.this,
                        credentialsError,
                        networkError,
                        loginProgress,
                        signInButton
                );
            } catch (Exception e) {
                loginProgress.setVisibility(View.GONE);
                signInButton.setEnabled(true);
                networkError.setVisibility(View.VISIBLE);
            }
        });
    }
}
