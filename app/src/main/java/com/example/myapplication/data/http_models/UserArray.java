package com.example.myapplication.data.http_models;

import java.util.ArrayList;
import java.util.List;

public class UserArray {

    private List<User> users;
    public UserArray(List<User> users){
        this.users=users;

    }
    public List<User> getUsersList(){
        return this.users;
    }
}
