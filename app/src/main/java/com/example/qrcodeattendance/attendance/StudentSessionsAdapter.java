package com.example.qrcodeattendance.attendance;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qrcodeattendance.R;
import com.example.qrcodeattendance.models.StudentSession;

import java.util.ArrayList;

public class StudentSessionsAdapter
        extends RecyclerView.Adapter<StudentSessionsAdapter.VH> {

    private final ArrayList<StudentSession> data;

    public StudentSessionsAdapter(ArrayList<StudentSession> data) {
        this.data = data;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student_session, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        StudentSession s = data.get(pos);

        h.txtName.setText(s.getEventName());

        h.txtDate.setText("Date : " + s.getDate());

        h.txtTime.setText("Heure : " + s.getTime());

        h.txtTeacher.setText("Responsable : " + s.getCreatedByName());

        h.txtMembers.setText("Nombre de membres : " + s.getMembersCount());

        h.txtStatus.setText("Statut : " + s.getStatus());

    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {

        TextView txtName, txtDate, txtTime, txtTeacher, txtMembers, txtStatus;

        VH(View v) {
            super(v);
            txtName = v.findViewById(R.id.txtSessionName);
            txtDate = v.findViewById(R.id.txtSessionDate);
            txtTime = v.findViewById(R.id.txtSessionTime);
            txtTeacher = v.findViewById(R.id.txtSessionTeacher);
            txtMembers = v.findViewById(R.id.txtSessionMembers);
            txtStatus = v.findViewById(R.id.txtSessionStatus);
        }
    }
}
