package com.example.qrcodeattendance.attendance;

import android.view.*;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class StudentScansAdapter
        extends RecyclerView.Adapter<StudentScansAdapter.VH> {

    ArrayList<String> data;

    public StudentScansAdapter(ArrayList<String> data) {
        this.data = data;
    }

    @Override
    public VH onCreateViewHolder(ViewGroup p, int v) {
        TextView tv = new TextView(p.getContext());
        tv.setPadding(32, 32, 32, 32);
        return new VH(tv);
    }

    @Override
    public void onBindViewHolder(VH h, int i) {
        h.tv.setText(data.get(i));
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tv;
        VH(View v) { super(v); tv = (TextView) v; }
    }
}
