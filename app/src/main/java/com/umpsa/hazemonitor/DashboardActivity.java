package com.umpsa.hazemonitor;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;

    private TextView tvWelcomeUser, tvGpsLocation;
    private TextView tvApiScore, tvHazeStatus, tvLatestLocationDate, tvRecommendation;
    private Button btnViewDetails, btnGoRecord, btnGoHistory, btnGoReport;

    private FusedLocationProviderClient fusedLocationClient;
    private DatabaseReference databaseReference;
    private HazeRecord latestRecord;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Initialize UI Views
        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        tvGpsLocation = findViewById(R.id.tvGpsLocation);
        tvApiScore = findViewById(R.id.tvApiScore);
        tvHazeStatus = findViewById(R.id.tvHazeStatus);
        tvLatestLocationDate = findViewById(R.id.tvLatestLocationDate);
        tvRecommendation = findViewById(R.id.tvRecommendation);

        btnViewDetails = findViewById(R.id.btnViewDetails);
        btnGoRecord = findViewById(R.id.btnGoRecord);
        btnGoHistory = findViewById(R.id.btnGoHistory);
        btnGoReport = findViewById(R.id.btnGoReport);

        // Display Logged-in User Name
        SharedPreferences prefs = getSharedPreferences("HazeAppPrefs", MODE_PRIVATE);
        String userName = prefs.getString("userName", "User");
        tvWelcomeUser.setText("Welcome, " + userName);

        // 1. Initialize GPS Sensor
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        fetchCurrentGpsLocation();

        // 2. Listen to Firebase Realtime Database for the latest HazeRecord
        databaseReference = FirebaseDatabase.getInstance("https://bci3363-hazeapp-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("HazeRecords");
        loadLatestHazeReading();

        // 3. View Measurement Details button (Explicit Intent)
        btnViewDetails.setOnClickListener(v -> {
            if (latestRecord != null) {
                Intent intent = new Intent(DashboardActivity.this, HazeHistoryActivity.class);
                intent.putExtra("recordId", latestRecord.getRecordId());
                startActivity(intent);
            } else {
                Toast.makeText(this, "No haze records available yet.", Toast.LENGTH_SHORT).show();
            }
        });

        // 4. Module Navigation Buttons (Explicit Intents)
        btnGoRecord.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, RecordHazeActivity.class)));

        btnGoHistory.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, HazeHistoryActivity.class)));

        btnGoReport.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, HazeReportActivity.class)));
    }

    private void fetchCurrentGpsLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        tvGpsLocation.setText("Fetching live GPS...");

        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        double lat = location.getLatitude();
                        double lon = location.getLongitude();
                        String cityText = "Unknown Area";

                        try {
                            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                            List<Address> addresses = geocoder.getFromLocation(lat, lon, 1);
                            if (addresses != null && !addresses.isEmpty()) {
                                String city = addresses.get(0).getLocality();
                                String state = addresses.get(0).getAdminArea();
                                if (city != null && state != null) {
                                    cityText = city + ", " + state;
                                } else if (state != null) {
                                    cityText = state;
                                }
                            }
                        } catch (Exception e) {
                            cityText = "GPS Active";
                        }

                        tvGpsLocation.setText(String.format(Locale.US, "%s (%.4f, %.4f)", cityText, lat, lon));
                    } else {
                        tvGpsLocation.setText("Unable to get GPS fix. Open Maps once.");
                    }
                })
                .addOnFailureListener(e -> tvGpsLocation.setText("GPS Sensor Error"));
    }

    private void loadLatestHazeReading() {
        databaseReference.limitToLast(1).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        latestRecord = child.getValue(HazeRecord.class);
                    }
                    if (latestRecord != null) {
                        updateDashboardCard(latestRecord);
                    }
                } else {
                    latestRecord = null;
                    tvApiScore.setText("--");
                    tvHazeStatus.setText("No Data Yet");
                    tvHazeStatus.setBackgroundColor(Color.parseColor("#E0E0E0"));
                    tvHazeStatus.setTextColor(Color.parseColor("#212121"));
                    tvLatestLocationDate.setText("Location: - | Date & Time: -");
                    tvRecommendation.setText("Recommendation: Waiting for latest reading...");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DashboardActivity.this, "Database Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateDashboardCard(HazeRecord record) {
        int api = record.getApiReading();
        tvApiScore.setText(String.valueOf(api));
        tvHazeStatus.setText(record.getHazeStatus());
        tvLatestLocationDate.setText(String.format("Location: %s, %s | %s (%s)",
                record.getLocationName(), record.getState(), record.getDate(), record.getTime()));
        tvRecommendation.setText("Recommendation: " + record.getRecommendation());

        // Color-coded DOE API status badge
        if (api <= 50) {
            tvHazeStatus.setBackgroundColor(Color.parseColor("#2E7D32")); // Good - Green
            tvHazeStatus.setTextColor(Color.WHITE);
        } else if (api <= 100) {
            tvHazeStatus.setBackgroundColor(Color.parseColor("#1565C0")); // Moderate - Blue
            tvHazeStatus.setTextColor(Color.WHITE);
        } else if (api <= 200) {
            tvHazeStatus.setBackgroundColor(Color.parseColor("#EF6C00")); // Unhealthy - Orange
            tvHazeStatus.setTextColor(Color.WHITE);
        } else if (api <= 300) {
            tvHazeStatus.setBackgroundColor(Color.parseColor("#C62828")); // Very Unhealthy - Red
            tvHazeStatus.setTextColor(Color.WHITE);
        } else {
            tvHazeStatus.setBackgroundColor(Color.parseColor("#4A148C")); // Hazardous - Purple
            tvHazeStatus.setTextColor(Color.WHITE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchCurrentGpsLocation();
            } else {
                tvGpsLocation.setText("Location permission denied");
            }
        }
    }
}