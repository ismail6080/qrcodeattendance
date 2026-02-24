package com.example.qrcodeattendance.events;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.qrcodeattendance.MainActivity;
import com.example.qrcodeattendance.R;
import com.example.qrcodeattendance.eventmembers.EventMembersActivity;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class EventDetailsActivity extends AppCompatActivity {

    TextView txtName, txtDate, txtTime, txtLocation;
    ImageView qrEvent;
    Button buttonMembers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Détails de la séance");
        }

        txtName = findViewById(R.id.txtName);
        txtDate = findViewById(R.id.txtDate);
        txtTime = findViewById(R.id.txtTime);
        txtLocation = findViewById(R.id.txtLocation);
        qrEvent = findViewById(R.id.qrEvent);
        buttonMembers = findViewById(R.id.buttonMembers);

        Intent intent = getIntent();
        String name = intent.getStringExtra("name");
        String date = intent.getStringExtra("date");
        String startTime = intent.getStringExtra("startTime");
        String endTime = intent.getStringExtra("endTime");
        String location = intent.getStringExtra("location");
        String qrHash = intent.getStringExtra("qrHash");

        // Affichage
        txtName.setText(name);
        txtDate.setText("Date : " + date);
        txtTime.setText("Horaire : " + startTime + " - " + endTime);
        txtLocation.setText("Salle : " + location);

        // Génération du QR Code
        generateQrCode(qrHash);

        // Voir les membres
        String eventId = getIntent().getStringExtra("eventId");

        buttonMembers.setOnClickListener(v -> {
            Intent i = new Intent(this, EventMembersActivity.class);
            i.putExtra("eventId", eventId);
            startActivity(i);
        });

    }

    // QR Code à partir du hash
    private void generateQrCode(String data) {
        try {
            MultiFormatWriter writer = new MultiFormatWriter();
            BitMatrix matrix = writer.encode(data, BarcodeFormat.QR_CODE, 600, 600);
            BarcodeEncoder encoder = new BarcodeEncoder();
            Bitmap bitmap = encoder.createBitmap(matrix);
            qrEvent.setImageBitmap(bitmap);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
