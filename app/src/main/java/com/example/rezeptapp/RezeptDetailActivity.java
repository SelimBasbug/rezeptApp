package com.example.rezeptapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class RezeptDetailActivity extends AppCompatActivity {

    private TextView DetailTitel, DetailZutaten, LikeIconDetail, LikeCountDetail;
    private LinearLayout layoutButtons;
    private Button RezeptEdit, RezeptDelete, BackButton;

    private FirebaseFirestore db;
    private String currentUserId;
    private String rezeptID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rezept_detail);

        DetailTitel = findViewById(R.id.DetailTitel);
        DetailZutaten = findViewById(R.id.DetailZutaten);
        LikeIconDetail = findViewById(R.id.LikeIconDetail);
        LikeCountDetail = findViewById(R.id.LikeCountDetail);
        layoutButtons = findViewById(R.id.layoutButtons);
        RezeptEdit = findViewById(R.id.RezeptEdit);
        RezeptDelete = findViewById(R.id.RezeptDelete);
        BackButton = findViewById(R.id.BackButton);

        db = FirebaseFirestore.getInstance();
        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        BackButton.setOnClickListener(v -> finish());

        // adapterdaten annehmen
        rezeptID = getIntent().getStringExtra("EXTRA_REZEPT_ID");
        String titel = getIntent().getStringExtra("EXTRA_TITEL");
        String zutaten = getIntent().getStringExtra("EXTRA_ZUTATEN");
        String autorID = getIntent().getStringExtra("EXTRA_AUTOR_ID");

        // detail template ausfüllnez
        DetailTitel.setText(titel);
        DetailZutaten.setText(zutaten);

        // ist currentUser autor?
        if (currentUserId.equals(autorID)) {
            layoutButtons.setVisibility(View.VISIBLE); // wenn ja anzeigen
        }

        String likeDocumentId = rezeptID + "_" + currentUserId;

        db.collection("Likes").document(likeDocumentId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                LikeIconDetail.setText("❤️");
            } else {
                LikeIconDetail.setText("🤍");
            }
        });

        db.collection("Likes").whereEqualTo("rezeptID", rezeptID)
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        LikeCountDetail.setText(String.valueOf(value.size()));
                    }
                });

        LikeIconDetail.setOnClickListener(v -> {
            boolean isAlreadyLiked = LikeIconDetail.getText().toString().equals("❤️");

            if (isAlreadyLiked) {
                LikeIconDetail.setText("🤍");
                db.collection("Likes").document(likeDocumentId).delete();
            } else {
                LikeIconDetail.setText("❤️");
                Like newLike = new Like(rezeptID, currentUserId);
                db.collection("Likes").document(likeDocumentId).set(newLike);
            }
        });

        RezeptDelete.setOnClickListener(v -> rezeptLoeschen());

        RezeptEdit.setOnClickListener(v -> {
            Intent intent = new Intent(RezeptDetailActivity.this, RezeptEditActivity.class);
            // daten übergeben
            intent.putExtra("EXTRA_REZEPT_ID", rezeptID);
            intent.putExtra("EXTRA_TITEL", DetailTitel.getText().toString());
            intent.putExtra("EXTRA_ZUTATEN", DetailZutaten.getText().toString());
            startActivity(intent);
        });
    }

    private void rezeptLoeschen() {
        db.collection("Rezepte").document(rezeptID)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Rezept gelöscht", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(RezeptDetailActivity.this, HomeActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Fehler beim Löschen", Toast.LENGTH_SHORT).show());
    }
}