package com.example.rezeptapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private TextView usernameText, emailText, CreationDateProfile;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private RecyclerView ProfileRecyclerView;
    private RezeptAdapter adapter;
    private List<Rezept> rezeptListe;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // firebase initialisieren
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        usernameText = findViewById(R.id.UsernameTextProfile);
        emailText = findViewById(R.id.EmailTextProfile);
        CreationDateProfile = findViewById(R.id.CreationDateProfile);
        ProfileRecyclerView = findViewById(R.id.ProfileRecyclerView);

        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            String username = currentUser.getDisplayName();
            String email = currentUser.getEmail();

           // username oder platzhalter anzeigen
            if (username != null && !username.isEmpty()) {
                usernameText.setText(username);
            } else {
                usernameText.setText("Rezept-Koch");
            }
            emailText.setText(email);

            // mitlglied seit anzeigen
            if (currentUser.getMetadata() != null) {
                long creationTime = currentUser.getMetadata().getCreationTimestamp();
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
                String formattedDate = dateFormat.format(new Date(creationTime));
                CreationDateProfile.setText("Mitglied seit: " + formattedDate);
            }

            // recylerview
            ProfileRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            rezeptListe = new ArrayList<>();
            adapter = new RezeptAdapter(rezeptListe);
            ProfileRecyclerView.setAdapter(adapter);

            eigeneRezepteLaden(currentUser.getUid());

        } else {
            // wenn nicht angemeldet -> loginsetei
            Toast.makeText(ProfileActivity.this, "Bitte zuerst anmelden!", Toast.LENGTH_SHORT).show();
            Intent i = new Intent(ProfileActivity.this, LoginActivity.class);
            startActivity(i);
            finish();
            return; // <- ohne dessen crash
        }

        //navbar anpassen
        BottomNavigationView navbar = findViewById(R.id.bottom_navigation);
        NavbarLogik.initNavbar(this, navbar, R.id.navbarProfile);
    }

    // wichtig sonnst laden die eigenen rezepte nicht!
    @Override
    protected void onResume() {
        super.onResume();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            eigeneRezepteLaden(currentUser.getUid());
        }
    }

    private void eigeneRezepteLaden(String currentUserId) {
        // eigene rezepte anfragen
        db.collection("Rezepte")
                .whereEqualTo("autorID", currentUserId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        rezeptListe.clear();

                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Rezept rezept = document.toObject(Rezept.class);
                            rezeptListe.add(rezept);
                        }

                        // sortieren nach neuste-älteste
                        Collections.sort(rezeptListe, (r1, r2) -> Long.compare(r2.getTimestamp(), r1.getTimestamp()));

                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(ProfileActivity.this, "Fehler beim Laden deiner Rezepte", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}