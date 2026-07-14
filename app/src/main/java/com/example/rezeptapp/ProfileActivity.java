package com.example.rezeptapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {
    private TextView usernameText, emailText;
    private FirebaseAuth mAuth;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();

        usernameText = findViewById(R.id.UsernameTextProfile);
        emailText = findViewById(R.id.EmailTextProfile);

        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            String username = currentUser.getDisplayName();
            String email = currentUser.getEmail();

            usernameText.setText(username);
            emailText.setText(email);
        } else {
            Intent i = new Intent(ProfileActivity.this, LoginActivity.class);
            startActivity(i);
            finish();
        }

    }
}
