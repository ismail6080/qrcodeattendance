package com.example.qrcodeattendance.auth;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.qrcodeattendance.R;
import com.example.qrcodeattendance.models.User;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {

    EditText edtFullName, edtBirthDate, edtMassar, edtEmail, edtPassword;
    Button btnRegister;
    TextInputLayout layoutCode;

    FirebaseAuth auth;
    FirebaseFirestore firestore;

    String role; // variable propre pour le rôle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Firebase
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Récupérer le rôle UNE SEULE FOIS
        role = getIntent().getStringExtra("ROLE");
        if (role == null) role = "student";

        // Toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(
                    role.equals("teacher")
                            ? "Inscription Professeur"
                            : "Inscription Étudiant"
            );
        }

        // Champs
        edtFullName = findViewById(R.id.edtFullName);
        edtBirthDate = findViewById(R.id.edtBirthDate);
        edtMassar = findViewById(R.id.edtMassar);
        layoutCode = findViewById(R.id.layoutMassar);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnRegister = findViewById(R.id.btnRegister);


        // 📅 Sélecteur de date de naissance
        edtBirthDate.setOnClickListener(v -> showBirthDatePicker());

        // Hint dynamique SELON le rôle
        if (role.equals("student")) {
            layoutCode.setHint("Code Massar");
        } else {
            layoutCode.setHint("Code professeur");
        }

        // Bouton créer compte
        btnRegister.setOnClickListener(v -> {

            String fullName = edtFullName.getText().toString().trim();
            String birthDate = edtBirthDate.getText().toString().trim();
            String codeUser = edtMassar.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            // Vérification
            if (fullName.isEmpty() || birthDate.isEmpty()
                    || codeUser.isEmpty() || email.isEmpty() || password.isEmpty()) {

                Toast.makeText(this,
                        "Veuillez remplir tous les champs",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 6) {
                Toast.makeText(this,
                        "Le mot de passe doit contenir au moins 6 caractères",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Création compte Auth
            auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful()) {

                            String userId = auth.getCurrentUser().getUid();

                            User user = new User(
                                    fullName,
                                    birthDate,
                                    codeUser,
                                    email,
                                    role
                            );

                            // Firestore
                            firestore.collection("users")
                                    .document(userId)
                                    .set(user)
                                    .addOnSuccessListener(unused -> {

                                        Toast.makeText(this,
                                                "Compte créé avec succès",
                                                Toast.LENGTH_SHORT).show();

                                        // Redirection selon rôle
                                        if (role.equals("student")) {
                                            startActivity(new Intent(
                                                    RegisterActivity.this,
                                                    StudentLoginActivity.class
                                            ));
                                        } else {
                                            startActivity(new Intent(
                                                    RegisterActivity.this,
                                                    TeacherLoginActivity.class
                                            ));
                                        }

                                        finish();
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(this,
                                                    "Erreur Firestore : " + e.getMessage(),
                                                    Toast.LENGTH_LONG).show()
                                    );

                        } else {
                            Toast.makeText(this,
                                    "Erreur : " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }

                        // Redirection selon rôle
                        if (role.equals("student")) {
                            startActivity(new Intent(
                                    RegisterActivity.this,
                                    StudentLoginActivity.class
                            ));
                        } else {
                            startActivity(new Intent(
                                    RegisterActivity.this,
                                    TeacherLoginActivity.class
                            ));
                        }

                    });
        });
    }

    private void showBirthDatePicker() {

        Calendar calendar = Calendar.getInstance();

        // 🟢 Si une date existe déjà, l'utiliser
        String currentDate = edtBirthDate.getText().toString().trim();
        if (!currentDate.isEmpty()) {
            try {
                String[] parts = currentDate.split("/");
                int day = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]) - 1; // mois commence à 0
                int year = Integer.parseInt(parts[2]);

                calendar.set(year, month, day);
            } catch (Exception ignored) {
                // En cas d’erreur, on garde la date du jour
            }
        }

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, y, m, d) -> {

                    String date = String.format(
                            Locale.getDefault(),
                            "%02d/%02d/%04d",
                            d, m + 1, y
                    );

                    edtBirthDate.setText(date);
                },
                year, month, day
        );

        //Interdire les dates futures (logique naissance)
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());

        dialog.show();
    }



    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
