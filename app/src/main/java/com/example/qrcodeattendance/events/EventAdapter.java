package com.example.qrcodeattendance.events;

import android.content.Context;
import android.content.Intent;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qrcodeattendance.R;
import com.example.qrcodeattendance.models.Event;

import java.util.ArrayList;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {

    Context context;
    ArrayList<Event> events;

    public EventAdapter(Context context, ArrayList<Event> events) {
        this.context = context;
        this.events = events;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context)
                .inflate(R.layout.item_event, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Event event = events.get(position);
        holder.txtEventName.setText(event.getName());
        holder.txtResponsible.setText("Créé par : " + event.getCreatedByName());

        holder.itemView.setOnClickListener(v -> {
            Intent i = new Intent(context, EventDetailsActivity.class);
            i.putExtra("eventId", event.getId());
            i.putExtra("name", event.getName());
            i.putExtra("date", event.getDate());
            i.putExtra("startTime", event.getStartTime());
            i.putExtra("endTime", event.getEndTime());
            i.putExtra("location", event.getLocation());
            i.putExtra("qrHash", event.getQrHash());
            context.startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtEventName, txtResponsible;
        ViewHolder(View v) {
            super(v);
            txtEventName = v.findViewById(R.id.txtEventName);
            txtResponsible = v.findViewById(R.id.txtResponsible);
        }
    }
}
