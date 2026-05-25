package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Button buttonLogin = findViewById(R.id.buttonLogin);
        EditText editTextUsername = findViewById(R.id.editTextUsername);
        // Πρόσθεσε το reference για το deposit
        EditText editTextDeposit = findViewById(R.id.editTextDeposit);

        buttonLogin.setOnClickListener(v -> {
            String username = editTextUsername.getText().toString().trim();
            String depositStr = editTextDeposit.getText().toString().trim();

            if (username.isEmpty() || depositStr.isEmpty()) {
                Toast.makeText(this, "Please enter a username and your initial deposit", Toast.LENGTH_SHORT).show();
                return;
            }

            // Χρησιμοποιούμε float γιατί τα SharedPreferences στο Android υποστηρίζουν float (όχι double)
            float deposit = Float.parseFloat(depositStr);

            // Πέρνα το username και το deposit στο επόμενο Activity
            Intent intent = new Intent(this, ClientActionsActivity.class);
            intent.putExtra("username", username);
            intent.putExtra("deposit", deposit); // <--- ΝΕΟ
            startActivity(intent);
            finish();
        });
    }
}