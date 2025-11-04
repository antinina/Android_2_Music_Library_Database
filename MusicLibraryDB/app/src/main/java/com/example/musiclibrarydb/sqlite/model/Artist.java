package com.example.musiclibrarydb.sqlite.model;

public class Artist {
    long id;
    String name;
    Genre genre;


    // constructors
    public Artist() {
    }

    public Artist(String name, Genre genre) {
        this.name = name;
        this.genre = genre;
    }

    //konstruktor full
    public Artist(long id,String name, Genre genre) {
        this.id = id;
        this.name = name;
        this.genre = genre;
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

    public Genre getGenre() {
        return genre;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
    }

    public void setGenreId(long genreId) {
        if (this.genre == null) {
            this.genre = new Genre();
        }
        this.genre.setId(genreId);
    }
    public long getGenreId() {
        if (this.genre == null) {
            this.genre = new Genre();
        }

        return genre.getId();
    }






}
