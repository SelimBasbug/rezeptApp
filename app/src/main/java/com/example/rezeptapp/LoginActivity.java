package com.example.rezeptapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class LoginActivity extends AppCompatActivity {

    private EditText emailInput, passwordInput;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        emailInput = findViewById(R.id.LoginEmail);
        passwordInput = findViewById(R.id.LoginPassword);
        Button loginbutton = findViewById(R.id.ButtonLogin);
        TextView registerlinkbutton = findViewById(R.id.RegisterLinkButton);

        registerlinkbutton.setOnClickListener( v -> {
            Intent i = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(i);
            finish();
        });
        loginbutton.setOnClickListener((View.OnClickListener) v -> {
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Bitte alle Felder ausfüllen", Toast.LENGTH_SHORT).show();
                return;
            }

           mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(LoginActivity.this, task -> {
                if(task.isSuccessful()) {
                    Toast.makeText(LoginActivity.this, "Login Erfolgreich!", Toast.LENGTH_SHORT).show();
                    Intent i = new Intent(LoginActivity.this, HomeActivity.class);
                    startActivity(i);
                    finish();
                } else {
                    String error = task.getException() != null ? task.getException().getMessage() : "Unbekannter Fehler!";
                    Toast.makeText(LoginActivity.this, "Fehler: " + error, Toast.LENGTH_LONG).show();
                }

           });
        });
    }
}

