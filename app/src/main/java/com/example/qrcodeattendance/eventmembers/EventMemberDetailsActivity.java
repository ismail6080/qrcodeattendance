package com.example.qrcodeattendance.eventmembers;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.qrcodeattendance.R;
import com.google.firebase.firestore.FirebaseFirestore;

public class EventMemberDetailsActivity extends AppCompatActivity {

    TextView txtName, txtBirth, txtCode, txtEmail, txtRole;
    TextView txtStatus, txtEventName;

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_member_details);

        String eventId = getIntent().getStringExtra("eventId");
        String userId = getIntent().getStringExtra("userId");
        String status = getIntent().getStringExtra("status");

        if (eventId == null || userId == null) {
            Toast.makeText(this,
                    "Données manquantes",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Views
        txtName = findViewById(R.id.txtName);
        txtBirth = findViewById(R.id.txtBirth);
        txtCode = findViewById(R.id.txtCode);
        txtEmail = findViewById(R.id.txtEmail);
        txtRole = findViewById(R.id.txtRole);
        txtStatus = findViewById(R.id.txtStatus);
        txtEventName = findViewById(R.id.txtEventName);

        txtStatus.setText("Statut : " + status);

        db = FirebaseFirestore.getInstance();

        loadUserInfo(userId);
        loadEventInfo(eventId);
    }

    // 🔹 Charger infos utilisateur
    private void loadUserInfo(String userId) {

        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;

                    txtName.setText("Nom : " + doc.getString("fullName"));
                    txtBirth.setText("Date de naissance : " + doc.getString("birthDate"));
                    txtCode.setText("Code Massar : " + doc.getString("codeUser"));
                    txtEmail.setText("Email : " + doc.getString("email"));
                    txtRole.setText("Rôle : " + doc.getString("role"));
                });
    }

    // 🔹 Charger infos événement
    private void loadEventInfo(String eventId) {

        db.collection("events")
                .document(eventId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;

                    txtEventName.setText("Séance : " + doc.getString("name"));
                });
    }
}
