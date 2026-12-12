package com.example.tp10;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tp10.db.DatabaseHelper;

public class StatisticsActivity extends AppCompatActivity {

    private TextView totalAppointmentsText, avgAgeText, maleCountText, femaleCountText;
    private Button backBtn;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        dbHelper = new DatabaseHelper(this);

        totalAppointmentsText = findViewById(R.id.totalAppointmentsText);
        avgAgeText = findViewById(R.id.avgAgeText);
        maleCountText = findViewById(R.id.maleCountText);
        femaleCountText = findViewById(R.id.femaleCountText);
        backBtn = findViewById(R.id.backBtn);

        int total = dbHelper.getTotalAppointments();
        double avgAge = dbHelper.getAverageAge();
        int males = dbHelper.getMaleCount();
        int females = dbHelper.getFemaleCount();

        totalAppointmentsText.setText("Total Appointments: " + total);
        avgAgeText.setText(String.format("Average Patient Age: %.1f", avgAge));
        maleCountText.setText("Male Patients: " + males);
        femaleCountText.setText("Female Patients: " + females);

        backBtn.setOnClickListener(v -> finish());
    }
}
