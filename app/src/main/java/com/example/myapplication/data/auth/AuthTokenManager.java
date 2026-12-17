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

public class AuthTokenManager {



    //private Context context;
    //private final AuthSessionRepo authSessionRepo;
    //private AuthSession authSession;



    public AuthTokenManager() {

        //this.authSessionRepo = new AuthSessionRepo(context);
        //this.authSession=null;
    }


    public static boolean  validateSession(AuthSession authSession){

        if(authSession == null){
            return false;

        }
        if(authSession.getExpiresAt().isAfter(ZonedDateTime.now())){
            return false;

        }
        return true;


    }



    public  static AuthSession createSessionObject(User user) {
        ZonedDateTime oneHourLater = ZonedDateTime.now().plusHours(1);
        AuthSession authSession= new AuthSession();
        authSession.setExpiresAt(oneHourLater);
        authSession.setUser_id(user.getId());
        authSession.setUser_type(user.getRole());
        return authSession;






    }

}

