package com.example.qrcodeattendance.events;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qrcodeattendance.MainActivity;
import com.example.qrcodeattendance.R;
import com.example.qrcodeattendance.auth.TeacherLoginActivity;
import com.example.qrcodeattendance.models.Event;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class EventsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    Button btnCreateEvent, btnLogout;
    ArrayList<Event> events;
    EventAdapter adapter;
    FirebaseFirestore db;

    ActivityResultLauncher<Intent> createEventLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_events);

        recyclerView = findViewById(R.id.recyclerEvents);
        btnCreateEvent = findViewById(R.id.btnCreateEvent);
        btnLogout = findViewById(R.id.btnLogoutT);

        events = new ArrayList<>();
        adapter = new EventAdapter(this, events);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        loadEvents();

        createEventLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    if (result.getResultCode() != RESULT_OK || result.getData() == null)
                        return;

                    FirebaseAuth auth = FirebaseAuth.getInstance();
                    if (auth.getCurrentUser() == null) return;

                    String uid = auth.getCurrentUser().getUid();

                    FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(uid)
                            .get()
                            .addOnSuccessListener(doc -> {

                                Event event = new Event(
                                        result.getData().getStringExtra("name"),
                                        result.getData().getStringExtra("date"),
                                        result.getData().getStringExtra("startTime"),
                                        result.getData().getStringExtra("endTime"),
                                        result.getData().getStringExtra("location"),
                                        result.getData().getStringExtra("qrHash"),
                                        uid,
                                        doc.getString("fullName")
                                );

                                db.collection("events")
                                        .add(event)
                                        .addOnSuccessListener(ref -> {
                                            Toast.makeText(this,
                                                    "Événement créé",
                                                    Toast.LENGTH_SHORT).show();
                                        });
                            });
                });

        btnCreateEvent.setOnClickListener(v ->
                createEventLauncher.launch(
                        new Intent(this, CreateEventActivity.class))
        );

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        });
    }

    private void loadEvents() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(this, TeacherLoginActivity.class));
            finish();
            return;
        }

        db.collection("events")
                .whereEqualTo("createdBy", auth.getCurrentUser().getUid())
                .addSnapshotListener((snapshots, e) -> {
                    events.clear();
                    if (snapshots != null) {
                        snapshots.forEach(doc -> {
                            Event event = doc.toObject(Event.class);
                            event.setId(doc.getId());
                            events.add(event);
                        });
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}
