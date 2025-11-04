package com.example.musiclibrarydb;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;


import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.musiclibrarydb.sqlite.helper.DatabaseHelper;
import com.example.musiclibrarydb.sqlite.model.*;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    // Database Helper
    DatabaseHelper databaseHelper;
    //UI
    EditText etUsername;
    EditText etPassword;
    Button btnLogin, btnRegister, btnLogout;
    Button btnSongs;
    Button btnGenres;
    Button btnArtists;
    Button btnPlaylists;

    LinearLayout verticalLayoutMenu;


    String userName;



  /*  @Override
    protected void onStop() {
        super.onStop();
        databaseHelper.closeDB();

    }
*/
  protected void onDestroy() {
      super.onDestroy();
      databaseHelper.closeDB();

  }


//    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Init UI
        verticalLayoutMenu = findViewById(R.id.verticalLayoutMenu);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);

        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        btnLogout = findViewById(R.id.btnLogout);

        btnSongs = findViewById(R.id.btnSongs);
        btnGenres = findViewById(R.id.btnGenres);
        btnArtists = findViewById(R.id.btnArtists);
        btnPlaylists = findViewById(R.id.btnPlaylists);


        //enable/show

       etUsername.setEnabled(true);
       etPassword.setEnabled(true);
       btnLogin.setEnabled(true);
       btnRegister.setEnabled(true);
       btnLogout.setEnabled(false);
       verticalLayoutMenu.setVisibility(View.INVISIBLE);

        databaseHelper = new DatabaseHelper(getApplicationContext());

        //User Login
        btnLogin.setOnClickListener(view -> {
            boolean userExists = false;
            userName = etUsername.getText().toString();
            String pass = etPassword.getText().toString();

            userExists = databaseHelper.checkUser(userName, pass);
            if(userExists){
                databaseHelper.printDebug();
                etUsername.setEnabled(false);
                etPassword.setEnabled(false);
                btnLogin.setEnabled(false);
                btnRegister.setEnabled(false);
                btnLogout.setEnabled(true);
                verticalLayoutMenu.setVisibility(View.VISIBLE);
                showInfo("Obavestenje", "Uspesno ste se ulogovali");

            }
            else
            {
                showInfo("Obavestenje", "Nepostojeci korisnik, proverite unete podatke!");
            }

        });
        //User Register
        btnRegister.setOnClickListener(view -> {
            boolean userExists = false;
            userName = etUsername.getText().toString();
            String pass = etPassword.getText().toString();

            userExists = databaseHelper.checkUser(userName, pass);
            if(!userExists){
                databaseHelper.createUser(new User(userName, pass));
                databaseHelper.printDebug();
                etUsername.setEnabled(false);
                etPassword.setEnabled(false);
                btnLogin.setEnabled(false);
                btnRegister.setEnabled(false);
                btnLogout.setEnabled(true);
                verticalLayoutMenu.setVisibility(View.VISIBLE);
                showInfo("Obavestenje", "Uspesno ste se registrovali");

            }
            else
            {
                showInfo("Obavestenje", "Vec postoji korisnik sa unetim podacima!");
            }

        });

        //User Logout
        btnLogout.setOnClickListener(view -> {

                databaseHelper.printDebug();
                etUsername.setEnabled(true);
                etPassword.setEnabled(true);
                btnLogin.setEnabled(true);
                btnRegister.setEnabled(true);
                verticalLayoutMenu.setVisibility(View.INVISIBLE);
                showInfo("Obavestenje", "Korisnik " + userName + " je izlogovan");

            userName = "";
            etUsername.setText("");
            etPassword.setText("");
            btnLogout.setEnabled(false);

        });


        //Move to Songs Activity
        btnSongs.setOnClickListener(view -> {

            Intent intent = new Intent(MainActivity.this, SongsActivity.class);
            intent.putExtra("username",userName);
            startActivity(intent);

        });
        //Move to Genres Activity
        btnGenres.setOnClickListener(view -> {

            Intent intent = new Intent(MainActivity.this, GenresActivity.class);
            intent.putExtra("username",userName);
            startActivity(intent);

        });
        //Move to Artists Activity
        btnArtists.setOnClickListener(view -> {

            Intent intent = new Intent(MainActivity.this, ArtistsActivity.class);
            intent.putExtra("username",userName);
            startActivity(intent);

        });
        //Move to Playlists Activity
        btnPlaylists.setOnClickListener(view -> {

            Intent intent = new Intent(MainActivity.this, PlaylistsActivity.class);
            intent.putExtra("username",userName);
            startActivity(intent);

        });

        makeInitialDB();

    }//On Create


    //Alert Dialog
    public void showInfo(String title, String message) {
        runOnUiThread(() ->
                new AlertDialog.Builder(this)
                        .setTitle(title)
                        .setMessage(message)
                        .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                        .setCancelable(true)
                        .show()
        );
    }

    public void makeInitialDB() {
        databaseHelper.createTables();

        // Only insert initial data if no songs exist
       if (databaseHelper.getAllSongs().size() == 0) {
            User user = new User("user", "user");

            Genre g1 = new Genre("rock");
            Genre g2 = new Genre("soul");
            Genre g3 = new Genre("R&B");

            Artist a1 = new Artist ("Led Zeppelin", g1);
            Artist a2 = new Artist ("Aretha Franklin", g2);
            Artist a3 = new Artist ("Amy Winehouse", g3);

            Song s1 = new Song("Kashmir", g1, a1);
            Song s2 = new Song("A Change Is Gonna Come", g2, a2);
            Song s3 = new Song("Rehab", g3, a3);

            ArrayList<Song> songs = new ArrayList<>();
            songs.add(s1);
            songs.add(s3);
            Playlist p1 = new Playlist("play1", user, songs);

            databaseHelper.createUser(user);
            databaseHelper.createGenre(g1);
            databaseHelper.createGenre(g2);
            databaseHelper.createGenre(g3);

            databaseHelper.createArtist(a1);
            databaseHelper.createArtist(a2);
            databaseHelper.createArtist(a3);

            databaseHelper.createSong(s1);
            databaseHelper.createSong(s2);
            databaseHelper.createSong(s3);

            databaseHelper.createPlaylist(p1);


        }
    }


}