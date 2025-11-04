package com.example.musiclibrarydb;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.musiclibrarydb.sqlite.helper.DatabaseHelper;
import com.example.musiclibrarydb.sqlite.model.Genre;

import java.util.ArrayList;
import java.util.List;

public class GenresActivity extends AppCompatActivity {

    Button btnAdd, btnEdit, btnFind, btnDelete, btnBack;
    String username;
    DatabaseHelper databaseHelper;

    EditText etSearch;
    TextView tvUserName, tvResult;
    Spinner spCriteria;

    String genreName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_genres);

        databaseHelper = new DatabaseHelper(this);

        // Init UI
        etSearch = findViewById(R.id.etSearch);
        tvUserName = findViewById(R.id.user_name);
        tvResult = findViewById(R.id.tvResult);

        btnAdd = findViewById(R.id.btnAdd);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnFind = findViewById(R.id.btnFind);
        btnBack = findViewById(R.id.btnBack);

        // Spinner setup
        spCriteria = findViewById(R.id.spCriteria);
        List<String> spinnerItems = new ArrayList<>();
        spinnerItems.add("Naziv");
        spinnerItems.add("Pesma");
        spinnerItems.add("Izvodjac");

        ArrayAdapter<String> adapterSp = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                spinnerItems
        );
        adapterSp.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCriteria.setAdapter(adapterSp);

        // Get username from intent
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("username")) {
            username = intent.getStringExtra("username");
        }
        tvUserName.setText("User: " + username);

        // Buttons
        btnAdd.setOnClickListener(view -> {
            Intent intentAdd = new Intent(GenresActivity.this, EditorActivity.class);
            intentAdd.putExtra("add","genre");

            genreName  = ""; //reset
            tvResult.setText("");// Clear result after deletion

            startActivity(intentAdd);
        });

        btnEdit.setOnClickListener(view -> {
            if (genreName == null || genreName.isEmpty()) {
                Toast.makeText(this, "Potrebno prvo oznaciti zanr", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intentEdit = new Intent(GenresActivity.this, EditorActivity.class);
            intentEdit.putExtra("edit", "genre:" + genreName);
            genreName  = ""; //reset
            tvResult.setText("");

            startActivity(intentEdit);
        });

        btnDelete.setOnClickListener(view -> {
            if (genreName == null || genreName.isEmpty()) {
                Toast.makeText(this, "Potrebno prvo oznaciti zanr", Toast.LENGTH_SHORT).show();
                return;
            }
            Genre remGen = databaseHelper.getGenre(genreName);
            if(remGen != null) {
                databaseHelper.deleteGenre(remGen.getId());

                genreName  = ""; //reset
                tvResult.setText("");// Clear result after deletion
                Toast.makeText(this, "Izbrisan zanr: " + remGen.getName(), Toast.LENGTH_SHORT).show();
            }
        });

        btnFind.setOnClickListener(view -> {
            String selected = spCriteria.getSelectedItem().toString();
            String input = etSearch.getText().toString().trim();

            if (input.length() < 2) {
                Toast.makeText(this, "Potreno uneti minimum dva karaktera", Toast.LENGTH_SHORT).show();
                return;
            }

            Genre foundGenre = new Genre();
            switch (selected) {
                case "Naziv":
                    foundGenre = databaseHelper.findGenre("name", input);
                    break;
                case "Izvodjac":
                    foundGenre = databaseHelper.findGenre("artist", input);
                    break;
                case "Pesma":
                    foundGenre = databaseHelper.findGenre("song", input);
                    break;
            }

            if (foundGenre != null && foundGenre.getName() != null) {
                genreName = foundGenre.getName();
                tvResult.setText(genreName);
            } else {
                genreName = "";
                tvResult.setText("Nema rezultata pretrage");
            }
        });

        //Go back
        btnBack.setOnClickListener(view -> finish());
    }
}
