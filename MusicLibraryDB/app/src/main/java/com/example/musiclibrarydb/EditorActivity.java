package com.example.musiclibrarydb;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.musiclibrarydb.sqlite.helper.DatabaseHelper;
import com.example.musiclibrarydb.sqlite.model.*;

public class EditorActivity extends AppCompatActivity {

    // UI elements
    TextView tvUserName, tvTitle, tvArtist, tvGenre;
    EditText etName, etGenre, etArtist;
    Button btnModify;
    Button btnBack;
    // Database helper
    DatabaseHelper databaseHelper;

    //passed by previous activity
    String actionType; // "add" or "edit"
    String objectType; // "song", "artist", "genre"
    String objectName; // if editing, the identifier of the object

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_editor);

        // Initialize DatabaseHelper
        databaseHelper = new DatabaseHelper(this);

        // Initialize UI elements
        tvUserName = findViewById(R.id.user_name);
        tvTitle = findViewById(R.id.title_edit);
        tvArtist = findViewById(R.id.tvArtist);
        tvGenre = findViewById(R.id.tvGenre);
        etName = findViewById(R.id.etName);
        etGenre = findViewById(R.id.etGenre);
        etArtist = findViewById(R.id.etArtist);
        btnModify = findViewById(R.id.btnModify);
        btnBack = findViewById(R.id.btnBack);

        // Get Intent extras
        if (getIntent() != null) {
            String title = "";
            if (getIntent().hasExtra("add")) {
                actionType = "add";
                objectType = getIntent().getStringExtra("add"); // "song"
                title = "Dodaj";
            } else if (getIntent().hasExtra("edit")) {
                actionType = "edit";
                String getInfo[] = getIntent().getStringExtra("edit").split(":");
                if (getInfo.length == 2) {
                    objectType = getInfo[0];
                    objectName = getInfo[1];
                    title = "Edituj";
                    Toast.makeText(getApplicationContext(), "Primljeno od song activity "+ objectType + " " + objectName, Toast.LENGTH_SHORT).show();
                    loadData(objectType, objectName); // populate fields
                }

            }
            switch(objectType){

                case "song": title += " pesmu";
                    break;
                case "artist":
                    title += " izvodjaca";
                    etArtist.setVisibility(View.INVISIBLE);
                    tvArtist.setVisibility(View.INVISIBLE);
                    break;
                case "genre":
                    title += " zanr";
                    etArtist.setVisibility(View.INVISIBLE);
                    tvArtist.setVisibility(View.INVISIBLE);
                    etGenre.setVisibility(View.INVISIBLE);
                    tvGenre.setVisibility(View.INVISIBLE); //videcemo
                    break;
                default:Log.d("Editor", "Unknown");
            }
            tvTitle.setText(title);

        }

        // Save changes
        btnModify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveOrUpdate();
            }
        });
        // Get back to previous activity
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();

            }
        });

    }

    /*
     * Load song/artist/genre data into EditTexts for editing
     */
    private void loadData(String objectType, String objectName) {


        switch(objectType) {
          case "song":
              Song song = databaseHelper.getSong(objectName);
              //Toast.makeText(getApplicationContext(), "Pesma "+ song.getName(), Toast.LENGTH_SHORT).show();
              if (song != null) {
                  etName.setText(song.getName());
                  Genre gen = databaseHelper.findGenreById(song.getGenreId());
                  etGenre.setText(gen.getName());
                  Artist art = databaseHelper.findArtistById(song.getArtistId());
                  etArtist.setText(art.getName());

              }
          break;
          case "artist":
              Artist artist = databaseHelper.getArtist(objectName);

              if (artist != null) {
                  etName.setText(artist.getName());
                  Genre gen = databaseHelper.findGenreById(artist.getGenreId());
                  etGenre.setText(gen.getName());
              }
              break;
          case "genre":
              Genre genre = databaseHelper.getGenre(objectName);

              if (genre != null) {
                  etName.setText(genre.getName());
              }
              break;
      }

    }

    /*
     * Save new song/genre/artist or update existing
     */
    private void saveOrUpdate() {

        String name = "";
        String genreName = "";
        String artistName = "";

        switch (objectType) {
            case "song":
                name = etName.getText().toString().trim();
                genreName = etGenre.getText().toString().trim();
                artistName = etArtist.getText().toString().trim();
                handleSongSaveOrUpdate(name, genreName, artistName);
                break;

            case "artist":
                name = etName.getText().toString().trim();
                genreName = etGenre.getText().toString().trim();
                handleArtistSaveOrUpdate(name, genreName);
                break;

            case "genre":
                name = etName.getText().toString().trim();
                handleGenreSaveOrUpdate(name);
                break;

            default:
                Toast.makeText(this, "Nepoznat tip objekta!", Toast.LENGTH_SHORT).show();
                break;
        }
    }

    // Save or update song
    private void handleSongSaveOrUpdate(String name, String genreName, String artistName) {
        if (name.isEmpty() || genreName.isEmpty() || artistName.isEmpty()) {
            Toast.makeText(this, "Popunite sva polja!", Toast.LENGTH_SHORT).show();
            return;
        }

        Song existingSong = databaseHelper.getSong(name);
        Genre genre = databaseHelper.getGenre(genreName);
        Artist artist = databaseHelper.getArtist(artistName);

        if ("add".equals(actionType)) {
            if (existingSong != null) {
                Toast.makeText(this, "Vec postoji pesma sa tim podacima!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (genre == null) {
                genre = new Genre();
                genre.setName(genreName);
                databaseHelper.createGenre(genre);
            }

            if (artist == null) {
                artist = new Artist();
                artist.setName(artistName);
                artist.setGenre(genre);
                databaseHelper.createArtist(artist);
            }

            Song newSong = new Song();
            newSong.setName(name);
            newSong.setGenre(genre);
            newSong.setArtist(artist);
            databaseHelper.createSong(newSong);

            Toast.makeText(this, "Dodata pesma!", Toast.LENGTH_SHORT).show();
        }
        else if ("edit".equals(actionType)) {
            Song songToEdit = databaseHelper.getSong(objectName);
            if (songToEdit == null) {
                Toast.makeText(this, "Pesma ne postoji u bazi!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (genre == null) {
                genre = new Genre();
                genre.setName(genreName);
                long id = databaseHelper.createGenre(genre);
                genre.setId(id);
            }

            if (artist == null) {
                artist = new Artist();
                artist.setName(artistName);
                artist.setGenre(genre);
                long id = databaseHelper.createArtist(artist);
                artist.setId(id);
            }

            songToEdit.setName(name);
            songToEdit.setGenre(genre);
            songToEdit.setArtist(artist);
            databaseHelper.updateSong(songToEdit);
            Toast.makeText(this, "Pesma uspesno azurirana!", Toast.LENGTH_SHORT).show();
        }
    }

    // Save or update artist
    private void handleArtistSaveOrUpdate(String name, String genreName) {
        if (name.isEmpty() || genreName.isEmpty()) {
            Toast.makeText(this, "Unesite ime i zanr!", Toast.LENGTH_SHORT).show();
            return;
        }

        Artist existingArtist = databaseHelper.getArtist(name);
        Genre genre = databaseHelper.getGenre(genreName);

        if (genre == null) {
            genre = new Genre();
            genre.setName(genreName);
            long id = databaseHelper.createGenre(genre);
            genre.setId(id);
        }

        if ("add".equals(actionType)) {
            if (existingArtist != null) {
                Toast.makeText(this, "Vec postoji izvodjac sa tim imenom!", Toast.LENGTH_SHORT).show();
                return;
            }

            Artist newArtist = new Artist();
            newArtist.setName(name);
            newArtist.setGenre(genre);
            databaseHelper.createArtist(newArtist);
            Toast.makeText(this, "Izvodjac dodat!", Toast.LENGTH_SHORT).show();
        }
        else if ("edit".equals(actionType)) {
            Artist artistToEdit = databaseHelper.getArtist(objectName);
            if (artistToEdit == null) {
                Toast.makeText(this, "Izvodjac ne postoji!", Toast.LENGTH_SHORT).show();
                return;
            }
            artistToEdit.setName(name);
            artistToEdit.setGenre(genre);
            databaseHelper.updateArtist(artistToEdit);
            Toast.makeText(this, "Izvodjac azuriran!", Toast.LENGTH_SHORT).show();
        }
    }

    // Save or update genre
    private void handleGenreSaveOrUpdate(String name) {
        if (name.isEmpty()) {
            Toast.makeText(this, "Unesite naziv zanra!", Toast.LENGTH_SHORT).show();
            return;
        }

        Genre existingGenre = databaseHelper.getGenre(name);

        if ("add".equals(actionType)) {
            if (existingGenre != null) {
                Toast.makeText(this, "Vec postoji zanr sa tim imenom!", Toast.LENGTH_SHORT).show();
                return;
            }
            Genre newGenre = new Genre();
            newGenre.setName(name);
            databaseHelper.createGenre(newGenre);
            Toast.makeText(this, "Zanr dodat!", Toast.LENGTH_SHORT).show();
        }
        else if ("edit".equals(actionType)) {
            Genre genreToEdit = databaseHelper.getGenre(objectName);
            if (genreToEdit == null) {
                Toast.makeText(this, "Zanr ne postoji!", Toast.LENGTH_SHORT).show();
                return;
            }
            genreToEdit.setName(name);
            databaseHelper.updateGenre(genreToEdit);
            Toast.makeText(this, "Zanr azuriran!", Toast.LENGTH_SHORT).show();
        }
    }




}