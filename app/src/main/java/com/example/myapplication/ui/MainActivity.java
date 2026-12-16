
package com.example.myapplication.ui;

import android.content.Context;
import android.content.Intent;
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
import com.example.myapplication.data.auth.AuthTokenManager;
import com.example.myapplication.data.auth.LoginManager;
import com.example.myapplication.data.dao.AuthSessionDAO;
import com.example.myapplication.data.entity.AuthSession;
import com.example.myapplication.data.http_models.User;
import com.example.myapplication.data.repositories.AuthSessionRepo;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;



public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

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
        TextView networkError=findViewById(R.id.networkError);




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

            // Validate username and password are non-empty
            if (usernameEmpty | passwordEmpty) {
                credentialsError.setText("Username and Password are required");
                credentialsError.setVisibility(View.VISIBLE);
            } else {
                credentialsError.setVisibility(View.GONE);
            }





            // Only proceed if BOTH fields are filled
            if (!usernameEmpty && !passwordEmpty)  {
                try {
                    LoginManager loginManager = new LoginManager(username.getText().toString(), password.getText().toString(),MainActivity.this);



                }catch(Exception e){
                    System.out.println(e.getMessage());
                }

            }
        });
    }
}
