package com.example.qrcodeattendance.eventmembers;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;

import com.example.qrcodeattendance.R;
import com.example.qrcodeattendance.models.EventMember;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class EventMembersActivity extends AppCompatActivity {

    String eventId;
    ArrayList<EventMember> members = new ArrayList<>();
    EventMemberAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_members);

        eventId = getIntent().getStringExtra("eventId");
        if (eventId == null) {
            finish();
            return;
        }

        RecyclerView rv = findViewById(R.id.recyclerMembers);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EventMemberAdapter(this, members);
        rv.setAdapter(adapter);

        FirebaseFirestore.getInstance()
                .collection("event_members")
                .whereEqualTo("eventId", eventId)
                .addSnapshotListener((snapshots, e) -> {
                    members.clear();
                    if (snapshots != null)
                        snapshots.forEach(d -> members.add(d.toObject(EventMember.class)));
                    adapter.notifyDataSetChanged();
                });

        Button btnAdd = findViewById(R.id.btnAddMember);
        btnAdd.setOnClickListener(v -> {
            Intent i = new Intent(this, AddMemberActivity.class);
            i.putExtra("eventId", eventId);
            startActivity(i);
        });
    }
}
