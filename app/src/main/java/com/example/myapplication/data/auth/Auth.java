package com.example.myapplication.data.auth;

import android.content.Context;
import android.util.Log;
import android.widget.TextView;

import com.example.myapplication.data.entity.AuthSession;
import com.example.myapplication.data.http_models.ApiClient;
import com.example.myapplication.data.http_models.ApiService;
import com.example.myapplication.data.http_models.User;
import com.example.myapplication.data.repositories.AuthSessionRepo;

import java.time.ZonedDateTime;
import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Auth {



    private Context context;
    private final AuthSessionRepo authSessionRepo;
    private AuthSession authSession;



    public Auth(Context context) {
        this.context = context;
        this.authSessionRepo = new AuthSessionRepo(context);
    }

    private class Login{
        private String providedUsername;
        private String providedPassword;
        private ArrayList<User> users;
        private TextView credentialsError;
        private TextView networkError;
        private boolean valid;
        private void setUsers(ArrayList<User> users){
            this.users=users;


        }
        private void validateUser(){
            for(User u:this.users){
                if(u.getUsername().equals(providedUsername)){
                    if(u.getPassword().equals(providedPassword)){
                        this.valid=true;
                        createSession(u);


                    }

                }

            }
            if(!this.valid){
                credentialsError.setText("Invalid Credentials Entered");

            }


        }


        private Login(String providedUsername,String providedPassword, TextView credentialsError,TextView networkError){
            this.providedUsername=providedUsername;
            this.providedPassword=providedPassword;
            this.networkError=networkError;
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
                        String err = "An error occurred " + response.code();
                        credentialsError.setText(err);
                    }
                } // <--- Added missing closing brace for onResponse

                @Override
                public void onFailure(Call<ArrayList<User>> call, Throwable throwable) {
                    String err = "Request failed: " + throwable.getMessage();
                    networkError.setText(err);
                    Log.e(TAG, "Network error", throwable);
                }
            });


        }

    }

    private boolean validateSession(){
        String sessionId=context.sessionId;
        if(!sessionId){
            return false;

        }

        this.authSessionRepo.getSessionById(sessionId,authSession1 -> this.authSession=authSession1);
        if(this.authSession.getExpiry().isAfter(ZonedDateTime.now())){
            return false;

        }
        return true;
    }



    private boolean createSession(User user){
        ZonedDateTime oneHourLater = ZonedDateTime.now().plusHours(1);
        AuthSession authSession= new AuthSession(user.getId(),oneHourLater,user.getRole());
        this.authSessionRepo.createSession(authSession, sessionId->this.context.sessionId=sessionId);
        return true;



    }

}

