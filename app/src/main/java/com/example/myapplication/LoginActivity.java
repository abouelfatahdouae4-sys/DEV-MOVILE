package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private EditText editEmail, editPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 1. Initialisation Firebase
        mAuth = FirebaseAuth.getInstance();

        // 2. Liaison avec le XML
        editEmail = findViewById(R.id.edit_email);
        editPassword = findViewById(R.id.edit_password);
        Button btnLogin = findViewById(R.id.btn_login);
        Button btnRegister = findViewById(R.id.btn_register);

        // 3. Action du bouton de CONNEXION
        btnLogin.setOnClickListener(v -> {
            Log.d("DEBUG_APP", "Bouton Connexion cliqué");
            loginUser();
        });

        // 4. Action du bouton CRÉER UN COMPTE -> Ouvre la page d'inscription
        btnRegister.setOnClickListener(v -> {
            Log.d("DEBUG_APP", "Ouverture de la page d'inscription");
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        // Si déjà connecté, on va directement au menu
        if (mAuth.getCurrentUser() != null) {
            startApp();
        }
    }

    private void startApp() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void loginUser() {
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email et mot de passe requis", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        startApp();
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Erreur inconnue";
                        Toast.makeText(this, "Erreur : " + error, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void registerUser() {
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        // VALIDATIONS
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editEmail.setError("Format email invalide");
            return;
        }

        if (password.length() < 6) {
            editPassword.setError("Minimum 6 caractères");
            return;
        }

        // CRÉATION DANS FIREBASE
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Succès ! Compte créé pour : " + email, Toast.LENGTH_LONG).show();
                        startApp();
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Échec de l'inscription";
                        Log.e("DEBUG_APP", "Erreur Firebase: " + error);
                        Toast.makeText(this, "Erreur Firebase : " + error, Toast.LENGTH_LONG).show();
                    }
                });
    }
}
