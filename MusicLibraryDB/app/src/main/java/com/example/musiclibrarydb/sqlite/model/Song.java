package com.example.musiclibrarydb.sqlite.model;

public class Song {
    long id;
    String name;
    Genre genre;

    Artist artist;




    // constructors
    public Song() {
    }

    public Song(String name, Genre genre, Artist artist) {
        this.name = name;
        this.genre = genre;
        this.artist = artist;
    }

    //konstruktor full
    public Song(long id,String name, Genre genre, Artist artist) {
        this.id = id;
        this.name = name;
        this.genre = genre;
        this.artist = artist;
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

    public Artist getArtist() {
        return artist;
    }

    public void setArtist(Artist artist) {
        this.artist = artist;
    }

    public void setGenreId(long id) {
        if (this.genre == null) {
            this.genre = new Genre();
        }
        this.genre.setId(id);
    }

    public long getGenreId() { return this.genre.getId(); }
    public void setArtistId(long id) {
        if (this.artist == null) {
            this.artist = new Artist();
        }
        this.artist.setId(id);
    }

    public long getArtistId() { return this.artist.getId(); }






}
