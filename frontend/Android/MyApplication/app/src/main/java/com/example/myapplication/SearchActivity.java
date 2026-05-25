package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import GameShared.Filter;
import GameShared.Game;


public class SearchActivity extends AppCompatActivity {

    Switch switchByBetLimits,switchByStars, switchRiskLevel;
    Button btnSearchBylimits;
    Button btnSearchByStars;
    Button btnSearchByRiskLevel;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Get views
        switchByBetLimits = findViewById(R.id.switchByBetLimits);
        switchByStars = findViewById(R.id.switchByStars);
        switchRiskLevel = findViewById(R.id.switchRiskLevel);

        btnSearchBylimits = findViewById(R.id.buttonSearchByBetlimits);
        btnSearchByStars = findViewById(R.id.buttonSearchByStars);
        btnSearchByRiskLevel = findViewById(R.id.buttonSearchByRiskLevel);



        // Set listeners for switches
        switchByBetLimits.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                switchByStars.setChecked(false);
                switchRiskLevel.setChecked(false);
                btnSearchBylimits.setEnabled(true);
                btnSearchByStars.setEnabled(false);
                btnSearchByRiskLevel.setEnabled(false);
            } else {
                btnSearchBylimits.setEnabled(false);
            }
        });


        switchByStars.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                switchByBetLimits.setChecked(false);
                switchRiskLevel.setChecked(false);
                btnSearchByStars.setEnabled(true);
                btnSearchBylimits.setEnabled(false);
                btnSearchByRiskLevel.setEnabled(false);
            } else {
                btnSearchByStars.setEnabled(false);
            }
        });

        switchRiskLevel.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                switchByBetLimits.setChecked(false);
                switchByStars.setChecked(false);
                btnSearchByRiskLevel.setEnabled(true);
                btnSearchBylimits.setEnabled(false);
                btnSearchByStars.setEnabled(false);
            } else {
                btnSearchByRiskLevel.setEnabled(false);
            }
        });

        // Set listeners for buttons
        btnSearchBylimits.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Create a new Filter object to store the search criteria
                Filter filter = new Filter();

                // Get reference to the input field for price category
                RadioGroup editTextBetLimits = findViewById(R.id.radioGroupIdBetlimits);

                // Retrieve the text entered by the user in the input field
                int selectedId = editTextBetLimits.getCheckedRadioButtonId();

                if (selectedId == R.id.radioButton010e) {
                    filter.betLimits = 0.1;
                } else if (selectedId == R.id.radioButton1e) {
                    filter.betLimits = 1;
                } else if (selectedId == R.id.radioButton5e) {
                    filter.betLimits = 5;
                }


                // Set the filter criteria based on the user input
                filter.selectedCriteria = "BY_BET_LIMITS"; // Indicate the selected search criteria

                // Call the method to search for games based on the filter criteria
                searchByFilterToMaster(filter);
            }
        });


        btnSearchByStars.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Create a new Filter object to store the search criteria
                Filter filter = new Filter();

                // Get reference to the input field for stars
                SeekBar editTextStars = findViewById(R.id.seekBar);

                // Retrieve the text entered by the user in the input field
                String starsText = editTextStars.getProgress() + ""; // Get the progress of the SeekBar
                if (starsText.isEmpty()) {
                    // Display error message if the stars input field is empty
                    Toast.makeText(SearchActivity.this, "Stars rating is required", Toast.LENGTH_SHORT).show();
                    return; // Exit the method if validation fails
                }


                // Parse the input value to its respective data type
                int stars = Integer.parseInt(starsText);

                // Set the filter criteria based on the user input
                filter.stars = stars;
                filter.selectedCriteria = "BY_STARS"; // Indicate the selected search criteria

                // Call the method to search for games based on the filter criteria
                searchByFilterToMaster(filter);
            }
        });

        btnSearchByRiskLevel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Create a new Filter object to store the search criteria
                Filter filter = new Filter();

                // Get reference to the input field for risk level
                RadioGroup editTextRiskLevel = findViewById(R.id.radioGroupRiskLevel);

                // Retrieve the text entered by the user in the input field
                int selectedId = editTextRiskLevel.getCheckedRadioButtonId();

                if (selectedId == R.id.radioButtonLow) {
                    filter.betRisk = "low";
                } else if (selectedId == R.id.radioButtonMedium) {
                    filter.betRisk = "medium";
                } else if (selectedId == R.id.radioButtonHigh) {
                    filter.betRisk = "high";
                }


                // Set the filter criteria based on the user input
                filter.selectedCriteria = "BY_RISK_LEVEL"; // Indicate the selected search criteria

                // Call the method to search for games based on the filter criteria
                searchByFilterToMaster(filter);
            }
        });
    }

    private void searchByFilterToMaster(Filter filter) {

        Executor executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            Socket socket = null;
            ObjectOutputStream out = null;
            ObjectInputStream in = null;

            try {
                // Establish a connection to the server
                SharedPreferences sharedPreferences = getSharedPreferences("AppSettings", MODE_PRIVATE);
                String ip = sharedPreferences.getString("ip", "10.0.2.2");
                int port = sharedPreferences.getInt("port", 9000);

                socket = new Socket(ip, port);

                // Create output stream to send data to the server
                out = new ObjectOutputStream(socket.getOutputStream());

                // Send the command to the server
                out.writeObject("FILTER_GAMES");

                // Send the filter object to the server
                out.writeObject(filter);

                // Create input stream to receive data from the server
                in = new ObjectInputStream(socket.getInputStream());

                // Read the response from the server
                ArrayList<Game> games = (ArrayList<Game>) in.readObject();

                // Update UI on the main thread
                runOnUiThread(() -> {
                    if (games == null || games.isEmpty()) {
                        Toast.makeText(SearchActivity.this, "No games found matching the filter criteria.", Toast.LENGTH_SHORT).show();
                    }
                    else {

                        Intent intent = new Intent(SearchActivity.this, ReviewActivity.class);
                        intent.putExtra("games", games);
                        intent.putExtra("mode", "play"); // ΠΡΟΣΘΕΣΕ ΑΥΤΟ για να μην είναι null το mode
                        startActivity(intent);
                    }
                });

            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
            } finally {
                try {
                    if (in != null) {
                        in.close();
                    }
                    if (out != null) {
                        out.close();
                    }
                    if (socket != null) {
                        socket.close();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });
    }
}