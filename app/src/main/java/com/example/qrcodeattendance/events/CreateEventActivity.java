package com.example.qrcodeattendance.events;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.qrcodeattendance.R;

import java.time.LocalTime;
import java.util.Calendar;
import java.util.Locale;
import java.util.UUID;

public class CreateEventActivity extends AppCompatActivity {

    EditText edtName, edtDate, edtStartTime, edtEndTime, edtLocation;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_event);

        // Liaison des vues
        edtName = findViewById(R.id.edtName);
        edtDate = findViewById(R.id.edtDate);
        edtStartTime = findViewById(R.id.edtStartTime);
        edtEndTime = findViewById(R.id.edtEndTime);
        edtLocation = findViewById(R.id.edtLocation);
        btnSave = findViewById(R.id.btnSave);

        // Désactiver le clavier (utilisation uniquement via picker)
        edtDate.setFocusable(false);
        edtStartTime.setFocusable(false);
        edtEndTime.setFocusable(false);

        // Sélecteurs de date et d’heure
        edtDate.setOnClickListener(v -> showDatePicker());
        edtStartTime.setOnClickListener(v -> showTimePicker(edtStartTime));
        edtEndTime.setOnClickListener(v -> showTimePicker(edtEndTime));

        // Bouton enregistrer
        btnSave.setOnClickListener(v -> saveEvent());
    }

    // Sélecteur de date avec conservation de la date précédente
    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        // Si une date existe déjà, l'utiliser comme valeur initiale
        String currentDate = edtDate.getText().toString().trim();
        if (!currentDate.isEmpty()) {
            try {
                String[] parts = currentDate.split("/");
                int day = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]) - 1;
                int year = Integer.parseInt(parts[2]);
                calendar.set(year, month, day);
            } catch (Exception ignored) {}
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {

                    String date = String.format(
                            Locale.getDefault(),
                            "%02d/%02d/%04d",
                            dayOfMonth, month + 1, year
                    );

                    edtDate.setText(date);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        // Empêcher la sélection des dates passées
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);

        dialog.show();
    }

    // Sélecteur d’heure avec conservation de l’heure précédente
    private void showTimePicker(EditText target) {

        Calendar calendar = Calendar.getInstance();

        // Si une heure existe déjà, l'utiliser comme valeur initiale
        String currentTime = target.getText().toString().trim();
        if (!currentTime.isEmpty()) {
            try {
                String[] parts = currentTime.split(":");
                int hour = Integer.parseInt(parts[0]);
                int minute = Integer.parseInt(parts[1]);
                calendar.set(Calendar.HOUR_OF_DAY, hour);
                calendar.set(Calendar.MINUTE, minute);
            } catch (Exception ignored) {}
        }

        new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {

                    String time = String.format(
                            Locale.getDefault(),
                            "%02d:%02d",
                            hourOfDay, minute
                    );

                    target.setText(time);
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        ).show();
    }

    // Validation des champs et retour vers EventsActivity
    private void saveEvent() {

        String name = edtName.getText().toString().trim();
        String date = edtDate.getText().toString().trim();
        String startTime = edtStartTime.getText().toString().trim();
        String endTime = edtEndTime.getText().toString().trim();
        String location = edtLocation.getText().toString().trim();

        // Vérification des champs obligatoires
        if (name.isEmpty() || date.isEmpty()
                || startTime.isEmpty() || endTime.isEmpty()
                || location.isEmpty()) {

            Toast.makeText(this,
                    "Veuillez remplir tous les champs",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Vérifier que l’heure de fin est après l’heure de début
        if (LocalTime.parse(endTime).isBefore(LocalTime.parse(startTime))) {
            Toast.makeText(this,
                    "L’heure de fin doit être après l’heure de début",
                    Toast.LENGTH_LONG).show();
            return;
        }

        // Génération d’un hash unique pour le QR Code
        String qrHash = UUID.randomUUID().toString();

        // Retour des données vers EventsActivity
        Intent result = new Intent();
        result.putExtra("name", name);
        result.putExtra("date", date);
        result.putExtra("startTime", startTime);
        result.putExtra("endTime", endTime);
        result.putExtra("location", location);
        result.putExtra("qrHash", qrHash);

        setResult(RESULT_OK, result);
        finish();
    }
}
