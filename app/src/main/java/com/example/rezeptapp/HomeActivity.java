package com.example.rezeptapp;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RezeptAdapter adapter;
    private List<Rezept> rezeptListe;
    private List<Rezept> displayListe;
    private Map<String, Integer> likeMap;
    private FirebaseFirestore db;

    private EditText HomeSearchInput;
    private Spinner HomeSortDropdown;
    private String aktuellerSuchtext = "";
    private int aktuelleSortierung = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        recyclerView = findViewById(R.id.RezeptListe);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        rezeptListe = new ArrayList<>();
        displayListe = new ArrayList<>();
        likeMap = new HashMap<>();

        adapter = new RezeptAdapter(rezeptListe);
        recyclerView.setAdapter(adapter);

        HomeSearchInput = findViewById(R.id.HomeSearchInput);
        HomeSortDropdown = findViewById(R.id.HomeSortDropdown);

        String[] sortierOptionen = {"Neueste zuerst", "Älteste zuerst", "Meiste Likes"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sortierOptionen);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        HomeSortDropdown.setAdapter(spinnerAdapter);

        HomeSortDropdown.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                aktuelleSortierung = position;
                SearchSort();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        HomeSearchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                aktuellerSuchtext = s.toString().toLowerCase().trim();
                SearchSort();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // firebase rezepte laden
        db = FirebaseFirestore.getInstance();
        rezepteLaden();

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        NavbarLogik.initNavbar(this, bottomNav, R.id.bottom_navigation);
    }

    // wichtig sonnst laden rezepte nicht richtig
    @Override
    protected void onResume() {
        super.onResume();
        rezepteLaden();
    }

    private void rezepteLaden() {
        // rezepte laden und nach zeit sortieren
        db.collection("Rezepte")
                .get()
                .addOnCompleteListener(t -> {
                    if (t.isSuccessful()) {
                        // duplikate vermeiden
                        displayListe.clear();

                        for (QueryDocumentSnapshot document : t.getResult()) {
                            Rezept rezept = document.toObject(Rezept.class);
                            displayListe.add(rezept);
                        }

                        db.collection("Likes").get().addOnCompleteListener(likeTask -> {
                            if (likeTask.isSuccessful()) {
                                likeMap.clear();
                                for (QueryDocumentSnapshot doc : likeTask.getResult()) {
                                    String rID = doc.getString("rezeptID");
                                    if (rID != null) {
                                        int currentCount = likeMap.containsKey(rID) ? likeMap.get(rID) : 0;
                                        likeMap.put(rID, currentCount + 1);
                                    }
                                }
                                SearchSort();
                            }
                        });
                    } else {
                        Toast.makeText(HomeActivity.this, "Fehler beim Laden: " + t.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void SearchSort() {
        rezeptListe.clear();

        for (Rezept r : displayListe) {
            if (r.getTitel().toLowerCase().contains(aktuellerSuchtext) || r.getZutaten().toLowerCase().contains(aktuellerSuchtext)) {
                rezeptListe.add(r);
            }
        }

        switch (aktuelleSortierung) {
            case 0:
                Collections.sort(rezeptListe, (r1, r2) -> Long.compare(r2.getTimestamp(), r1.getTimestamp()));
                break;
            case 1:
                Collections.sort(rezeptListe, (r1, r2) -> Long.compare(r1.getTimestamp(), r2.getTimestamp()));
                break;
            case 2:
                Collections.sort(rezeptListe, (r1, r2) -> {
                    int likes1 = likeMap.containsKey(r1.getRezeptID()) ? likeMap.get(r1.getRezeptID()) : 0;
                    int likes2 = likeMap.containsKey(r2.getRezeptID()) ? likeMap.get(r2.getRezeptID()) : 0;
                    return Integer.compare(likes2, likes1);
                });
                break;
        }

        // adapter aktualisieren
        adapter.notifyDataSetChanged();
    }
}