package com.example.basicpedometer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * AnalyticsManager - small helper to compute analytics from history entries.
 * All methods are static and operate on a List<HistoryModel>.
 */
public class AnalyticsManager {

    public static int weeklyTotal(List<HistoryModel> history) {
        int sum = 0;
        for (int i = 0; i < Math.min(7, history.size()); i++) {
            sum += history.get(i).getSteps();
        }
        return sum;
    }

    public static double weeklyAverage(List<HistoryModel> history) {
        int days = Math.min(7, history.size());
        if (days == 0) return 0.0;
        return (double) weeklyTotal(history) / days;
    }

    public static HistoryModel bestDay(List<HistoryModel> history) {
        if (history.isEmpty()) return null;
        HistoryModel best = history.get(0);
        for (HistoryModel m : history) {
            if (m.getSteps() > best.getSteps()) best = m;
        }
        return best;
    }

    public static HistoryModel worstDay(List<HistoryModel> history) {
        if (history.isEmpty()) return null;
        HistoryModel worst = history.get(0);
        for (HistoryModel m : history) {
            if (m.getSteps() < worst.getSteps()) worst = m;
        }
        return worst;
    }

    public static int lifetimeTotal(List<HistoryModel> history, int todaySteps) {
        int sum = todaySteps;
        for (HistoryModel m : history) sum += m.getSteps();
        return sum;
    }

    // Convert JSONArray-stored history to List<HistoryModel> (expected date-desc order)
    public static List<HistoryModel> fromJsonArrayString(String json) {
        List<HistoryModel> out = new ArrayList<>();
        if (json == null || json.length() == 0) return out;
        try {
            org.json.JSONArray arr = new org.json.JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                org.json.JSONObject obj = arr.getJSONObject(i);
                String date = obj.optString("date", "");
                int steps = obj.optInt("steps", 0);
                out.add(new HistoryModel(date, steps));
            }
        } catch (org.json.JSONException ignored) {}
        return out;
    }

    // Return a shallow copy limited to count elements (safely)
    public static List<HistoryModel> take(List<HistoryModel> list, int count) {
        if (list == null) return new ArrayList<>();
        List<HistoryModel> out = new ArrayList<>();
        for (int i = 0; i < Math.min(count, list.size()); i++) out.add(list.get(i));
        return out;
    }
}
