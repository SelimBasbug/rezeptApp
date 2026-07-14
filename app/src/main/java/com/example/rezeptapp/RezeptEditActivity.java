package com.example.rezeptapp;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class RezeptEditActivity extends AppCompatActivity {

    private EditText EditTitel, EditZutaten;
    private Button SaveEditButton;
    private String rezeptID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rezept_edit);

        EditTitel = findViewById(R.id.EditTitel);
        EditZutaten = findViewById(R.id.EditZutaten);
        SaveEditButton = findViewById(R.id.SaveEditButton);

        // alte daten extrahiweren
        rezeptID = getIntent().getStringExtra("EXTRA_REZEPT_ID");
        String alterTitel = getIntent().getStringExtra("EXTRA_TITEL");
        String alteZutaten = getIntent().getStringExtra("EXTRA_ZUTATEN");

        // alte daten reinpacken
        EditTitel.setText(alterTitel);
        EditZutaten.setText(alteZutaten);

        SaveEditButton.setOnClickListener(v -> rezeptAktualisieren());
    }

    private void rezeptAktualisieren() {
        String neuerTitel = EditTitel.getText().toString().trim();
        String neueZutaten = EditZutaten.getText().toString().trim();

        if (neuerTitel.isEmpty() || neueZutaten.isEmpty()) {
            Toast.makeText(this, "Bitte alle Felder ausfüllen", Toast.LENGTH_SHORT).show();
            return;
        }

        // firebase update
        FirebaseFirestore.getInstance().collection("Rezepte").document(rezeptID)
                .update(
                        "titel", neuerTitel,
                        "zutaten", neueZutaten
                )
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Rezept aktualisiert!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(RezeptEditActivity.this, HomeActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Fehler beim Aktualisieren", Toast.LENGTH_SHORT).show());
    }
}
