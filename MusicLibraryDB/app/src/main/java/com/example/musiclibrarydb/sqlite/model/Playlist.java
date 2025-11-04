package com.example.musiclibrarydb.sqlite.model;

import java.util.ArrayList;

public class Playlist {
    long id;
    String name;
    User user;

    ArrayList<Song> songs;



    // constructors
    public Playlist() {
    }

    public Playlist(String name, User user, ArrayList<Song> songs) {
        this.name = name;
        this.user = user;
        this.songs = songs;
    }

    //konstruktor full
    public Playlist(long id,String name,  User user, ArrayList<Song> songs) {
        this.id = id;
        this.name = name;
        this.user = user;
        this.songs = songs;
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ArrayList<Song> getSongs() {
        return songs;
    }

    public void setSongs(ArrayList<Song> songs) {
        this.songs = songs;
    }


    public boolean addSong(Song song){
        //boolean exist = false
        for(Song s : songs)
        {
            if(s.getName().equals(song.getName()))
                return false;
        }

        this.songs.add(song);
        return true;
    }

    //ovde mozda bude izmene
    public void removeSong(Song song){ this.songs.remove(song); }









}
