package com.example.rezeptapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class RezeptAdapter extends RecyclerView.Adapter<RezeptAdapter.RezeptViewHolder> {

    private List<Rezept> rezeptListe;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

    public RezeptAdapter(List<Rezept> rezeptListe) {
        this.rezeptListe = rezeptListe;
    }

    @NonNull
    @Override
    public RezeptViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // zusammenfüg von item_rezept.xml
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.rezept_item, parent, false);
        return new RezeptViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RezeptViewHolder holder, int position) {
        Rezept aktuellesRezept = rezeptListe.get(position);
        holder.itemTitel.setText(aktuellesRezept.getTitel());
        holder.itemZutaten.setText(aktuellesRezept.getZutaten());

        String rezeptID = aktuellesRezept.getRezeptID();
        String likeDocumentId = rezeptID + "_" + currentUserId;

        db.collection("Likes").document(likeDocumentId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                holder.LikeIcon.setText("❤️");
            } else {
                holder.LikeIcon.setText("🤍");
            }
        });

        db.collection("Likes").whereEqualTo("rezeptID", rezeptID)
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        holder.LikeCount.setText(String.valueOf(value.size()));
                    }
                });

        holder.LikeIcon.setOnClickListener(v -> {
            boolean isAlreadyLiked = holder.LikeIcon.getText().toString().equals("❤️");

            if (isAlreadyLiked) {
                holder.LikeIcon.setText("🤍");
                db.collection("Likes").document(likeDocumentId).delete();
            } else {
                holder.LikeIcon.setText("❤️");
                Like newLike = new Like(rezeptID, currentUserId);
                db.collection("Likes").document(likeDocumentId).set(newLike);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(v.getContext(), RezeptDetailActivity.class);
            // Wir packen die Rezeptdaten in den "Rucksack" (Intent) für die neue Seite
            intent.putExtra("EXTRA_REZEPT_ID", aktuellesRezept.getRezeptID());
            intent.putExtra("EXTRA_TITEL", aktuellesRezept.getTitel());
            intent.putExtra("EXTRA_ZUTATEN", aktuellesRezept.getZutaten());
            intent.putExtra("EXTRA_AUTOR_ID", aktuellesRezept.getAutorID());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return rezeptListe.size();
    }

    public static class RezeptViewHolder extends RecyclerView.ViewHolder {
        TextView itemTitel, itemZutaten, LikeIcon, LikeCount;

        public RezeptViewHolder(@NonNull View itemView) {
            super(itemView);
            itemTitel = itemView.findViewById(R.id.itemTitel);
            itemZutaten = itemView.findViewById(R.id.itemZutaten);
            LikeIcon = itemView.findViewById(R.id.LikeIcon);
            LikeCount = itemView.findViewById(R.id.LikeCount);
        }
    }
}