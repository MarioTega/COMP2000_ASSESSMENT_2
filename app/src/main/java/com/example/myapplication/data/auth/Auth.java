package com.example.myapplication.data.auth;

import android.util.Log;
import android.widget.TextView;

import com.example.myapplication.data.entity.AuthSession;
import com.example.myapplication.data.http_models.ApiClient;
import com.example.myapplication.data.http_models.ApiService;
import com.example.myapplication.data.http_models.User;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Auth {
    private String providedUsername;
    private String providedPassword;
    private ArrayList<User> users;
    private boolean valid;
    private TextView credentialsError;

    public void setUsers(ArrayList<User> users){
        this.users=users;

    }

    public Auth(String username, String password,TextView credentialsError) throws Exception {
        providedUsername = username;
        providedPassword = password;
        valid = false;
        this.credentialsError=credentialsError;



        ApiService api = ApiClient.getService();
        api.getUsers().enqueue(new Callback<ArrayList<User>>() {
            @Override
            public void onResponse(Call<ArrayList<User>> call, Response<ArrayList<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    setUsers(response.body());
                    validateUser();

                    Log.d(TAG, "Title: " + title);
                } else {
                    throw new Exception("HTTP Error: ",response.code())
                }
            } // <--- Added missing closing brace for onResponse

            @Override
            public void onFailure(Call<ArrayList<User>> call, Throwable throwable) {
                resultText.setText("Request failed: " + throwable.getMessage());
                Log.e(TAG, "Network error", throwable);
            }
        });
    }

    private void validateUser(){
        for(User u:this.users){
            if(u.getUsername().equals(providedUsername)){
                if(u.getPassword().equals(providedPassword)){
                    this.valid=true;
                    createSession();


                }

            }

        }
        if(!this.valid){
            credentialsError.setText("Invalid Credentials Entered");

        }


    }

    private AuthSession createSession(){

    }

}

