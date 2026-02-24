package com.example.qrcodeattendance.eventmembers;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.qrcodeattendance.R;
import com.example.qrcodeattendance.models.EventMember;
import com.example.qrcodeattendance.models.User;
import com.google.firebase.firestore.FirebaseFirestore;

public class AddMemberActivity extends AppCompatActivity {

    EditText edtCodeUser;
    Button btnAdd;

    FirebaseFirestore db;
    String eventId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_member);

        eventId = getIntent().getStringExtra("eventId");

        if (eventId == null) {
            Toast.makeText(this,
                    "Erreur : eventId manquant",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        edtCodeUser = findViewById(R.id.edtCodeUser);
        btnAdd = findViewById(R.id.btnAddMemberConfirm);

        db = FirebaseFirestore.getInstance();

        btnAdd.setOnClickListener(v -> {

            String codeUser = edtCodeUser.getText().toString().trim();

            if (codeUser.isEmpty()) {
                edtCodeUser.setError("Veuillez saisir le code Massar");
                return;
            }

            db.collection("users")
                    .whereEqualTo("codeUser", codeUser)
                    .whereEqualTo("role", "student")
                    .get()
                    .addOnSuccessListener(query -> {

                        if (query.isEmpty()) {
                            Toast.makeText(this,
                                    "Aucun étudiant trouvé",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        var doc = query.getDocuments().get(0);
                        User user = doc.toObject(User.class);

                        EventMember member = new EventMember(
                                eventId,
                                doc.getId(),
                                user.fullName,
                                "pending"
                        );

                        db.collection("event_members")
                                .add(member)
                                .addOnSuccessListener(r -> {
                                    Toast.makeText(this,
                                            "Étudiant ajouté",
                                            Toast.LENGTH_SHORT).show();
                                    finish();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(this,
                                                "Erreur ajout : " + e.getMessage(),
                                                Toast.LENGTH_LONG).show()
                                );
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Erreur recherche : " + e.getMessage(),
                                    Toast.LENGTH_LONG).show()
                    );
        });
    }
}
