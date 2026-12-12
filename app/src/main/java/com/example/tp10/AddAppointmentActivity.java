package com.example.tp10;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tp10.db.DatabaseHelper;
import com.example.tp10.model.Appointment;
import com.example.tp10.network.ApiClient;

public class AddAppointmentActivity extends AppCompatActivity {

    private EditText lastNameInput, firstNameInput, emailInput, phoneInput, ageInput, dateInput;
    private RadioGroup sexRadioGroup;
    private RadioButton radioMale;
    private Button saveAptBtn;
    private DatabaseHelper dbHelper;
    private boolean isCloud = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_appointment);

        dbHelper = new DatabaseHelper(this);
        isCloud = getIntent().getBooleanExtra("is_cloud", false);

        lastNameInput = findViewById(R.id.lastNameInput);
        firstNameInput = findViewById(R.id.firstNameInput);
        emailInput = findViewById(R.id.emailInput);
        phoneInput = findViewById(R.id.phoneInput);
        ageInput = findViewById(R.id.ageInput);
        dateInput = findViewById(R.id.dateInput);
        sexRadioGroup = findViewById(R.id.sexRadioGroup);
        radioMale = findViewById(R.id.radioMale);
        saveAptBtn = findViewById(R.id.saveAptBtn);

        saveAptBtn.setOnClickListener(v -> {
            String lastName = lastNameInput.getText().toString().trim();
            String firstName = firstNameInput.getText().toString().trim();
            String email = emailInput.getText().toString().trim();
            String phone = phoneInput.getText().toString().trim();
            String ageStr = ageInput.getText().toString().trim();
            String date = dateInput.getText().toString().trim();

            if (lastName.isEmpty() || firstName.isEmpty() || ageStr.isEmpty() || date.isEmpty()) {
                Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int age;
            try {
                age = Integer.parseInt(ageStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid age", Toast.LENGTH_SHORT).show();
                return;
            }

            String sex = radioMale.isChecked() ? "Male" : "Female";
            Appointment apt = new Appointment(0, lastName, firstName, email, phone, age, sex, date);

            if (isCloud) {
                ApiClient.addAppointment(apt, new ApiClient.ApiCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean result) {
                        if (result) {
                            Toast.makeText(AddAppointmentActivity.this, "Appointment saved to Cloud", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(AddAppointmentActivity.this, "Failed to save to Cloud", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(AddAppointmentActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                boolean success = dbHelper.addAppointment(lastName, firstName, email, phone, age, sex, date);
                if (success) {
                    Toast.makeText(this, "Appointment saved to SQLite", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Error saving appointment", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
