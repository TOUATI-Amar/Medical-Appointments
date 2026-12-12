package com.example.tp10;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.example.tp10.db.DatabaseHelper;
import com.example.tp10.model.Appointment;
import com.example.tp10.network.ApiClient;

import java.util.ArrayList;
import java.util.List;

public class AppointmentListActivity extends AppCompatActivity {

    private ListView listViewAppointments;
    private SwitchCompat modeSwitch;
    private Button addAppointmentBtn, statsBtn;
    private DatabaseHelper dbHelper;
    private List<Appointment> appointmentList;
    private ArrayAdapter<Appointment> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment_list);

        dbHelper = new DatabaseHelper(this);

        listViewAppointments = findViewById(R.id.listViewAppointments);
        modeSwitch = findViewById(R.id.modeSwitch);
        addAppointmentBtn = findViewById(R.id.addAppointmentBtn);
        statsBtn = findViewById(R.id.statsBtn);

        appointmentList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, appointmentList);
        listViewAppointments.setAdapter(adapter);

        modeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> loadAppointments());

        listViewAppointments.setOnItemClickListener((parent, view, position, id) -> {
            Appointment apt = appointmentList.get(position);
            // Delete appointment on tap
            if (modeSwitch.isChecked()) {
                ApiClient.deleteAppointment(apt.getId(), new ApiClient.ApiCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean result) {
                        Toast.makeText(AppointmentListActivity.this, "Deleted from Cloud", Toast.LENGTH_SHORT).show();
                        loadAppointments();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(AppointmentListActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                dbHelper.deleteAppointment(apt.getId());
                Toast.makeText(AppointmentListActivity.this, "Deleted from SQLite", Toast.LENGTH_SHORT).show();
                loadAppointments();
            }
        });

        addAppointmentBtn.setOnClickListener(v -> {
            Intent intent = new Intent(AppointmentListActivity.this, AddAppointmentActivity.class);
            intent.putExtra("is_cloud", modeSwitch.isChecked());
            startActivity(intent);
        });

        statsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(AppointmentListActivity.this, StatisticsActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAppointments();
    }

    private void loadAppointments() {
        if (modeSwitch.isChecked()) {
            // Load from Cloud Web Service
            ApiClient.getAppointments(new ApiClient.ApiCallback<List<Appointment>>() {
                @Override
                public void onSuccess(List<Appointment> result) {
                    appointmentList.clear();
                    appointmentList.addAll(result);
                    adapter.notifyDataSetChanged();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(AppointmentListActivity.this, "Cloud Load Error: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Load from local SQLite
            appointmentList.clear();
            appointmentList.addAll(dbHelper.getAllAppointments());
            adapter.notifyDataSetChanged();
        }
    }
}
