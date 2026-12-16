package com.example.myapplication.data.http_models;

public class User{
    private String _id;
    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private String email;
    private String contact;
    private String usertype;
    public User(String _id,String username,String password,String firstName,String lastName,String email,String contact,String usertype){
        this._id=_id;
        this.password=password;
        this.username=username;
        this.contact=contact;
        this.usertype=usertype;
        this.email=email;
        this.firstName=firstName;
        this.lastName=lastName;


    }

    public String getUsername(){
        return this.username;
    }
    public String getPassword(){
        return this.password;
    }
    public String getId(){return this._id;}
    public String getRole(){return this.usertype;}


}
