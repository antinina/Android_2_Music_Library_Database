package com.example.musiclibrarydb;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.musiclibrarydb.sqlite.helper.DatabaseHelper;
import com.example.musiclibrarydb.sqlite.model.Artist;
import com.example.musiclibrarydb.sqlite.model.Genre;
import com.example.musiclibrarydb.sqlite.model.Song;

import java.util.ArrayList;
import java.util.List;

public class ArtistsActivity extends AppCompatActivity {


    Button btnAdd;
    Button btnEdit;
    Button btnFind;
    Button btnDelete;
    Button btnBack;
    String username;
    DatabaseHelper databaseHelper;
    //ArrayList <String> songID, songName, artistName, songGenre;
    ListView listViewArtists;
    ArrayList<String> artistList;
    ArrayAdapter<String> adapter;
    EditText etSearch;
    TextView tvUserName;
    Spinner spCriteria;



    //  ArrayList<Song> songs = new ArrayList<>();
    String artistName = "";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_artists);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize DatabaseHelper BEFORE using it
        databaseHelper = new DatabaseHelper(this);

        // Init UI

        etSearch = findViewById(R.id.etSearch);


        btnAdd = findViewById(R.id.btnAdd);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnFind = findViewById(R.id.btnFind);
        btnBack = findViewById(R.id.btnBack);
        //spinner
        List<String> spinnerItems = new ArrayList<>();
        spinnerItems.add("Naziv");
        spinnerItems.add("Zanr");
        spinnerItems.add("Pesma");

        // Create an ArrayAdapter using a simple spinner layout
        ArrayAdapter<String> adapterSp = new ArrayAdapter<>(
                this, // or getContext() if inside a fragment
                android.R.layout.simple_spinner_item,
                spinnerItems
        );

        adapterSp.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        //  setContentView(R.layout.activity_songs);
        spCriteria = findViewById(R.id.spCriteria);
        spCriteria.setAdapter(adapterSp);

        //List Container
        listViewArtists = findViewById(R.id.listViewArtists);
        // Initialize list
        listViewArtists.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        artistList = new ArrayList<>();
        // Create adapter with a simple built-in layout
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, artistList);
        // Attach adapter to ListView
        listViewArtists.setAdapter(adapter);



        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("username")) {
            username = intent.getStringExtra("username");
        }
        tvUserName = findViewById(R.id.user_name);
        tvUserName.setText(new String("User:" + username));

        etSearch.setEnabled(false);

        //Add new artist
        btnAdd.setOnClickListener(view -> {
            Log.d("APP", "Treba da udje u add");
            Intent intentAdd = new Intent(ArtistsActivity.this, EditorActivity.class);
            intentAdd.putExtra("add","artist");//add:what

            artistName  = ""; //reset
            artistList.clear();

            adapter.notifyDataSetChanged();
            startActivity(intentAdd);

        });
        //Edit selected artist
        btnEdit.setOnClickListener(view -> {
            Log.d("APP", "Treba da udje u add");
            if (artistName == null || artistName.isEmpty()) {
                Toast.makeText(this, "Prvo izabrati izvodjaca", Toast.LENGTH_SHORT).show();
                return;
            }
            Log.d("APP", "oznaceno " +  artistName);
            Intent intentEdit = new Intent(ArtistsActivity.this, EditorActivity.class);

            String msg = "artist:"+artistName;
            intentEdit.putExtra("edit", msg);

            artistName  = ""; //reset
            artistList.clear();
            adapter.notifyDataSetChanged();
            startActivity(intentEdit);

        });
        //Delete an artist

            btnDelete.setOnClickListener(view -> {
                Artist remArt = databaseHelper.getArtist(artistName);

                if (remArt == null) {
                    Toast.makeText(this, "Prvo izabrati izvodjaca", Toast.LENGTH_SHORT).show();
                    return;
                }

                databaseHelper.deleteArtist(remArt.getId());

                Toast.makeText(this, "Obrisan izvodjac: " + remArt.getName(), Toast.LENGTH_SHORT).show();

                // Clear UI
                artistName  = ""; //reset
                artistList.clear();

                adapter.notifyDataSetChanged();
            });




        //Search artists by a chosen criteria
        spCriteria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = parent.getItemAtPosition(position).toString();
                Toast.makeText(getApplicationContext(), "Oznacen: " + selected, Toast.LENGTH_SHORT).show();
                etSearch.setEnabled(true);

                artistList.clear();
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Optional
            }
        });

        listViewArtists.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem = artistList.get(position);  //
            //line = selectedItem;                      //
            //Artist Name  - genre
            // String songName = "";

            int dashIndex = selectedItem.indexOf(" - ");
            if (dashIndex != -1) {
                artistName = selectedItem.substring(0, dashIndex).trim();
            }
            Toast.makeText(ArtistsActivity.this, "Oznacen: " + selectedItem, Toast.LENGTH_SHORT).show();
        });



        btnFind.setOnClickListener(view -> {
            String selected = spCriteria.getSelectedItem().toString();
            String input = etSearch.getText().toString().trim();

            if (input.length() < 2) {
                Toast.makeText(this, "Potreno uneti minimum dva karaktera", Toast.LENGTH_SHORT).show();
                return;
            }


            artistList.clear();

            ArrayList<Artist> foundArtists;
            switch (selected) {
                case "Naziv":
                    foundArtists = databaseHelper.findArtists("name", input);
                    break;
                case "Pesma":
                    foundArtists = databaseHelper.findArtists("song", input);
                    break;
                case "Zanr":
                    foundArtists = databaseHelper.findArtists("genre", input);
                    break;
                default:
                    foundArtists = new ArrayList<>();
            }

            // Update list
            if (foundArtists != null && !foundArtists.isEmpty()) {
                for (Artist s : foundArtists) {


                    Genre g = databaseHelper.findGenreById(s.getGenreId());

                    String genreName = (g != null) ? g.getName() : "Unknown";

                    String displayText = s.getName() + " - " + genreName;

                    // Prevent duplicates
                    if (!artistList.contains(displayText)) {
                        artistList.add(displayText);
                    }
                }
            } else {
                Toast.makeText(this, "Nema rezultata pretrage", Toast.LENGTH_SHORT).show();
            }

            // Refresh ListView
            adapter.notifyDataSetChanged();
        });

        // Go back
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();

            }
        });

    }//onCreate
}