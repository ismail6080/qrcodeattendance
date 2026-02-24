package com.example.qrcodeattendance.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.qrcodeattendance.MainActivity;
import com.example.qrcodeattendance.R;
import com.example.qrcodeattendance.attendance.StudentAttendanceActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class StudentLoginActivity extends AppCompatActivity {

    EditText edtEmail, edtPassword;
    Button btnLogin;
    TextView txtForgot, txtCreateAccount;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialisation Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Lier les vues
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtForgot = findViewById(R.id.txtForgot);
        txtCreateAccount = findViewById(R.id.txtCreateAccount);

        // Configuration Toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Connexion Étudiant");
        }

        // Bouton Connexion
        btnLogin.setOnClickListener(v -> loginStudent());

        // Mot de passe oublié
        txtForgot.setOnClickListener(v -> {
            Intent intent = new Intent(this, ForgotPasswordActivity.class);
            intent.putExtra("EMAIL", edtEmail.getText().toString().trim());
            startActivity(intent);
        });

        // Créer un compte étudiant
        txtCreateAccount.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegisterActivity.class);
            intent.putExtra("ROLE", "student");
            startActivity(intent);
        });
    }

    // Connexion étudiant avec vérification du rôle
    private void loginStudent() {

        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        // Vérification email
        if (email.isEmpty()) {
            edtEmail.setError("Veuillez saisir votre email");
            edtEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Adresse email invalide");
            edtEmail.requestFocus();
            return;
        }

        // Vérification mot de passe
        if (password.isEmpty()) {
            edtPassword.setError("Veuillez saisir votre mot de passe");
            edtPassword.requestFocus();
            return;
        }

        // Connexion Firebase Auth
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {

                    String uid = auth.getCurrentUser().getUid();

                    // Récupérer le profil utilisateur depuis Firestore
                    db.collection("users")
                            .document(uid)
                            .get()
                            .addOnSuccessListener(doc -> {

                                // Vérifier que le document existe
                                if (!doc.exists()) {
                                    Toast.makeText(this,
                                            "Profil utilisateur introuvable",
                                            Toast.LENGTH_LONG).show();
                                    auth.signOut();
                                    return;
                                }

                                // Vérifier le rôle
                                String role = doc.getString("role");

                                if (!"student".equals(role)) {
                                    Toast.makeText(this,
                                            "Accès réservé aux étudiants",
                                            Toast.LENGTH_LONG).show();
                                    auth.signOut();
                                    return;
                                }

                                // Accès autorisé
                                Toast.makeText(this,
                                        "Connexion réussie",
                                        Toast.LENGTH_SHORT).show();

                                startActivity(new Intent(
                                        StudentLoginActivity.this,
                                        StudentAttendanceActivity.class
                                ));

                                finish();
                            });
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Email ou mot de passe incorrect",
                                Toast.LENGTH_LONG).show()
                );
    }

    // Bouton retour Toolbar
    @Override
    public boolean onSupportNavigateUp() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
        return true;
    }
}
