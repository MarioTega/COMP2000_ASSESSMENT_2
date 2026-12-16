package com.example.myapplication.data.http_models;



import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface ApiService {
    @GET("read_all_users/{user_id}")
    Call<ArrayList<User>> getUsers();
}
