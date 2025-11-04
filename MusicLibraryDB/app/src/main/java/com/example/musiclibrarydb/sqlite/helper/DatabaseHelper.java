package com.example.musiclibrarydb.sqlite.helper;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import java.util.ArrayList;

import com.example.musiclibrarydb.sqlite.model.User;
import com.example.musiclibrarydb.sqlite.model.Artist;
import com.example.musiclibrarydb.sqlite.model.Genre;
import com.example.musiclibrarydb.sqlite.model.Song;
import com.example.musiclibrarydb.sqlite.model.Playlist;

public class DatabaseHelper extends SQLiteOpenHelper {
    SQLiteDatabase db;

    // Logcat tag
    private static final String LOG = "DatabaseHelper";

    // Database Version
    private static final int DATABASE_VERSION = 1;

    // Database Name
    private static final String DATABASE_NAME = "MusicLibraryDB";
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        db = getWritableDatabase();
    }

    // Table Names
    private static final String TABLE_USERS = "users";
    private static final String TABLE_ARTISTS = "artists";
    private static final String TABLE_GENRES = "genres";
    private static final String TABLE_SONGS = "songs";
    private static final String TABLE_PLAYLISTS = "playlists";

    private static final String TABLE_SONGS_IN_PLAYLIST = "songs_in_playlist";

    // Common column names
    private static final String KEY_ID = "id";
    private static final String KEY_NAME = "name";
    //in ARTISTS && SONGS
    private static final String KEY_GENRE_ID = "genre_id";

    // USERS Table - column names
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";

    // SONGS Table - column names
    private static final String KEY_ARTIST_ID = "artist_id";

    // PLAYLISTS Table - column names
    private static final String KEY_USER_ID = "user_id";

    //SONGS_IN_PLAYLIST Table - column names
    private static final String KEY_SONG_ID = "song_id";
    private static final String KEY_PLAYLIST_ID = "playlist_id";

    // Table Create Statements
    // Users table create statement
    private static final String CREATE_TABLE_USERS = "CREATE TABLE IF NOT EXISTS "
            + TABLE_USERS + "(" + KEY_ID + " INTEGER PRIMARY KEY," + KEY_USERNAME
            + " TEXT," + KEY_PASSWORD + " TEXT" + ")";

    // Artists table create statement
    private static final String CREATE_TABLE_ARTISTS = "CREATE TABLE IF NOT EXISTS " + TABLE_ARTISTS
            + "(" + KEY_ID + " INTEGER PRIMARY KEY," + KEY_NAME + " TEXT,"
            + KEY_GENRE_ID + " INTEGER" + ")";
    // Genres table create statement
        private static final String CREATE_TABLE_GENRES = "CREATE TABLE IF NOT EXISTS "
            + TABLE_GENRES + "(" + KEY_ID + " INTEGER PRIMARY KEY," + KEY_NAME
            + " TEXT" + ")";

    // Songs table create statement
    private static final String CREATE_TABLE_SONGS = "CREATE TABLE IF NOT EXISTS "
            + TABLE_SONGS + "(" + KEY_ID + " INTEGER PRIMARY KEY,"
            + KEY_NAME + " TEXT," + KEY_GENRE_ID + " INTEGER,"
            + KEY_ARTIST_ID + " INTEGER" + ")";

    // pLAYLIST table create statement
    private static final String CREATE_TABLE_PLAYLISTS = "CREATE TABLE IF NOT EXISTS "
            + TABLE_PLAYLISTS + "(" + KEY_ID + " INTEGER PRIMARY KEY,"
            + KEY_NAME + " TEXT," + KEY_USER_ID + " INTEGER"
            + ")";

    // Songs_On_playlist table create statement
    private static final String CREATE_TABLE_SONGS_IN_PLAYLIST = "CREATE TABLE IF NOT EXISTS "
            + TABLE_SONGS_IN_PLAYLIST + "(" + KEY_ID + " INTEGER PRIMARY KEY,"
            + KEY_SONG_ID + " INTEGER,"
            + KEY_PLAYLIST_ID + " INTEGER" + ")";

    //--------------------------------------------------------------------->

    @Override
    public void onCreate(SQLiteDatabase db) {
        // creating required tables
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_ARTISTS);
        db.execSQL(CREATE_TABLE_GENRES);
        db.execSQL(CREATE_TABLE_SONGS);
        db.execSQL(CREATE_TABLE_PLAYLISTS);
        db.execSQL(CREATE_TABLE_SONGS_IN_PLAYLIST);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // on upgrade drop older tables
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ARTISTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GENRES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SONGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PLAYLISTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SONGS_IN_PLAYLIST);

        // create new tables
        onCreate(db);
    }

    //This to be used when needed to create tables from scratch (maybe after tables are deleted)
    public void createTables() {
        if (db == null)
            db = getWritableDatabase();

        // creating required tables
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_ARTISTS);
        db.execSQL(CREATE_TABLE_GENRES);
        db.execSQL(CREATE_TABLE_SONGS);
        db.execSQL(CREATE_TABLE_PLAYLISTS);
        db.execSQL(CREATE_TABLE_SONGS_IN_PLAYLIST);
    }

    //Delete all tables
    public void dropTables(){
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ARTISTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GENRES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SONGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PLAYLISTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SONGS_IN_PLAYLIST);
    }

    //<-------------> USER <--------------->
    /*
     * Creating an user
     */
    public long createUser(User user) {

        ContentValues values = new ContentValues();
        values.put(KEY_USERNAME, user.getUsername());
        values.put(KEY_PASSWORD, user.getPassword());

        // insert row
        long user_id = db.insert(TABLE_USERS, null, values);
        user.setId(user_id);

        return user_id;
    }
    /*
    * Check user exists in  database
    * */
    public Boolean checkUser(String username, String password) {


        String selectQuery = "SELECT * FROM " + TABLE_USERS +
                " WHERE " + KEY_USERNAME + " = ? AND " + KEY_PASSWORD + " = ?";

        Cursor c = db.rawQuery(selectQuery, new String[]{username, password});
        boolean exists = c.moveToFirst();

        c.close();
        return exists;
    }
    /*
    * Find user by username
    * */
    @SuppressLint("Range")
    public User getUser(String name) {
        String selectQuery = "SELECT * FROM " + TABLE_USERS + " WHERE " + KEY_USERNAME + " = ?";
        Cursor c = db.rawQuery(selectQuery, new String[]{name});

        if (c != null) {
            if (c.moveToFirst()) {
                User user = new User();
                user.setId(c.getLong(c.getColumnIndex(KEY_ID)));
                user.setUsername(c.getString(c.getColumnIndex(KEY_USERNAME)));
                user.setPassword(c.getString(c.getColumnIndex(KEY_PASSWORD))); // correct assignment
                c.close();
                return user;
            }
            c.close();
        }
        return null;
    }

    //<-------------> ARTIST <--------------->

    /*
     * Creating an artist
     */
    public long createArtist(Artist artist) {

        ContentValues values = new ContentValues();
        values.put(KEY_NAME, artist.getName());//kljuc mora da se slaze sa nazivom kolone
        values.put(KEY_GENRE_ID, artist.getGenre().getId());

        long artist_id = db.insert(TABLE_ARTISTS, null, values);
        artist.setId(artist_id);

        return artist_id;
    }

    /*
    * Finds artist by id
    * */
    @SuppressLint("Range")
    public Artist findArtistById(long artistId) {
        Artist artist = null;

        String selectQuery = "SELECT * FROM " + TABLE_ARTISTS + " WHERE " + KEY_ID + " = ?";
        Cursor c = db.rawQuery(selectQuery, new String[]{String.valueOf(artistId)});

        if (c != null) {
            if (c.moveToFirst()) {
                artist = new Artist();
                artist.setId(c.getLong(c.getColumnIndex(KEY_ID)));
                artist.setName(c.getString(c.getColumnIndex(KEY_NAME)));
                artist.setGenreId(c.getLong(c.getColumnIndex(KEY_GENRE_ID)));

            }
            c.close();
        }

        return artist;
    }

    /*
     * get single artist by their name
     *
     */
    @SuppressLint("Range")
    public Artist getArtist(String name) {
        String selectQuery = "SELECT * FROM " + TABLE_ARTISTS + " WHERE " + KEY_NAME + " = ?";
        Cursor c = db.rawQuery(selectQuery, new String[]{name});

        if (c != null) {
            if (c.moveToFirst()) {
                Artist art = new Artist();
                art.setId(c.getLong(c.getColumnIndex(KEY_ID)));
                art.setName(c.getString(c.getColumnIndex(KEY_NAME)));
                art.setGenreId(c.getLong(c.getColumnIndex(KEY_GENRE_ID)));
                c.close();
                return art;
            }
            c.close();
        }
        return null;
    }


    /*
     * Updating an Artist using data in an object artist
     */
    public int updateArtist(Artist artist) {

        ContentValues values = new ContentValues();
        values.put(KEY_NAME, artist.getName());
        values.put(KEY_GENRE_ID, artist.getGenre().getId());

        return db.update(TABLE_ARTISTS, values, KEY_ID + " = ?",
                new String[] { String.valueOf(artist.getId()) });
    }


    /*
     * Returns all artists from db depending on passed criteria
     *
     */
    @SuppressLint("Range")
    public ArrayList<Artist> findArtists(String criteria, String inputData) {
        ArrayList<Artist> artists = new ArrayList<>();

        if (inputData.length() < 2) return artists; // minimum 2 letters

        String selectQuery ;
        String inputPattern = inputData + "%"; // matches prefix only

        switch (criteria) {
            case "name":
                selectQuery = "SELECT * FROM " + TABLE_ARTISTS + " WHERE " + KEY_NAME + " LIKE ?";
                break;
            case "song":
                selectQuery = "SELECT s.* FROM " + TABLE_ARTISTS + " s, " + TABLE_SONGS + " a " +
                        "WHERE s." + KEY_ID + " = a." + KEY_ARTIST_ID + " AND a." + KEY_NAME + " LIKE ?";
                break;
            case "genre":
                selectQuery = "SELECT s.* FROM " + TABLE_ARTISTS + " s, " + TABLE_GENRES + " g " +
                        "WHERE s." + KEY_GENRE_ID + " = g." + KEY_ID + " AND g." + KEY_NAME + " LIKE ?";
                break;
            default:
                return artists;
        }

        Cursor c = db.rawQuery(selectQuery, new String[]{inputPattern.toUpperCase()});
        if (c != null && c.moveToFirst()) {
            do {
                Artist a = new Artist();
                a.setId(c.getLong(c.getColumnIndex(KEY_ID)));
                a.setName(c.getString(c.getColumnIndex(KEY_NAME)));

                long genreId = c.getLong(c.getColumnIndex(KEY_GENRE_ID));
                Genre g = findGenreById(genreId);
                a.setGenre(g);

                artists.add(a);

            } while (c.moveToNext());
            c.close();
        }

        return artists;
    }


    /*
     * Deleting an Artist and all their songs
     */
    @SuppressLint("Range")
    public void deleteArtist(long artist_id) {
        // Find all songs by this artist
        String selectSongs = "SELECT " + KEY_ID + " FROM " + TABLE_SONGS + " WHERE " + KEY_ARTIST_ID + " = ?";
        Cursor cSongs = db.rawQuery(selectSongs, new String[]{String.valueOf(artist_id)});
        if (cSongs != null) {
            while (cSongs.moveToNext()) {
                long songId = cSongs.getLong(cSongs.getColumnIndex(KEY_ID));

                //  Delete song from playlists
                db.delete(TABLE_SONGS_IN_PLAYLIST, KEY_SONG_ID + " = ?", new String[]{String.valueOf(songId)});

                // Delete song
                db.delete(TABLE_SONGS, KEY_ID + " = ?", new String[]{String.valueOf(songId)});
            }
            cSongs.close();
        }

        // Delete the artist
        db.delete(TABLE_ARTISTS, KEY_ID + " = ?", new String[]{String.valueOf(artist_id)});

        Log.d(LOG, "Artist and their songs removed from playlists and deleted.");
    }



    //<-------------> GENRE <--------------->
    /*
     * Creating genre
     */
    public long createGenre(Genre genre) {
        ContentValues values = new ContentValues();
        values.put(KEY_NAME, genre.getName());  // REQUIRED
        long genre_id = db.insert(TABLE_GENRES, null, values);
        genre.setId(genre_id);
        return genre_id;
    }

    /*
     * Returns genre by passed id
     *
     */
    @SuppressLint("Range")
    public Genre findGenreById(long genreId) {
        Genre genre = null;

        // Query the SONGS table
        String selectQuery = "SELECT * FROM " + TABLE_GENRES + " WHERE " + KEY_ID + " = ?";
        Cursor c = db.rawQuery(selectQuery, new String[]{String.valueOf(genreId)});

        if (c != null) {
            if (c.moveToFirst()) {
                genre = new Genre();
                genre.setId(c.getLong(c.getColumnIndex(KEY_ID)));
                genre.setName(c.getString(c.getColumnIndex(KEY_NAME)));


            }
            c.close();
        }

        return genre;
    }
    /*
     * get single genre like
     *
     */
    @SuppressLint("Range")
    public Genre getGenre(String name) {
        String selectQuery = "SELECT * FROM " + TABLE_GENRES + " WHERE " + KEY_NAME + " = ?";
        Cursor c = db.rawQuery(selectQuery, new String[]{name});

        if (c != null) {
            if (c.moveToFirst()) {
                Genre gen = new Genre();
                gen.setId(c.getLong(c.getColumnIndex(KEY_ID)));
                gen.setName(c.getString(c.getColumnIndex(KEY_NAME)));

                c.close();
                return gen;
            }
            c.close();
        }
        return null;
    }

    /*
     * Returns all genres from db depending on passed criteria
     *
     */

    @SuppressLint("Range")
    public Genre findGenre(String criteria, String inputData) {

        Genre genre = new Genre();

        if (inputData.length() < 2) return genre;// enforce minimum 2 letters

        String selectQuery;
        String inputPattern = inputData + "%"; // matches prefix only

        switch (criteria) {
            case "name":
                selectQuery = "SELECT * FROM " + TABLE_GENRES + " WHERE " + KEY_NAME + " LIKE ?";
                break;
            case "artist":
                selectQuery = "SELECT s.* FROM " + TABLE_GENRES + " s, " + TABLE_ARTISTS + " a " +
                        "WHERE a." + KEY_GENRE_ID + " = s." + KEY_ID + " AND a." + KEY_NAME + " LIKE ?";
                break;
            case "song":
                selectQuery = "SELECT s.* FROM " + TABLE_GENRES + " s, " + TABLE_SONGS + " g " +
                        "WHERE s." + KEY_ID + " = g." + KEY_GENRE_ID + " AND g." + KEY_NAME + " LIKE ?";
                break;
            default:
                return genre;
        }

        Cursor c = db.rawQuery(selectQuery, new String[]{inputPattern.toUpperCase()});
        if (c != null && c.moveToFirst()) {

                genre.setId(c.getLong(c.getColumnIndex(KEY_ID)));
                genre.setName(c.getString(c.getColumnIndex(KEY_NAME)));

            c.close();
        }

        return genre;
    }

    /*
     * Updating Genre using data in an object genre
     */
    public int updateGenre(Genre genre) {

        ContentValues values = new ContentValues();
        values.put(KEY_NAME, genre.getName());

        return db.update(TABLE_GENRES, values, KEY_ID + " = ?",
                new String[] { String.valueOf(genre.getId()) });
    }

    /*
     * Deleting an Genre using genre id
     */
    @SuppressLint("Range")
    public void deleteGenre(long genre_id) {
        // delete all songs of this genre
        String selectSongs = "SELECT " + KEY_ID + " FROM " + TABLE_SONGS + " WHERE " + KEY_GENRE_ID + " = ?";
        Cursor cSongs = db.rawQuery(selectSongs, new String[]{String.valueOf(genre_id)});
        if (cSongs != null) {
            while (cSongs.moveToNext()) {
                long songId = cSongs.getLong(cSongs.getColumnIndex(KEY_ID));
                deleteSong(songId);//removes from playlist - songs_in_playlist table
            }
            cSongs.close();
        }

        // delete all artists of this genre
        String selectArtists = "SELECT " + KEY_ID + " FROM " + TABLE_ARTISTS + " WHERE " + KEY_GENRE_ID + " = ?";
        Cursor cArtists = db.rawQuery(selectArtists, new String[]{String.valueOf(genre_id)});
        if (cArtists != null) {
            while (cArtists.moveToNext()) {
                long artistId = cArtists.getLong(cArtists.getColumnIndex(KEY_ID));
                deleteArtist(artistId);
            }
            cArtists.close();
        }

        // delete the genre
        db.delete(TABLE_GENRES, KEY_ID + " = ?", new String[]{String.valueOf(genre_id)});

        Log.d(LOG, "Genre and related artists/songs deleted");
    }



    //<-------------> SONG <--------------->
    /*
     * Creating a song
     */
    public long createSong(Song song) {

        ContentValues values = new ContentValues();
        values.put(KEY_NAME, song.getName());
        values.put(KEY_GENRE_ID, song.getGenre().getId());
        values.put(KEY_ARTIST_ID, song.getArtist().getId());
        // insert row
        long song_id = db.insert(TABLE_SONGS, null, values);
        song.setId(song_id);

        return song_id;
    }

    @SuppressLint("Range")
    public Song findSongById(long songId) {
        Song song = null;

        // Query the TABLE_SONGS
        String selectQuery = "SELECT * FROM " + TABLE_SONGS + " WHERE " + KEY_ID + " = ?";
        Cursor c = db.rawQuery(selectQuery, new String[]{String.valueOf(songId)});

        if (c != null) {
            if (c.moveToFirst()) {
                song = new Song();
                song.setId(c.getLong(c.getColumnIndex(KEY_ID)));
                song.setName(c.getString(c.getColumnIndex(KEY_NAME)));
                song.setGenreId(c.getLong(c.getColumnIndex(KEY_GENRE_ID)));
                song.setArtistId(c.getLong(c.getColumnIndex(KEY_ARTIST_ID)));
            }
            c.close();
        }

        return song;
    }
    /*
     * get single song like
     *
     */
    @SuppressLint("Range")
    public Song getSong(String name) {
        String selectQuery = "SELECT * FROM " + TABLE_SONGS + " WHERE " + KEY_NAME + " = ?";
        Cursor c = db.rawQuery(selectQuery, new String[]{name});

        if (c != null) {
            if (c.moveToFirst()) {
                Song sng = new Song();
                sng.setId(c.getLong(c.getColumnIndex(KEY_ID)));
                sng.setName((c.getString(c.getColumnIndex(KEY_NAME))));
                sng.setGenreId(c.getLong(c.getColumnIndex(KEY_GENRE_ID)));
                sng.setArtistId(c.getLong(c.getColumnIndex(KEY_ARTIST_ID)));
                c.close();
                return sng;
            }
            c.close();
        }
        return null;
    }

    /*
     * Returns all songs from db
     */
    @SuppressLint("Range")
    public ArrayList<Song> getAllSongs() {
        ArrayList<Song> songs = new ArrayList<Song>();
        String selectQuery = "SELECT  * FROM " + TABLE_SONGS;

        Log.e(LOG, selectQuery);

        Cursor c = db.rawQuery(selectQuery, null);


        if (c.moveToFirst()) {
            do {
                Song a = new Song();
                a.setId(c.getLong((c.getColumnIndex(KEY_ID))));
                a.setName((c.getString(c.getColumnIndex(KEY_NAME))));
                a.setGenreId(c.getLong(c.getColumnIndex(KEY_GENRE_ID)));
                a.setArtistId(c.getLong(c.getColumnIndex(KEY_ARTIST_ID)));

                songs.add(a);
            } while (c.moveToNext());
        }

        return songs;
    }

    /*
     * Returns all songs from db depending on passed criteria
     *
     */
    @SuppressLint("Range")
    public ArrayList<Song> findSongs(String criteria, String inputData) {
        ArrayList<Song> songs = new ArrayList<>();

        if (inputData.length() < 2) return songs; //minimum 2 letters

        String selectQuery ;
        String inputPattern = inputData + "%"; // matches prefix only

        switch (criteria) {
            case "name":
                selectQuery = "SELECT * FROM " + TABLE_SONGS + " WHERE " + KEY_NAME + " LIKE ?";
                break;
            case "artist":
                selectQuery = "SELECT s.* FROM " + TABLE_SONGS + " s, " + TABLE_ARTISTS + " a " +
                        "WHERE s." + KEY_ARTIST_ID + " = a." + KEY_ID + " AND a." + KEY_NAME + " LIKE ?";
                break;
            case "genre":
                selectQuery = "SELECT s.* FROM " + TABLE_SONGS + " s, " + TABLE_GENRES + " g " +
                        "WHERE s." + KEY_GENRE_ID + " = g." + KEY_ID + " AND g." + KEY_NAME + " LIKE ?";
                break;
            default:
                return songs;
        }

        Cursor c = db.rawQuery(selectQuery, new String[]{inputPattern.toUpperCase()});
        if (c != null && c.moveToFirst()) {
            do {
                Song s = new Song();
                s.setId(c.getLong(c.getColumnIndex(KEY_ID)));
                s.setName(c.getString(c.getColumnIndex(KEY_NAME)));

                // set genre
                long genreId = c.getLong(c.getColumnIndex(KEY_GENRE_ID));
                Genre g = findGenreById(genreId);
                s.setGenre(g);

                // set artist
                long artistId = c.getLong(c.getColumnIndex(KEY_ARTIST_ID));
                Artist a = findArtistById(artistId);
                s.setArtist(a);
                songs.add(s);

            } while (c.moveToNext());
            c.close();
        }

        return songs;
    }



    /*
     * Updating a Song using data in an object song
     */
    public int updateSong(Song song) {

        ContentValues values = new ContentValues();
        values.put(KEY_NAME, song.getName());
        values.put(KEY_GENRE_ID, song.getGenre().getId());
        values.put(KEY_ARTIST_ID, song.getArtist().getId());

        return db.update(TABLE_SONGS, values, KEY_ID + " = ?",
                new String[] { String.valueOf(song.getId()) });
    }

    /*
     * Deleting a song using id
     */
    public void deleteSong(long song_id) {
        //Remove the song from all playlists
        db.delete(TABLE_SONGS_IN_PLAYLIST, KEY_SONG_ID + " = ?",
                new String[]{String.valueOf(song_id)});

        // Remove song itself
        db.delete(TABLE_SONGS, KEY_ID + " = ?",
                new String[]{String.valueOf(song_id)});

        Log.d(LOG, "Song and songs from playlists deleted");
    }


    //<-------------> PLAYLIST <--------------->
    /*
     * Creating a playlist
     */
    public void createPlaylist(Playlist playlist) {
        Log.d("playlist_create", "createPlaylist() CALLED for: " + playlist.getName());

        ContentValues values = new ContentValues();
        values.put(KEY_NAME, playlist.getName());
        values.put(KEY_USER_ID, playlist.getUser().getId());


        long playlist_id = db.insert(TABLE_PLAYLISTS, null, values);
        playlist.setId(playlist_id);

        // make a row in juction table - songs_in_playlist
        ArrayList<Song> songs = playlist.getSongs();

        if (songs != null && !songs.isEmpty()) {
            for (Song s : songs) {
                ContentValues val = new ContentValues();
                val.put(KEY_PLAYLIST_ID, playlist_id);
                val.put(KEY_SONG_ID, s.getId());
                Log.d(LOG, "Inserting into songs_in_playlist: " + playlist_id + " <-> " + s.getId());
                db.insert(TABLE_SONGS_IN_PLAYLIST, null, val);
            }
        }
        else
            Log.d(LOG, "No songs in playlist");
        // return playlist_id;
    }
    /*
     * get single playlist (passes playlist name and username of owner of the playlist)
     */
    @SuppressLint("Range")
    public Playlist getPlaylist(String playlistName, String username) {
        Playlist playlist = null;

        // get user
        User user = getUser(username);
        if (user == null) return null;

        // find a playlist with name = playlistName from user username
        // (There can be playlist with same name but from different users)

        String selectPlaylist = "SELECT * FROM " + TABLE_PLAYLISTS +
                " WHERE " + KEY_NAME + " = ? AND " + KEY_USER_ID + " = ?";
        Cursor cPlaylist = db.rawQuery(selectPlaylist, new String[]{playlistName, String.valueOf(user.getId())});

        if (cPlaylist != null && cPlaylist.moveToFirst()) {
            playlist = new Playlist();
            playlist.setId(cPlaylist.getLong(cPlaylist.getColumnIndex(KEY_ID)));
            playlist.setName(cPlaylist.getString(cPlaylist.getColumnIndex(KEY_NAME)));
            playlist.setUser(user);
            cPlaylist.close();
        } else {
            if (cPlaylist != null) cPlaylist.close();
            return null;
        }

        // songs for playlist
        ArrayList<Song> playlistSongs = new ArrayList<>();
        String selectSongs = "SELECT s.* FROM " + TABLE_SONGS + " s " +
                "JOIN " + TABLE_SONGS_IN_PLAYLIST + " sp ON s." + KEY_ID + " = sp." + KEY_SONG_ID +
                " WHERE sp." + KEY_PLAYLIST_ID + " = ?";

        Cursor cSongs = db.rawQuery(selectSongs, new String[]{String.valueOf(playlist.getId())});

        if (cSongs != null && cSongs.moveToFirst()) {
            do {
                Song song = new Song();
                song.setId(cSongs.getLong(cSongs.getColumnIndex(KEY_ID)));
                song.setName(cSongs.getString(cSongs.getColumnIndex(KEY_NAME)));

                // set Genre
                long genreId = cSongs.getLong(cSongs.getColumnIndex(KEY_GENRE_ID));
                Genre genre = findGenreById(genreId);
                song.setGenre(genre);

                // set Artist
                long artistId = cSongs.getLong(cSongs.getColumnIndex(KEY_ARTIST_ID));
                Artist artist = findArtistById(artistId);
                song.setArtist(artist);

                playlistSongs.add(song);
            } while (cSongs.moveToNext());
            cSongs.close();
        }

        //add songs to playlist
        playlist.setSongs(playlistSongs);

        return playlist;
    }

    /*
     * Finds playlists of a user(username passes as an argument)
     * */

    @SuppressLint("Range")
    public ArrayList<Playlist> getPlaylistsByUser(String username) {
        ArrayList<Playlist> playlists = new ArrayList<>();


        User user = this.getUser(username);

        if (user != null) {
            long userId = user.getId();

            // find playlists for that user
            String selectPlaylists = "SELECT * FROM " + TABLE_PLAYLISTS + " WHERE " + KEY_USER_ID + " = ?";
            Cursor cPlaylists = db.rawQuery(selectPlaylists, new String[]{String.valueOf(userId)});

            if (cPlaylists != null && cPlaylists.moveToFirst()) {
                do {
                    Playlist playlist = new Playlist();
                    playlist.setId(cPlaylists.getLong(cPlaylists.getColumnIndex(KEY_ID)));
                    playlist.setName(cPlaylists.getString(cPlaylists.getColumnIndex(KEY_NAME)));
                    playlist.setUser(user);

                    playlists.add(playlist);
                } while (cPlaylists.moveToNext());

                cPlaylists.close();
            }


        }

        return playlists;
    }

    /*
     * Finds songs for playlist
     * */

    @SuppressLint("Range")
    public ArrayList<Song> getSongsInPlaylist(String playlistName, String username) {
        ArrayList<Song> songsPlaylist = new ArrayList<>();


            String selectSongs =
                    "SELECT s.* " +
                            "FROM " + TABLE_SONGS + " s, " +
                            TABLE_USERS + " a, " +
                            TABLE_PLAYLISTS + " p, " +
                            TABLE_SONGS_IN_PLAYLIST + " sp " +
                            "WHERE a." + KEY_USERNAME + " = ? " +
                            "AND p." + KEY_NAME + " = ? " +
                            "AND p." + KEY_USER_ID + " = a." + KEY_ID + " " +
                            "AND p." + KEY_ID + " = sp." + KEY_PLAYLIST_ID + " " +
                            "AND s." + KEY_ID + " = sp." + KEY_SONG_ID;

            Cursor cSongs = db.rawQuery(selectSongs, new String[]{username, playlistName});

            if (cSongs != null && cSongs.moveToFirst()) {
                do {
                    Song s = new Song();
                    s.setId(cSongs.getLong(cSongs.getColumnIndex(KEY_ID)));
                    s.setName(cSongs.getString(cSongs.getColumnIndex(KEY_NAME)));
                    //set genre
                    long genreId = cSongs.getLong(cSongs.getColumnIndex(KEY_GENRE_ID));
                    Genre g = findGenreById(genreId);
                    s.setGenre(g);
                    //set artist
                    long artistId = cSongs.getLong(cSongs.getColumnIndex(KEY_ARTIST_ID));
                    Artist a = findArtistById(artistId);
                    s.setArtist(a);

                    songsPlaylist.add(s);
                } while (cSongs.moveToNext());

                cSongs.close();
            }


        return songsPlaylist;
    }
    /*
    * deletes playlist both from playlists and songs_in_playlist
    * */
    public void deletePlaylist(long playlistId) {

        // delete songs linked to this playlist
        db.delete(TABLE_SONGS_IN_PLAYLIST, KEY_PLAYLIST_ID + " = ?", new String[]{String.valueOf(playlistId)});
        // delete the playlist itself
        db.delete(TABLE_PLAYLISTS, KEY_ID + " = ?", new String[]{String.valueOf(playlistId)});
    }
    /*
    * update playlist name
    * */
    public int updatePlaylist(Playlist playlist) {
        ContentValues values = new ContentValues();
        values.put(KEY_NAME, playlist.getName());
        values.put(KEY_USER_ID, playlist.getUser().getId());

        return db.update(TABLE_PLAYLISTS, values, KEY_ID + " = ?",
                new String[]{String.valueOf(playlist.getId())});
    }
    /*
    * removes a song from song_in_playlist table
    * */
    public void removeSongFromPlaylist(Song song, Playlist playlist) {
        db.delete(TABLE_SONGS_IN_PLAYLIST,
                KEY_SONG_ID + " = ? AND " + KEY_PLAYLIST_ID + " = ?",
                new String[]{String.valueOf(song.getId()), String.valueOf(playlist.getId())});
    }

    /*
    * Add song to playlist - adds to song_in_playlist table
    * */
    public void addSongToPlaylist(String songName, String playlistName, String username) {
        // find song
        Song song = getSong(songName);
        if (song == null) {
            Log.e(LOG, "Song not found: " + songName);
            return;
        }

        // find playlist
        Playlist playlist = getPlaylist(playlistName, username);
        if (playlist == null) {
            Log.e(LOG, "Playlist not found: " + playlistName);
            return;
        }

        if(playlist.addSong(song)) {//Add to songs_in_playlist table, addSong returns true if the song does not already exist
            ContentValues values = new ContentValues();
            values.put(KEY_PLAYLIST_ID, playlist.getId());
            values.put(KEY_SONG_ID, song.getId());

            long result = db.insert(TABLE_SONGS_IN_PLAYLIST, null, values);

            if (result != -1) {
                Log.d(LOG, "Song added to playlist successfully!");
            }
        }

    }

//------------------------------------------------------------------------



    // closing database
    public void closeDB() {
        if (db != null && db.isOpen())
            db.close();
    }

    //Debug
    @SuppressLint("Range")
    public void printDebug(){
        String printSmt = "";
        String selectQuery = "SELECT  * FROM " + TABLE_USERS ;

        Log.e(LOG, selectQuery);

        Cursor c = db.rawQuery(selectQuery, null);

        if (c != null && c.moveToFirst()) {

            do {

                String username = c.getString(c.getColumnIndexOrThrow(KEY_USERNAME));

                Log.d(LOG, "User: " + username);

            } while (c.moveToNext()); // move through all rows
        } else {
            Log.d(LOG, "No users found in table.");
        }

        if (c != null) {
            c.close();
        }

    }


}
