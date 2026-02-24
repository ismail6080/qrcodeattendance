package com.example.qrcodeattendance.attendance;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;

import com.example.qrcodeattendance.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class StudentScansActivity extends AppCompatActivity {

    RecyclerView recycler;
    ArrayList<String> scans = new ArrayList<>();
    StudentScansAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_scans);

        recycler = findViewById(R.id.recyclerScans);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentScansAdapter(scans);
        recycler.setAdapter(adapter);

        loadScans();
    }

    private void loadScans() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore.getInstance()
                .collection("event_members")
                .whereEqualTo("userId", uid)
                .whereEqualTo("status", "present")
                .addSnapshotListener((snapshots, e) -> {
                    scans.clear();
                    if (snapshots != null)
                        snapshots.forEach(d ->
                                scans.add("Séance : " + d.getString("eventId")));
                    adapter.notifyDataSetChanged();
                });
    }
}
