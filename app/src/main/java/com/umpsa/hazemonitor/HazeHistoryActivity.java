package com.umpsa.hazemonitor;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HazeHistoryActivity extends AppCompatActivity {

    private static final String DB_URL = "https://bci3363-hazeapp-default-rtdb.asia-southeast1.firebasedatabase.app";

    private RecyclerView rvHazeHistory;
    private TextView tvEmptyHistory;
    private Button btnHistoryBack;

    private List<HazeRecord> recordList;
    private HazeHistoryAdapter adapter;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_haze_history);

        rvHazeHistory = findViewById(R.id.rvHazeHistory);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);
        btnHistoryBack = findViewById(R.id.btnHistoryBack);

        rvHazeHistory.setLayoutManager(new LinearLayoutManager(this));
        recordList = new ArrayList<>();
        adapter = new HazeHistoryAdapter(recordList);
        rvHazeHistory.setAdapter(adapter);

        btnHistoryBack.setOnClickListener(v -> finish());

        databaseReference = FirebaseDatabase.getInstance(DB_URL).getReference("HazeRecords");
        loadHistory();
    }

    private void loadHistory() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                recordList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    HazeRecord record = child.getValue(HazeRecord.class);
                    if (record != null) {
                        recordList.add(record);
                    }
                }
                Collections.reverse(recordList);
                adapter.notifyDataSetChanged();

                tvEmptyHistory.setVisibility(recordList.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(HazeHistoryActivity.this,
                        "Failed to load history: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}