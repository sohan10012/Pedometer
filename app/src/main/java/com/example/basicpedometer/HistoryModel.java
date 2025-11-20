package com.example.basicpedometer;

/**
 * Simple POJO model for history entry.
 */
public class HistoryModel {
    private String date; // yyyy-MM-dd
    private int steps;

    public HistoryModel(String date, int steps) {
        this.date = date;
        this.steps = steps;
    }

    public String getDate() {
        return date;
    }

    public int getSteps() {
        return steps;
    }
}
