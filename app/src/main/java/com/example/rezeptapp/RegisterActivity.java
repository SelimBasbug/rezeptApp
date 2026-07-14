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
import com.google.firebase.auth.UserProfileChangeRequest;

public class RegisterActivity extends AppCompatActivity {

    private EditText usernameInput,emailInput,passwordInput;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();

        usernameInput = findViewById(R.id.RegisterUsername);
        emailInput = findViewById(R.id.RegisterEmail);
        passwordInput = findViewById(R.id.RegisterPassword);
        Button registerbutton = findViewById(R.id.ButtonRegister);
        TextView loginlinkbutton = findViewById(R.id.LoginLinkButton);

        loginlinkbutton.setOnClickListener( v -> {
            Intent i = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(i);
            finish();
        });

        registerbutton.setOnClickListener((View.OnClickListener) v -> {
            String username = usernameInput.getText().toString().trim();
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();

            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "Bitte alle Felder ausfüllen", Toast.LENGTH_SHORT).show();
                return;
            }

            mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(RegisterActivity.this, task -> {
                if (task.isSuccessful()) {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) {
                        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder().setDisplayName(username).build();

                        user.updateProfile(profileUpdates).addOnCompleteListener(updateTask -> {
                            if (updateTask.isSuccessful()) {
                                Toast.makeText(RegisterActivity.this, "Erfolgreiche Registrierung!", Toast.LENGTH_SHORT).show();

                                Intent i = new Intent(RegisterActivity.this, HomeActivity.class);
                                startActivity(i);
                                finish();
                            }
                        });
                    }
                } else {
                    String error = task.getException() != null ? task.getException().getMessage() : "Unbekannter Fehler!";
                    Toast.makeText(RegisterActivity.this, "Fehler: " + error, Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}
