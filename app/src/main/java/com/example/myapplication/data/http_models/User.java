package com.example.myapplication.data.http_models;

public class User{
    private String id;
    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private String email;
    private String contact;
    private String userType;

    public String getUsername(){
        return this.username;
    }
    public String getPassword(){
        return this.password;
    }
    public String getId(){return this.id;}
    public String getRole(){return this.userType;}


}
