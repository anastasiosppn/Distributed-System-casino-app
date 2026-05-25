package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ClientActionsActivity extends AppCompatActivity {

    // Το δηλώνουμε εδώ πάνω για να το "βλέπουν" όλες οι μέθοδοι της κλάσης
    private TextView textViewBalance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_client_actions);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String username = getIntent().getStringExtra("username");

        // Αν το Intent έχει το deposit (δηλαδή ήρθαμε από το Login), το αποθηκεύουμε.
        // Διαφορετικά δεν πειράζουμε το υπάρχον balance.
        if (getIntent().hasExtra("deposit")) {
            float deposit = getIntent().getFloatExtra("deposit", 0.0f);
            getSharedPreferences("AppSettings", MODE_PRIVATE)
                    .edit()
                    .putString("username", username)
                    .putString("ip", "10.0.2.2")
                    .putInt("port", 9000)
                    .putFloat("balance", deposit)
                    .apply();
        }

        TextView textViewWelcome = findViewById(R.id.textViewWelcome);
        textViewWelcome.setText("Welcome, " + username + "!");

        // Αρχικοποίηση του TextView για το Balance
        textViewBalance = findViewById(R.id.textViewBalance);

        // Κάνουμε το κείμενο να ανοίγει το παράθυρο κατάθεσης όταν το πατάς!
        textViewBalance.setOnClickListener(v -> showAddFundsDialog());

        Button buttonPlay = findViewById(R.id.buttonPlay);
        buttonPlay.setOnClickListener(v -> {
            Intent intent = new Intent(ClientActionsActivity.this, ReviewActivity.class);
            intent.putExtra("mode", "play");
            startActivity(intent);
        });

        Button buttonSearch = findViewById(R.id.buttonSearch);
        buttonSearch.setOnClickListener(v -> {
            Intent intent = new Intent(ClientActionsActivity.this, SearchActivity.class);
            startActivity(intent);
        });

        Button buttonReview = findViewById(R.id.buttonReview);
        buttonReview.setOnClickListener(v -> {
            Intent intent = new Intent(ClientActionsActivity.this, ReviewActivity.class);
            intent.putExtra("mode", "review");
            startActivity(intent);
        });

        Button buttonExit = findViewById(R.id.buttonExit);
        buttonExit.setOnClickListener(v -> finishAffinity());
    }

    // Το onResume τρέχει ΚΑΘΕ ΦΟΡΑ που εμφανίζεται η οθόνη (ακόμα και όταν γυρνάς με το Back)
    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
        float currentBalance = prefs.getFloat("balance", 0.0f);
        // Ενημερώνουμε το UI
        textViewBalance.setText("Balance: " + currentBalance + " €");
    }

    // Η μέθοδος για το παραθυράκι κατάθεσης
    private void showAddFundsDialog() {
        final EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("Enter amount to deposit");
        input.setGravity(android.view.Gravity.CENTER);

        new android.app.AlertDialog.Builder(this)
                .setTitle("Add Funds")
                .setMessage("How much money do you want to deposit to your wallet?")
                .setView(input)
                .setPositiveButton("Deposit", (dialog, which) -> {
                    String amountStr = input.getText().toString().trim();
                    if (!amountStr.isEmpty()) {
                        float depositAmount = Float.parseFloat(amountStr);

                        SharedPreferences prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
                        float currentBalance = prefs.getFloat("balance", 0.0f);
                        float newBalance = currentBalance + depositAmount;

                        // Αποθήκευση νέου υπολοίπου
                        prefs.edit().putFloat("balance", newBalance).apply();

                        // Ανανέωση του TextView επί τόπου
                        textViewBalance.setText("Balance: " + newBalance + " €");
                        Toast.makeText(this, "Successfully deposited " + depositAmount + " €", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}