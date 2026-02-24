package com.example.qrcodeattendance.eventmembers;

import android.content.Context;
import android.content.Intent;
import android.view.*;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qrcodeattendance.R;
import com.example.qrcodeattendance.models.EventMember;

import java.util.ArrayList;

public class EventMemberAdapter extends RecyclerView.Adapter<EventMemberAdapter.ViewHolder> {

    Context context;
    ArrayList<EventMember> members;

    public EventMemberAdapter(Context context, ArrayList<EventMember> members) {
        this.context = context;
        this.members = members;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_event_member, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        EventMember member = members.get(position);

        holder.txtName.setText(member.getUserName());
        holder.txtStatus.setText("Statut : " + member.getStatus());

        // 🔥 CLICK → DÉTAILS
        holder.itemView.setOnClickListener(v -> {
            Intent i = new Intent(context, EventMemberDetailsActivity.class);
            i.putExtra("eventId", member.getEventId());
            i.putExtra("userId", member.getUserId());
            i.putExtra("userName", member.getUserName());
            i.putExtra("status", member.getStatus());
            context.startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtName, txtStatus;

        ViewHolder(View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtMemberName);
            txtStatus = itemView.findViewById(R.id.txtMemberStatus);
        }
    }
}
