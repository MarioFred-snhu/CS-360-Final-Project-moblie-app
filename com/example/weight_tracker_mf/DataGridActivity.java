package com.example.weight_tracker_mf;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DataGridActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    Button buttonAddData, buttonSetGoal, buttonClearAll;
    EditText editTextGoalWeight, editTextNewWeight;
    DataAdapter adapter;
    ArrayList<String> mockDataList;
    double goalWeight = 0.0;

    private static final int SMS_PERMISSION_CODE = 100;
    private static final String PREFS = "MyPrefs";
    private static final String KEY_GOAL = "goal";
    private static final String KEY_LIST = "weights";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.data_grid_layout);

        // UI references
        recyclerView = findViewById(R.id.recyclerViewData);
        buttonAddData = findViewById(R.id.buttonAddData);
        buttonSetGoal = findViewById(R.id.buttonSetGoal);
        buttonClearAll = findViewById(R.id.buttonClearAll);
        editTextGoalWeight = findViewById(R.id.editTextGoalWeight);
        editTextNewWeight = findViewById(R.id.editTextNewWeight);

        // Load saved goal weight
        SharedPreferences prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        goalWeight = prefs.getFloat(KEY_GOAL, 0f);

        // Load weight list (simple reloading if needed)
        mockDataList = new ArrayList<>();
        adapter = new DataAdapter(mockDataList, position -> {
            mockDataList.remove(position);
            adapter.notifyItemRemoved(position);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // SMS permission check
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);
        }

        // Set Goal button
        buttonSetGoal.setOnClickListener(v -> {
            String input = editTextGoalWeight.getText().toString().trim();
            if (!input.isEmpty()) {
                goalWeight = Double.parseDouble(input);
                prefs.edit().putFloat(KEY_GOAL, (float) goalWeight).apply();
                Toast.makeText(this, "Goal set to " + goalWeight + " lbs", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Please enter a goal weight.", Toast.LENGTH_SHORT).show();
            }
        });

        // Add Entry button
        buttonAddData.setOnClickListener(v -> {
            String weightInput = editTextNewWeight.getText().toString().trim();
            if (!weightInput.isEmpty()) {
                double newWeight = Double.parseDouble(weightInput);
                String date = new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(new Date());
                String entry = "Weight: " + newWeight + " lbs on " + date;
                mockDataList.add(entry);
                adapter.notifyItemInserted(mockDataList.size() - 1);
                editTextNewWeight.setText("");

                if (goalWeight > 0 && newWeight <= goalWeight) {
                    Toast.makeText(this, "🎯 Goal weight reached!", Toast.LENGTH_LONG).show();
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                            == PackageManager.PERMISSION_GRANTED) {
                        sendSMS();
                    }
                }
            } else {
                Toast.makeText(this, "Please enter today’s weight.", Toast.LENGTH_SHORT).show();
            }
        });

        // Clear All button
        buttonClearAll.setOnClickListener(v -> {
            mockDataList.clear();
            adapter.notifyDataSetChanged();
            editTextGoalWeight.setText("");
            editTextNewWeight.setText("");
            goalWeight = 0.0;
            prefs.edit().clear().apply();
            Toast.makeText(this, "All data cleared.", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE && grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "SMS permission granted.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "SMS permission denied.", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendSMS() {
        Toast.makeText(this, "SMS sent: Goal weight reached!", Toast.LENGTH_SHORT).show();
        /*
        String phoneNumber = "5551234567";
        String message = "You've hit your goal weight!";
        SmsManager smsManager = SmsManager.getDefault();
        smsManager.sendTextMessage(phoneNumber, null, message, null, null);
        */
    }
}