package com.example.qrcodeattendance.attendance;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qrcodeattendance.MainActivity;
import com.example.qrcodeattendance.R;
import com.example.qrcodeattendance.models.StudentSession;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class StudentAttendanceActivity extends AppCompatActivity {

    EditText edtSessionCode;
    Button btnValidateCode, btnScanQR, btnLogout;

    FirebaseFirestore db;
    String userId;

    RecyclerView recyclerMySessions;
    ArrayList<StudentSession> mySessions = new ArrayList<>();
    StudentSessionsAdapter adapter;

    // QR Code Launcher
    private ActivityResultLauncher<ScanOptions> qrLauncher =
            registerForActivityResult(new ScanContract(), result -> {

                if (result.getContents() != null) {
                    edtSessionCode.setText(result.getContents());
                    Toast.makeText(this,
                            "QR Code scanné",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this,
                            "Scan annulé",
                            Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_attendance);

        // 🔒 Sécurité session
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // 🔗 Lier les vues
        edtSessionCode = findViewById(R.id.edtSessionCode);
        btnValidateCode = findViewById(R.id.btnValidateCode);
        btnScanQR = findViewById(R.id.btnScanQR);
        btnLogout = findViewById(R.id.btnLogout);

        recyclerMySessions = findViewById(R.id.recyclerMySessions);
        recyclerMySessions.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentSessionsAdapter(mySessions);
        recyclerMySessions.setAdapter(adapter);

        // Charger les séances
        loadMySessions();

        // Valider code
        btnValidateCode.setOnClickListener(v -> {
            String qrHash = edtSessionCode.getText().toString().trim();
            if (qrHash.isEmpty()) {
                Toast.makeText(this,
                        "Scanner ou saisir le QR Code",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            checkSession(qrHash);
        });

        // Scanner QR
        btnScanQR.setOnClickListener(v -> {
            ScanOptions options = new ScanOptions();
            options.setPrompt("Scanner le QR Code de la séance");
            options.setBeepEnabled(true);
            options.setOrientationLocked(true);
            qrLauncher.launch(options);
        });

        //  Logout
        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();

            Toast.makeText(this,
                    "Déconnexion réussie",
                    Toast.LENGTH_SHORT).show();

            Intent i = new Intent(this, MainActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    // Charger les séances de l’étudiant
    private void loadMySessions() {

        db.collection("event_members")
                .whereEqualTo("userId", userId)
                .addSnapshotListener((snapshots, e) -> {

                    mySessions.clear();
                    if (snapshots == null) return;

                    for (var memberDoc : snapshots) {

                        String eventId = memberDoc.getString("eventId");
                        String status = memberDoc.getString("status");

                        db.collection("events")
                                .document(eventId)
                                .get()
                                .addOnSuccessListener(eventDoc -> {

                                    if (!eventDoc.exists()) return;

                                    String name = eventDoc.getString("name");
                                    String date = eventDoc.getString("date");
                                    String start = eventDoc.getString("startTime");
                                    String end = eventDoc.getString("endTime");
                                    String teacher = eventDoc.getString("createdByName");

                                    db.collection("event_members")
                                            .whereEqualTo("eventId", eventId)
                                            .get()
                                            .addOnSuccessListener(membersSnap -> {

                                                int count = membersSnap.size();

                                                mySessions.add(
                                                        new StudentSession(
                                                                eventId,
                                                                name,
                                                                date,
                                                                start,
                                                                end,
                                                                teacher,
                                                                status,
                                                                count
                                                        )
                                                );
                                                adapter.notifyDataSetChanged();
                                            });
                                });
                    }
                });
    }

    // Vérifier séance
    private void checkSession(String qrHash) {

        db.collection("events")
                .whereEqualTo("qrHash", qrHash)
                .get()
                .addOnSuccessListener(events -> {

                    if (events.isEmpty()) {
                        Toast.makeText(this,
                                "Séance invalide",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    var eventDoc = events.getDocuments().get(0);
                    String eventId = eventDoc.getId();

                    String date = eventDoc.getString("date");
                    String startTime = eventDoc.getString("startTime");
                    String endTime = eventDoc.getString("endTime");

                    // Vérifier date
                    if (!LocalDate.now().toString().equals(convertDate(date))) {
                        Toast.makeText(this,
                                "Séance non prévue aujourd’hui",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    // Vérifier heure
                    LocalTime now = LocalTime.now();
                    if (now.isBefore(LocalTime.parse(startTime))
                            || now.isAfter(LocalTime.parse(endTime))) {

                        Toast.makeText(this,
                                "Hors plage horaire",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    markPresence(eventId);
                });
    }

    // Marquer présence
    private void markPresence(String eventId) {

        db.collection("event_members")
                .whereEqualTo("eventId", eventId)
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(query -> {

                    if (query.isEmpty()) {
                        Toast.makeText(this,
                                "Vous n’êtes pas inscrit à cette séance",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    query.getDocuments().get(0)
                            .getReference()
                            .update("status", "present")
                            .addOnSuccessListener(unused ->
                                    Toast.makeText(this,
                                            "Présence enregistrée",
                                            Toast.LENGTH_LONG).show()
                            );
                });
    }

    // 🔄 JJ/MM/AAAA → AAAA-MM-JJ
    private String convertDate(String d) {
        String[] p = d.split("/");
        return p[2] + "-" + p[1] + "-" + p[0];
    }
}
