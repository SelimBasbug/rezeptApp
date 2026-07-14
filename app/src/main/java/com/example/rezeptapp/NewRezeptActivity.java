package com.example.rezeptapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class NewRezeptActivity extends AppCompatActivity {

    private EditText titelInput, zutatenInput;
    private FirebaseFirestore db;
    private Button speicherbutton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new);

        titelInput = findViewById(R.id.NeuRezeptTitel);
        zutatenInput = findViewById(R.id.NeuRezeptZutaten);
        speicherbutton = findViewById(R.id.NeuRezeptSpeichern);

        db = FirebaseFirestore.getInstance();

        speicherbutton.setOnClickListener(v -> saveRezeptFirebase());

        BottomNavigationView navbar = findViewById(R.id.bottom_navigation);
        NavbarLogik.initNavbar(this, navbar, R.id.navbarNew);
    }
    private void saveRezeptFirebase() {
        String titel = titelInput.getText().toString().trim();
        String zutaten = zutatenInput.getText().toString().trim();

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "Bitte zuerst einloggen!", Toast.LENGTH_SHORT).show();
            return;
        }
        String autorID = FirebaseAuth.getInstance().getCurrentUser().getUid();

        if (titel.isEmpty() || zutaten.isEmpty()) {
            Toast.makeText(this, "Bitte alle Felder ausfüllen", Toast.LENGTH_SHORT).show();
            return;
        }
        String rezeptID = db.collection("Rezepte").document().getId();

        Rezept neurezept = new Rezept(rezeptID,titel,zutaten,autorID,System.currentTimeMillis());

        db.collection("Rezepte").document(rezeptID).set(neurezept).addOnSuccessListener(s -> {
            Toast.makeText(NewRezeptActivity.this, "Erfolgreich gespeichert!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(NewRezeptActivity.this, HomeActivity.class));
            finish();
        }).addOnFailureListener(e ->{
            Toast.makeText(NewRezeptActivity.this, "Fehler: " + e.getMessage(), Toast.LENGTH_LONG).show();
        });
    }
}
