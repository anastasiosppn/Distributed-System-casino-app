package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.Executors;

public class PlayActivity extends AppCompatActivity {

    String gameName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_play);

        String mode = getIntent().getStringExtra("mode");
        gameName = getIntent().getStringExtra("gameName");
        double minBet = getIntent().getDoubleExtra("minBet", 0);
        double maxBet = getIntent().getDoubleExtra("maxBet", 0);
        String riskLevel = getIntent().getStringExtra("riskLevel");
        float stars = getIntent().getFloatExtra("stars", 0);

        // 1. ΕΜΦΑΝΙΣΗ ΤΟΥ BALANCE ΚΑΤΑ ΤΟ ΑΝΟΙΓΜΑ ΤΗΣ ΟΘΟΝΗΣ
        SharedPreferences prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
        float currentBalance = prefs.getFloat("balance", 0.0f);

        TextView textViewCurrentBalance = findViewById(R.id.textViewCurrentBalance);
        textViewCurrentBalance.setText("Your Balance: " + currentBalance + " €");

        TextView textViewGameName = findViewById(R.id.textViewGameName);
        textViewGameName.setText(gameName);

        TextView textViewRiskLevel = findViewById(R.id.textViewRiskLevel);
        textViewRiskLevel.setText("Risk Level: " + riskLevel);

        TextView textViewMinBet = findViewById(R.id.textViewMinBet);
        textViewMinBet.setText("Min Bet: " + minBet + " €");

        TextView textViewMaxBet = findViewById(R.id.textViewMaxBet);
        textViewMaxBet.setText("Max Bet: " + maxBet + " €");

        RatingBar ratingBar = findViewById(R.id.ratingBar);
        ratingBar.setRating(stars);

        ratingBar.setOnRatingBarChangeListener((ratingBar1, rating, fromUser) -> {
            if (fromUser) {
                int newStars = Math.round(rating);
                review_game(gameName, newStars);
                ratingBar1.setIsIndicator(true);
            }
        });

        Button buttonPlay = findViewById(R.id.buttonPlayGame);
        EditText editTextBet = findViewById(R.id.editTextBet);
        TextView textViewResult = findViewById(R.id.textViewResult);

        if ("review".equals(mode)) {
            editTextBet.setVisibility(View.GONE);
            buttonPlay.setVisibility(View.GONE);
            textViewResult.setVisibility(View.GONE);
        } else {
            buttonPlay.setOnClickListener(v -> {
                String betStr = editTextBet.getText().toString().trim();
                if (betStr.isEmpty()) {
                    Toast.makeText(this, "Please enter a bet amount", Toast.LENGTH_SHORT).show();
                    return;
                }

                double bet = Double.parseDouble(betStr);
                if (bet < minBet || bet > maxBet) {
                    Toast.makeText(this, "Bet must be between " + minBet + " and " + maxBet, Toast.LENGTH_SHORT).show();
                    return;
                }

                // 2. ΕΛΕΓΧΟΣ ΑΝ ΤΟ ΠΟΝΤΑΡΙΣΜΑ ΕΙΝΑΙ ΜΕΓΑΛΥΤΕΡΟ ΑΠΟ ΤΟ ΠΟΡΤΟΦΟΛΙ
                float currentBal = prefs.getFloat("balance", 0.0f);
                if (bet > currentBal) {
                    Toast.makeText(this, "Insufficient funds! You only have " + currentBal + " €", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Περνάμε και το textViewCurrentBalance για να ανανεωθεί μετά το αποτέλεσμα
                playGame(bet, textViewResult, buttonPlay, textViewCurrentBalance);
            });
        }
    }

    private void playGame(double bet, TextView textViewResult, Button buttonPlay, TextView textViewCurrentBalance) {
        buttonPlay.setEnabled(false);

        SharedPreferences prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
        String ip = prefs.getString("ip", "10.0.2.2");
        int port = prefs.getInt("port", 9000);
        String username = prefs.getString("username", "");

        Executors.newSingleThreadExecutor().execute(() -> {
            try (Socket socket = new Socket(ip, port);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

                out.writeObject("PLAY_GAME");
                out.writeObject(username);
                out.writeObject(gameName);
                out.writeDouble(bet);
                out.flush();

                String response = (String) in.readObject();

                if (response.equals("OK")) {
                    double profit = in.readDouble(); // Αυτό είναι το συνολικό ποσό που επιστρέφει το παιχνίδι

                    runOnUiThread(() -> {
                        float currentBal = prefs.getFloat("balance", 0.0f);

                        // Ο σωστός υπολογισμός του υπολοίπου
                        float newBalance = currentBal - (float)bet + (float)profit;




                        if (profit > 0) {
                            textViewResult.setText("You won: " + profit + " €!");
                            textViewResult.setTextColor(0xFF00FF00);
                        } else if (profit <= 0) {
                            textViewResult.setText("You lost: " + Math.abs(bet) + " €");
                            textViewResult.setTextColor(0xFFFF4444);
                        }

                        // Αποθήκευση του νέου υπολοίπου και ανανέωση οθόνης
                        prefs.edit().putFloat("balance", newBalance).apply();
                        textViewCurrentBalance.setText("Your Balance: " + newBalance + " €");

                        buttonPlay.setEnabled(true);
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Connection Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    buttonPlay.setEnabled(true);
                });
            }
        });
    }

    private void review_game(String gameName, int stars) {
        Executors.newSingleThreadExecutor().execute(() -> {
            SharedPreferences prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
            String ip = prefs.getString("ip", "10.0.2.2");
            int port = prefs.getInt("port", 9000);

            try (Socket socket = new Socket(ip, port);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

                out.writeObject("REVIEW_GAME");
                out.writeObject(gameName);
                out.writeObject(stars);
                out.flush();

                String response = (String) in.readObject();
                runOnUiThread(() -> Toast.makeText(PlayActivity.this, "Server: " + response, Toast.LENGTH_SHORT).show());

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(PlayActivity.this, "Review Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }
}