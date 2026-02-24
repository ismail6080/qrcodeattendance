package com.example.qrcodeattendance;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.qrcodeattendance.attendance.StudentAttendanceActivity;
import com.example.qrcodeattendance.auth.RegisterActivity;
import com.example.qrcodeattendance.events.EventsActivity;
import com.example.qrcodeattendance.auth.StudentLoginActivity;
import com.example.qrcodeattendance.auth.TeacherLoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    Button btnStudent, btnTeacher;

    FirebaseAuth auth;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // 🔐 Vérifier si l'utilisateur est déjà connecté
        if (auth.getCurrentUser() != null) {

            String uid = auth.getCurrentUser().getUid();

            firestore.collection("users")
                    .document(uid)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {

                        if (!documentSnapshot.exists()) {
                            afficherChoix();
                            return;
                        }

                        String role = documentSnapshot.getString("role");

                        if ("student".equals(role)) {
                            startActivity(new Intent(
                                    MainActivity.this,
                                    StudentAttendanceActivity.class
                            ));
                        } else if ("teacher".equals(role)) {
                            startActivity(new Intent(
                                    MainActivity.this,
                                    EventsActivity.class
                            ));
                        } else {
                            afficherChoix();
                            return;
                        }

                        finish(); // empêche retour vers MainActivity
                    })
                    .addOnFailureListener(e -> afficherChoix());

        } else {
            afficherChoix();
        }
    }

    // Afficher écran avec boutons
    private void afficherChoix() {
        setContentView(R.layout.activity_main);

        btnStudent = findViewById(R.id.btnStudent);
        btnTeacher = findViewById(R.id.btnTeacher);

        btnStudent.setOnClickListener(v -> {
            // Aller vers la liste des séances
            startActivity(new Intent(MainActivity.this, StudentLoginActivity.class));
            finish();
        });

        btnTeacher.setOnClickListener(v -> {
            // Aller vers la liste des séances
            startActivity(new Intent(MainActivity.this, TeacherLoginActivity.class));
            finish();
        });

    }
}
