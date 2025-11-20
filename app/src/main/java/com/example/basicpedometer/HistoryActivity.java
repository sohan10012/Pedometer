package com.example.basicpedometer;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private Button exportBtn, clearBtn;

    private TextView weekTotalTxt, weekAvgTxt, bestDayTxt;

    private List<HistoryModel> historyList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        recyclerView = findViewById(R.id.historyRecycler);
        exportBtn = findViewById(R.id.exportBtn);
        clearBtn = findViewById(R.id.clearBtn);

        weekTotalTxt = findViewById(R.id.analyticsWeekTotal);
        weekAvgTxt = findViewById(R.id.analyticsWeekAvg);
        bestDayTxt = findViewById(R.id.analyticsBestDay);

        // Load fake data
        loadFakeHistory();

        // Setup list
        setupRecycler();

        // Update analytics text
        updateAnalyticsUI();

        // Export button
        exportBtn.setOnClickListener(v -> exportHistory());

        // Clear button (clears fake list)
        clearBtn.setOnClickListener(v -> clearHistory());
    }

    /**
     * Loads fake history values (hardcoded)
     */
    private void loadFakeHistory() {
        historyList = new ArrayList<>();

        historyList.add(new HistoryModel("2025-01-20", 5342));
        historyList.add(new HistoryModel("2025-01-19", 7890));
        historyList.add(new HistoryModel("2025-01-18", 10234));
        historyList.add(new HistoryModel("2025-01-17", 4500));
        historyList.add(new HistoryModel("2025-01-16", 6200));
        historyList.add(new HistoryModel("2025-01-15", 3000));
        historyList.add(new HistoryModel("2025-01-14", 8500));
        historyList.add(new HistoryModel("2025-01-13", 9100));
    }

    /**
     * Setup RecyclerView adapter
     */
    private void setupRecycler() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new HistoryAdapter(historyList));
    }

    /**
     * Updates analytics summary
     */
    private void updateAnalyticsUI() {
        int weekTotal = AnalyticsManager.weeklyTotal(historyList);
        double weekAvg = AnalyticsManager.weeklyAverage(historyList);
        HistoryModel best = AnalyticsManager.bestDay(historyList);

        weekTotalTxt.setText("Week Total: " + weekTotal);
        weekAvgTxt.setText("Week Avg: " + (int) weekAvg);

        if (best != null)
            bestDayTxt.setText("Best Day: " + best.getDate() + " (" + best.getSteps() + ")");
        else
            bestDayTxt.setText("Best Day: -");
    }

    /**
     * Export all history as plain text
     */
    private void exportHistory() {
        if (historyList.isEmpty()) {
            Toast.makeText(this, "Nothing to export", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Step History:\n\n");

        for (HistoryModel m : historyList)
            sb.append(m.getDate()).append(" - ").append(m.getSteps()).append(" steps\n");

        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(i, "Export History"));
    }

    /**
     * Clears the fake list (for testing)
     */
    private void clearHistory() {
        if (historyList.isEmpty()) {
            Toast.makeText(this, "Already empty", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Clear History?")
                .setMessage("This will delete all history shown here.")
                .setPositiveButton("Yes", (dialog, which) -> {
                    historyList.clear();
                    recyclerView.getAdapter().notifyDataSetChanged();

                    weekTotalTxt.setText("Week Total: 0");
                    weekAvgTxt.setText("Week Avg: 0");
                    bestDayTxt.setText("Best Day: -");

                    Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
    }
}
