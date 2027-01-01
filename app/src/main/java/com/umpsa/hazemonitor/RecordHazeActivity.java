package com.umpsa.hazemonitor;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RecordHazeActivity extends AppCompatActivity {

    private static final String DB_URL = "https://bci3363-hazeapp-default-rtdb.asia-southeast1.firebasedatabase.app";

    private EditText etLocationName, etState, etApiReading;
    private Button btnSaveReading, btnBackToDashboard;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_record_haze);

        etLocationName = findViewById(R.id.etLocationName);
        etState = findViewById(R.id.etState);
        etApiReading = findViewById(R.id.etApiReading);
        btnSaveReading = findViewById(R.id.btnSaveReading);
        btnBackToDashboard = findViewById(R.id.btnBackToDashboard);

        databaseReference = FirebaseDatabase.getInstance(DB_URL).getReference("HazeRecords");

        btnSaveReading.setOnClickListener(v -> saveHazeRecord());
        btnBackToDashboard.setOnClickListener(v -> finish());
    }

    private void saveHazeRecord() {
        String locationName = etLocationName.getText().toString().trim();
        String state = etState.getText().toString().trim();
        String apiStr = etApiReading.getText().toString().trim();

        if (TextUtils.isEmpty(locationName) || TextUtils.isEmpty(state) || TextUtils.isEmpty(apiStr)) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        int apiReading;
        try {
            apiReading = Integer.parseInt(apiStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number for API Reading.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (apiReading < 0 || apiReading > 500) {
            Toast.makeText(this, "API Reading must be between 0 and 500.", Toast.LENGTH_SHORT).show();
            return;
        }

        String status;
        String recommendation;
        if (apiReading <= 50) {
            status = "Good";
            recommendation = "Low pollution. Safe for all outdoor activities.";
        } else if (apiReading <= 100) {
            status = "Moderate";
            recommendation = "Acceptable air quality. Sensitive groups should pace heavy exertion.";
        } else if (apiReading <= 200) {
            status = "Unhealthy";
            recommendation = "Reduce prolonged outdoor exertion and wear a mask outside.";
        } else if (apiReading <= 300) {
            status = "Very Unhealthy";
            recommendation = "Avoid outdoor activities and keep windows closed.";
        } else {
            status = "Hazardous";
            recommendation = "Stay indoors immediately and run air purifiers if available.";
        }

        String date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        String time = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());

        SharedPreferences prefs = getSharedPreferences("HazeAppPrefs", MODE_PRIVATE);
        String recordedBy = prefs.getString("userName", "User");

        String recordId = databaseReference.push().getKey();
        if (recordId == null) {
            Toast.makeText(this, "Failed to generate record ID.", Toast.LENGTH_SHORT).show();
            return;
        }

        HazeRecord record = new HazeRecord(recordId, locationName, state, apiReading,
                status, recommendation, date, time, recordedBy);

        btnSaveReading.setEnabled(false);
        databaseReference.child(recordId).setValue(record)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Haze reading saved!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSaveReading.setEnabled(true);
                    Toast.makeText(this, "Error saving: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}