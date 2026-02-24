package com.example.qrcodeattendance.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.qrcodeattendance.R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    EditText edtEmail;
    Button btnReset;
    MaterialToolbar toolbar;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);


        // Firebase
        auth = FirebaseAuth.getInstance();

        // Champs
        edtEmail = findViewById(R.id.edtEmail);
        btnReset = findViewById(R.id.btnReset);

        // Récupérer l’email depuis Login
        String emailFromLogin = getIntent().getStringExtra("EMAIL");
        if (emailFromLogin != null && !emailFromLogin.isEmpty()) {
            edtEmail.setText(emailFromLogin);
        }

        // Bouton Réinitialiser
        btnReset.setOnClickListener(v -> {

            String email = edtEmail.getText().toString().trim();

            // Validation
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

            // 🔐 Firebase reset password
            auth.sendPasswordResetEmail(email)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this,
                                "Email de réinitialisation envoyé",
                                Toast.LENGTH_LONG).show();
                        finish(); // retour login
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Erreur : " + e.getMessage(),
                                    Toast.LENGTH_LONG).show()
                    );
        });
    }

    // Titre Toolbar séparé (propre)


//    // Bouton retour ←
//    @Override
//    public boolean onSupportNavigateUp() {
//        finish();
//        return true;
//    }
}
