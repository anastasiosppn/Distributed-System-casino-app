package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashSet; // Απαραίτητο για το φιλτράρισμα
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import GameShared.Game;

public class ReviewActivity extends AppCompatActivity {

    ListView listView = null;
    ArrayList<Game> games = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_review);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        listView = findViewById(R.id.listViewGame);

        String mode = getIntent().getStringExtra("mode");

        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (parent.getCount() > 0) {
                Game g = games.get(position);
                Intent intent = new Intent(ReviewActivity.this, PlayActivity.class);

                intent.putExtra("mode", mode);
                intent.putExtra("gameName", g.GameName);
                intent.putExtra("minBet", g.MinBet);
                intent.putExtra("maxBet", g.MaxBet);
                intent.putExtra("riskLevel", g.RiskLevel);
                intent.putExtra("stars", (float) g.Stars);
                startActivity(intent);
            }
        });

        // Λήψη παιχνιδιών από τον server αν δεν ήρθαν από την αναζήτηση
        if (!getIntent().hasExtra("games")) {
            ExecutorService executor = Executors.newSingleThreadExecutor();
            executor.execute(() -> {
                Socket socket = null;
                ObjectOutputStream out = null;
                ObjectInputStream in = null;
                try {
                    SharedPreferences sharedPreferences = getSharedPreferences("AppSettings", MODE_PRIVATE);
                    String ip = sharedPreferences.getString("ip", "10.0.2.2");
                    int port = sharedPreferences.getInt("port", 9000);
                    socket = new Socket(ip, port);

                    out = new ObjectOutputStream(socket.getOutputStream());
                    in = new ObjectInputStream(socket.getInputStream());

                    out.writeObject("ALL_GAMES");
                    out.flush();

                    ArrayList<Game> response = (ArrayList<Game>) in.readObject();
                    games.addAll(response);

                    // --- ΦΙΛΤΡΑΡΙΣΜΑ ΔΙΠΛΟΤΥΠΩΝ ΠΡΙΝ ΤΗΝ ΕΜΦΑΝΙΣΗ ---
                    removeDuplicates(games);

                    String[] listData = new String[games.size()];
                    for (int i = 0; i < games.size(); i++) {
                        listData[i] = games.get(i).GameName;
                    }

                    runOnUiThread(() -> {
                        if (listData.length == 0) {
                            Toast.makeText(ReviewActivity.this, "No games available", Toast.LENGTH_SHORT).show();
                        } else {
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(ReviewActivity.this, android.R.layout.simple_list_item_1, listData);
                            listView.setAdapter(adapter);
                        }
                    });

                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(ReviewActivity.this, "Server error", Toast.LENGTH_SHORT).show());
                    e.printStackTrace();
                } finally {
                    try {
                        if (in != null) in.close();
                        if (out != null) out.close();
                        if (socket != null) socket.close();
                    } catch (Exception ignored) {}
                }
            });
            executor.shutdown();
        } else {
            // Αν η λίστα ήρθε από το SearchActivity
            games = (ArrayList<Game>) getIntent().getSerializableExtra("games");

            // --- ΦΙΛΤΡΑΡΙΣΜΑ ΔΙΠΛΟΤΥΠΩΝ ΚΑΙ ΕΔΩ ---
            removeDuplicates(games);

            String[] listData = new String[games.size()];
            for (int i = 0; i < games.size(); i++) {
                listData[i] = games.get(i).GameName;
            }

            if (listData.length > 0) {
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listData);
                listView.setAdapter(adapter);
            } else {
                Toast.makeText(this, "No results", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // --- ΒΟΗΘΗΤΙΚΗ ΜΕΘΟΔΟΣ ΓΙΑ ΚΑΘΑΡΙΣΜΟ ΤΗΣ ΛΙΣΤΑΣ ---
    private void removeDuplicates(ArrayList<Game> list) {
        ArrayList<Game> uniqueList = new ArrayList<>();
        HashSet<String> seenNames = new HashSet<>();

        for (Game g : list) {
            // Αν το όνομα του παιχνιδιού ΔΕΝ υπάρχει ήδη στο HashSet, το κρατάμε
            if (!seenNames.contains(g.GameName)) {
                seenNames.add(g.GameName);
                uniqueList.add(g);
            }
        }

        // Αδειάζουμε την αρχική λίστα και βάζουμε μόνο τα μοναδικά
        list.clear();
        list.addAll(uniqueList);
    }
}