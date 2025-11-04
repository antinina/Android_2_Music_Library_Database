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
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.musiclibrarydb.sqlite.helper.DatabaseHelper;
import com.example.musiclibrarydb.sqlite.model.Artist;
import com.example.musiclibrarydb.sqlite.model.Genre;
import com.example.musiclibrarydb.sqlite.model.*;


import java.util.ArrayList;
import java.util.List;

public class PlaylistsActivity extends AppCompatActivity {



    Button btnEdit, btnRemove, btnAdd, btnNewPlaylist, btnShowSongs;

    Button btnBack, btnDelete;
    String username;
    DatabaseHelper databaseHelper;

    ListView listViewSongs;
    ArrayList<String> songList;
    ArrayAdapter<String> adapter;
    EditText etNewName, etChangeName;
    TextView tvUserName;
    Spinner spPlaylist;
    String songName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_playlists);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize DatabaseHelper
        databaseHelper = new DatabaseHelper(this);

        // Init UI
        btnShowSongs = findViewById(R.id.btnShowSongs);
        btnAdd = findViewById(R.id.btnAdd);
        btnEdit = findViewById(R.id.btnEdit);
        btnRemove = findViewById(R.id.btnRemove);
        btnNewPlaylist = findViewById(R.id.btnNewPlaylist);
        btnBack = findViewById(R.id.btnBack);
        btnDelete = findViewById(R.id.btnDelete);

        etNewName = findViewById(R.id.etNewName);
        etChangeName = findViewById(R.id.etChangeName);

        // get username from previous ativity

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("username")) {
            username = intent.getStringExtra("username");
        }
        tvUserName = findViewById(R.id.user_name);
        tvUserName.setText(new String("User:" + username));

        //spinner
        //Find playlist names for logged user and show them in spinner
        List<String> spinnerItems = new ArrayList<>();
        // Create an ArrayAdapter using a simple spinner layout
        ArrayAdapter<String> adapterSp = new ArrayAdapter<>(
                this, // or getContext() if inside a fragment
                android.R.layout.simple_spinner_item,
                spinnerItems
        );

        adapterSp.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPlaylist = findViewById(R.id.spPlaylist);
        spPlaylist.setAdapter(adapterSp);

        //add items in spinner
        ArrayList<Playlist> playlist = new ArrayList<>();
        playlist = databaseHelper.getPlaylistsByUser(username);
        if(playlist != null && !playlist.isEmpty()) {
            for(Playlist p : playlist) {
                if (p.getName() != null && !p.getName().trim().isEmpty())
                    spinnerItems.add(p.getName());
            }
            adapterSp.notifyDataSetChanged();
        }
        else
        {
            Toast.makeText(getApplicationContext(),"Korisnik jos uvek nije dodao nijednu plejlistu", Toast.LENGTH_SHORT).show();
        }
        //------------------>
        //List View - contains the list of all songs in a playlist
        listViewSongs = findViewById(R.id.listViewSongs);
        // Initialize list
        listViewSongs.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        songList = new ArrayList<>();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, songList);
        listViewSongs.setAdapter(adapter);

        btnEdit.setEnabled(false);

        // Show all songs in a selected playlist
        btnShowSongs.setOnClickListener(view -> {
            //ToDo:Show songs
            //Log.d("playlist", "Usao u plejliste");

            Object selectedObj = spPlaylist.getSelectedItem();
            if (selectedObj == null) {
                Toast.makeText(getApplicationContext(), "Nista nije selektovano", Toast.LENGTH_SHORT).show();
                return;
            }

            String selectedPlaylist = selectedObj.toString();
            Log.d("playlist", "Oznaceno: " + selectedPlaylist);
            ArrayList<Song> foundSongs = new ArrayList<>();
            Log.d("playlist", "Selektovano " + selectedPlaylist);

            if(selectedPlaylist!= null && !selectedPlaylist.isEmpty())
            {
                foundSongs = databaseHelper.getSongsInPlaylist(selectedPlaylist, username);
                Log.d("playlist", "foundSongs size = " + foundSongs.size());

                if(foundSongs != null){
                    Log.d("playlist", "Nije null " + selectedPlaylist);

                        for (Song s : foundSongs) {
                            Log.d("playlist", "ovo dobije " + s.getName());

                            Artist a = databaseHelper.findArtistById(s.getArtistId());
                            Genre g = databaseHelper.findGenreById(s.getGenreId());

                            String artistName = (a != null) ? a.getName() : "Unknown";
                            String genreName = (g != null) ? g.getName() : "Unknown";

                            String displayText = s.getName() + " - " + artistName + " [" + genreName + "]";
                            Log.d("playlist", "ovo dobije " + displayText);
                            // Prevent duplicates
                            if (!songList.contains(displayText)) {
                                songList.add(displayText);
                            }
                        }
                    adapter.notifyDataSetChanged();
                }
                else
                    Toast.makeText(getApplicationContext(),"Plejlista trenutno ne sadrzi pesme", Toast.LENGTH_SHORT).show();
            }
            else
                Toast.makeText(getApplicationContext(),"Selektuj plejlistu", Toast.LENGTH_SHORT).show();

        });

        //Add new song
        btnAdd.setOnClickListener(view -> {

           //Show only songs that are not in playlist
           String selectedPlaylist = spPlaylist.getSelectedItem().toString();
           Playlist p = databaseHelper.getPlaylist(selectedPlaylist,username);
           if(selectedPlaylist!= null) {

               //ArrayList<Song> songsInP = (p.getSongs() != null) ? p.getSongs() : new ArrayList<>();
               ArrayList<Song> songsInP = databaseHelper.getPlaylist(selectedPlaylist, username).getSongs();
               ArrayList<Song> allSongs = databaseHelper.getAllSongs();
               ArrayList<Song> songsNotInP = new ArrayList<>();

               for (Song s : allSongs) {
                   boolean found = false;
                   for (Song pSong : songsInP) {
                       if (s.getId() == pSong.getId()) {  // Compare by ID
                           found = true;
                           break;
                       }
                   }
                   if (!found) {
                       songsNotInP.add(s);
                   }
               }

                //Single choice dialog - mark song you want to add
               showSingleChoiceSongDialog(songsNotInP, selectedSong -> {
                   // Add selected song to pl;aylist
                   Toast.makeText(this, "Chosen: " + selectedSong.getName(), Toast.LENGTH_SHORT).show();
                   databaseHelper.addSongToPlaylist(selectedSong.getName(),selectedPlaylist,username);

                   //update view
                   songList.clear();
                   adapter.notifyDataSetChanged();

               });
            }
        });

        //Edit selected playlists name
        btnEdit.setOnClickListener(view -> {
            Object selectedObj = spPlaylist.getSelectedItem();
            if (selectedObj == null) {
                Toast.makeText(getApplicationContext(), "Nista nije selektovano", Toast.LENGTH_SHORT).show();
                return;
            }

            String selectedPlaylist = selectedObj.toString();
            Log.d("playlist", "Oznaceno: " + selectedPlaylist);
            //Edit chosen name from spinner
            String newName = etChangeName.getText().toString();
            //String selectedPlaylist = spPlaylist.getSelectedItem().toString();
            if(newName != null && !newName.isEmpty())
            {
                Playlist pl = databaseHelper.getPlaylist(selectedPlaylist, username);
                if(pl != null)
                {
                    pl.setName(newName);
                    //update
                    databaseHelper.updatePlaylist(pl);
                    songList.clear();
                    adapter.notifyDataSetChanged();

                    // reload playlists from DB
                    ArrayList<Playlist> playlists = databaseHelper.getPlaylistsByUser(username);

                    // spinner update
                    //ArrayList<String> playlistNames = new ArrayList<>();
                    spinnerItems.clear();
                    for (Playlist p : playlists) {
                        if (p.getName() != null && !p.getName().trim().isEmpty())
                            spinnerItems.add(p.getName().trim());
                    }
                    adapterSp.notifyDataSetChanged();
                    etChangeName.setText("");//reset text field


                }

            }
            else
                Toast.makeText(getApplicationContext(),"Potrebno uneti novo ime", Toast.LENGTH_SHORT).show();

        });
        //Delete a song
        btnRemove.setOnClickListener(view -> {
            //find song by a name
            //delete it both from array and database

            String selectedPlaylist = spPlaylist.getSelectedItem().toString();
            Playlist pl = databaseHelper.getPlaylist(selectedPlaylist, username);
            Song remSong = databaseHelper.getSong(songName);
            if(pl != null && remSong!= null)
            {
                databaseHelper.removeSongFromPlaylist(remSong, pl);
                Toast.makeText(getApplicationContext(), "Delete song: " + remSong.getName()
                        + " : " + remSong.getId(), Toast.LENGTH_SHORT).show();
                songList.clear();
                adapter.notifyDataSetChanged();

            }

        });

        // spinner
        spPlaylist.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                ArrayList<Playlist> playlist = new ArrayList<>();

                String selected = parent.getItemAtPosition(position).toString();
                Toast.makeText(getApplicationContext(), "Selected: " + selected, Toast.LENGTH_SHORT).show();
                btnEdit.setEnabled(true);

                songList.clear();
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Optional

            }
        });


        // List View
        listViewSongs.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem = songList.get(position);  //

            // Format;Songname - Artist[genre]


            int dashIndex = selectedItem.indexOf(" - ");
            if (dashIndex != -1) {
                songName = selectedItem.substring(0, dashIndex).trim();
            }
            Toast.makeText(PlaylistsActivity.this, "Oznaceno: " + selectedItem, Toast.LENGTH_SHORT).show();
        });





        // Get back to where you used to be
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();

            }
        });

        //Delete playlist
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String selectedPlaylist = spPlaylist.getSelectedItem().toString();
                Playlist pl = databaseHelper.getPlaylist(selectedPlaylist, username);
                databaseHelper.deletePlaylist(pl.getId());

                //Update
                songList.clear();
                adapter.notifyDataSetChanged();

                //Reload playlists from DB
                ArrayList<Playlist> playlists = databaseHelper.getPlaylistsByUser(username);

                // Spinner update
                spinnerItems.clear();
               // adapterSp.notifyDataSetChanged();
                for (Playlist p : playlists) {
                    if (p.getName() != null && !p.getName().trim().isEmpty())
                        spinnerItems.add(p.getName());
                }
                adapterSp.notifyDataSetChanged();

            }
        });

        // Create new playlist
        btnNewPlaylist.setOnClickListener(view -> {
            String newPlaylistName = etNewName.getText().toString().trim();

            if (newPlaylistName.isEmpty()) {
                Toast.makeText(this, "Potrebno prvo uneti naziv plejliste", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create playlist object
            Playlist newPlaylist = new Playlist();
            newPlaylist.setName(newPlaylistName);
            newPlaylist.setUser(databaseHelper.getUser(username));

            // ** Multi-choice dialog **
            List<Song> allSongs = databaseHelper.getAllSongs();
            showMultiChoiceSongsDialog(allSongs, selectedSongs -> {

               //new playlist to database
                databaseHelper.createPlaylist(newPlaylist);


                // Add selected songs to DB + object
                if (selectedSongs != null && !selectedSongs.isEmpty()) {

                    for (Song song : selectedSongs) {
                        databaseHelper.addSongToPlaylist(song.getName(), newPlaylistName, username);
                    }

                    newPlaylist.setSongs(new ArrayList<>(selectedSongs));
                }

                // Update spinner (&& clear song list)
                songList.clear();
                adapter.notifyDataSetChanged();
                ArrayList<Playlist> playlists = databaseHelper.getPlaylistsByUser(username);
                spinnerItems.clear();
                for (Playlist p : playlists) {
                    if (p.getName() != null && !p.getName().trim().isEmpty())
                        spinnerItems.add(p.getName());
                }
                adapterSp.notifyDataSetChanged();

                Toast.makeText(this, "Plejlsta " + newPlaylistName +" kreirana sa " +
                        (selectedSongs == null ? 0 : selectedSongs.size()) + " pesama", Toast.LENGTH_SHORT).show();
                etNewName.setText("");
            });
        });


    }//onCreate

    // Dialog for choosing a song to add
    private void showSingleChoiceSongDialog(List<Song> songs, OnSongSelectedListener listener) {
        if (songs == null || songs.isEmpty()) {
            Toast.makeText(this, "No songs available", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convert Song list to names
        String[] songNames = new String[songs.size()];
        for (int i = 0; i < songs.size(); i++) {
            songNames[i] = songs.get(i).getName();
        }

        new AlertDialog.Builder(this)
                .setTitle("Select a Song")
                .setSingleChoiceItems(songNames, -1, (dialog, which) -> {
                    listener.onSongSelected(songs.get(which)); // what to do
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Interface for callback
    interface OnSongSelectedListener {
        void onSongSelected(Song song);
    }
    // Dialog for choosing songs for a new playlist
    private void showMultiChoiceSongsDialog(List<Song> songs, OnSongsSelectedListener listener) {
        if (songs == null || songs.isEmpty()) {
            Toast.makeText(this, "No songs available", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] songNames = new String[songs.size()];
        boolean[] checkedItems = new boolean[songs.size()];

        for (int i = 0; i < songs.size(); i++) {
            songNames[i] = songs.get(i).getName();
            checkedItems[i] = false;
        }

        new AlertDialog.Builder(this)
                .setTitle("Select Songs for Playlist")
                .setMultiChoiceItems(songNames, checkedItems, (dialog, which, isChecked) -> {
                    checkedItems[which] = isChecked;
                })
                .setPositiveButton("OK", (dialog, which) -> {
                    ArrayList<Song> selected = new ArrayList<>();
                    for (int i = 0; i < songs.size(); i++) {
                        if (checkedItems[i]) {
                            selected.add(songs.get(i));
                        }
                    }
                    listener.onSongsSelected(selected);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Interface for callback
    interface OnSongsSelectedListener {
        void onSongsSelected(ArrayList<Song> selectedSongs);
    }



}