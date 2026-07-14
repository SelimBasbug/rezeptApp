package com.example.rezeptapp;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RezeptAdapter adapter;
    private List<Rezept> rezeptListe;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        recyclerView = findViewById(R.id.RezeptListe);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        rezeptListe = new ArrayList<>();
        adapter = new RezeptAdapter(rezeptListe);
        recyclerView.setAdapter(adapter);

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
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(t -> {
                    if (t.isSuccessful()) {
                        rezeptListe.clear(); // duplikate vermeiden

                        // rezepte in item packen
                        for (QueryDocumentSnapshot document : t.getResult()) {
                            Rezept rezept = document.toObject(Rezept.class);
                            rezeptListe.add(rezept);
                        }

                        // adapter neu laden
                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(HomeActivity.this, "Fehler beim Laden: " + t.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}