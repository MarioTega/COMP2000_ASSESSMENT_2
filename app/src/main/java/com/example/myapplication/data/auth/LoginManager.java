package com.example.myapplication.data.auth;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.TextView;

import com.example.myapplication.data.entity.AuthSession;
import com.example.myapplication.data.http_models.ApiClient;
import com.example.myapplication.data.http_models.ApiService;
import com.example.myapplication.data.http_models.User;
import com.example.myapplication.data.http_models.UserArray;
import com.example.myapplication.data.repositories.AuthSessionRepo;
import com.example.myapplication.ui.BookingsActivity;
import com.example.myapplication.ui.MainActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginManager{
    private String providedUsername;
    private String providedPassword;
    private ArrayList<User> users;
    private TextView credentialsError;
    private TextView networkError;
    private Context context;
    private boolean valid;
    private void setUsers(List<User> users){

        this.users=new ArrayList<>(users);


    }
    private void createSession(User u){
        AuthTokenManager manager=new AuthTokenManager();
        AuthSession session=manager.createSessionObject(u);
        AuthSessionRepo repo= new AuthSessionRepo(this.context);
        repo.createSession(session,sessionId->{
            if(sessionId!=null){
                Intent intent = new Intent(
                        this.context,
                        BookingsActivity.class
                );

                this.context.startActivity(intent);

            }else{
                System.out.println("Error authenticating");
            }

        });



    }
    private void validateUser(){
        if(users!=null){
            for(User u:this.users){
                if(u.getUsername().equals(providedUsername)){
                    if(u.getPassword().equals(providedPassword)){
                        createSession(u);


                    }

                }

            }


        }




    }



    public LoginManager(String providedUsername,String providedPassword,Context context){
        this.providedUsername=providedUsername;
        this.providedPassword=providedPassword;
        this.context=context;
        this.users=null;

        ApiService api = ApiClient.getService();
        api.getUsers().enqueue(new Callback<UserArray>() {
            @Override
            public void onResponse(Call<UserArray> call, Response<UserArray> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<User> res=response.body().getUsersList();
                    setUsers(res);
                    System.out.println(users);
                    validateUser();


                } else {
                    String err = "An error occurred " + response.code();
                    System.out.println(err);

                }
            } // <--- Added missing closing brace for onResponse

            @Override
            public void onFailure(Call<UserArray> call, Throwable throwable) {
                String err = "Request failed: " + throwable.getMessage();
                System.out.println(err);


            }
        });



    }

}

