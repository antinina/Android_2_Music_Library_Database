package com.example.musiclibrarydb;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.musiclibrarydb.sqlite.helper.DatabaseHelper;
import com.example.musiclibrarydb.sqlite.model.*;

import java.util.ArrayList;
import java.util.List;

public class SongsActivity extends AppCompatActivity {

    Button btnAdd;
    Button btnEdit;
    Button btnFind;
    Button btnDelete;
    Button btnBack;
    String username;
    DatabaseHelper databaseHelper;

    ListView listViewSongs;
    ArrayList<String> songList;
    ArrayAdapter<String> adapter;
    EditText etSearch;
    TextView tvUserName;
    Spinner spCriteria;




    String songName = "";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_songs);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize DatabaseHelper
        databaseHelper = new DatabaseHelper(this);

        // Init UI

        etSearch = findViewById(R.id.etSearch);


        btnAdd = findViewById(R.id.btnAdd);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnFind = findViewById(R.id.btnFind);
        btnBack = findViewById(R.id.btnBack);

        // Spinner init
        List<String> spinnerItems = new ArrayList<>();
        spinnerItems.add("Naziv");
        spinnerItems.add("Zanr");
        spinnerItems.add("Izvodjac");

        // Spinner adapter
        ArrayAdapter<String> adapterSp = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                spinnerItems
        );

        adapterSp.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCriteria = findViewById(R.id.spCriteria);
        spCriteria.setAdapter(adapterSp);

        //List Container
        listViewSongs = findViewById(R.id.listViewSongs);
        // Initialize list
        listViewSongs.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        songList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, songList);

        listViewSongs.setAdapter(adapter);



        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("username")) {
            username = intent.getStringExtra("username");
        }
        tvUserName = findViewById(R.id.user_name);
        tvUserName.setText(new String("User:" + username));

        //Show on UI
        etSearch.setEnabled(false);

        // Add new song
        btnAdd.setOnClickListener(view -> {
            //Log.d("APP", "Treba da udje u add");
            Intent intentAdd = new Intent(SongsActivity.this, EditorActivity.class);
            intentAdd.putExtra("add","song");//add:what
            songName  = ""; //reset
            songList.clear();
            adapter.notifyDataSetChanged();
            startActivity(intentAdd);

        });
        // Edit selected song
        btnEdit.setOnClickListener(view -> {
           // Log.d("APP", "Treba da udje u add");
            if (songName == null || songName.isEmpty()) {
                Toast.makeText(this, "Potrebno prvo oznaciti pesmu", Toast.LENGTH_SHORT).show();
            }
            else {
                Log.d("APP", "oznaceno " + songName);
                Intent intentEdit = new Intent(SongsActivity.this, EditorActivity.class);

                String msg = "song:" + songName;
                intentEdit.putExtra("edit", msg);
                songName  = ""; //reset
                songList.clear();
                adapter.notifyDataSetChanged();
                startActivity(intentEdit);
            }
        });
        //Delete a song
        btnDelete.setOnClickListener(view -> {

            if (songName == null || songName.isEmpty()) {
                Toast.makeText(this, "Potrebno prvo oznaciti pesmu", Toast.LENGTH_SHORT).show();

            }
            else {
                Song remSong = databaseHelper.getSong(songName);
                Toast.makeText(getApplicationContext(), "Izbrisana pesma: " + remSong.getName()
                        + " : " + remSong.getId(), Toast.LENGTH_SHORT).show();
                if (remSong != null) {

                    songList.clear();
                    adapter.notifyDataSetChanged();

                    databaseHelper.deleteSong(remSong.getId());
                    songName  = ""; //reset
                    songList.clear();
                    adapter.notifyDataSetChanged();
                }
            }
        });

        //Search songs by a chosen criteria
        spCriteria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = parent.getItemAtPosition(position).toString();
                Toast.makeText(getApplicationContext(), "Selected: " + selected, Toast.LENGTH_SHORT).show();
                etSearch.setEnabled(true);

                songList.clear();
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Optional
            }
        });

        listViewSongs.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem = songList.get(position);  //

            //Format: Songname - Artist[genre]

            int dashIndex = selectedItem.indexOf(" - ");
            if (dashIndex != -1) {
                songName = selectedItem.substring(0, dashIndex).trim();
            }
            Toast.makeText(SongsActivity.this, "Oznaceno: " + selectedItem, Toast.LENGTH_SHORT).show();
        });



        btnFind.setOnClickListener(view -> {
            String selected = spCriteria.getSelectedItem().toString();
            String input = etSearch.getText().toString().trim();

            if (input.length() < 2) {
                Toast.makeText(this, "Potreno uneti minimum dva karaktera", Toast.LENGTH_SHORT).show();
                return;
            }


            songList.clear();
            // find songs from db
            ArrayList<Song> foundSongs;
            switch (selected) {
                case "Naziv":
                    foundSongs = databaseHelper.findSongs("name", input);
                    break;
                case "Izvodjac":
                    foundSongs = databaseHelper.findSongs("artist", input);
                    break;
                case "Zanr":
                    foundSongs = databaseHelper.findSongs("genre", input);
                    break;
                default:
                    foundSongs = new ArrayList<>();
            }

            // Update list
            if (foundSongs != null && !foundSongs.isEmpty()) {
                for (Song s : foundSongs) {

                    Artist a = databaseHelper.findArtistById(s.getArtistId());
                    Genre g = databaseHelper.findGenreById(s.getGenreId());

                    String artistName = (a != null) ? a.getName() : "Unknown";
                    String genreName = (g != null) ? g.getName() : "Unknown";

                    String displayText = s.getName() + " - " + artistName + " [" + genreName + "]";

                    // duplicates occured - prevent
                    if (!songList.contains(displayText)) {
                        songList.add(displayText);
                    }
                }
            } else {
                Toast.makeText(this, "Nema rezultata pretrage", Toast.LENGTH_SHORT).show();
            }

            // refresh ListView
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