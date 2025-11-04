package com.example.musiclibrarydb.sqlite.model;

public class Genre {

    long id;
    String name;



    // constructors
    public Genre() {
    }

    public Genre(String name) {
        this.name = name;

    }

    //konstruktor full
    public Genre(long id,String name) {
        this.id = id;
        this.name = name;

    }

    // setters and getters
    public void setId(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

}
