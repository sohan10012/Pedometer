package com.example.basicpedometer;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private TextView stepCountText, goalText, streakText, metDaysText, tipText;
    private LinearLayout graphContainer;
    private Button resetBtn, historyBtn, changeGoalBtn;

    private SensorManager sensorManager;
    private Sensor accelerometerSensor;
    private Vibrator vibrator;
    private SharedPreferences prefs;

    private static final String PREFS = "pedometer_prefs";
    private static final String KEY_STEPS = "todaySteps";
    private static final String KEY_DATE = "lastSavedDate";
    private static final String KEY_HISTORY = "history_json";
    private static final String KEY_GOAL = "dailyGoal";

    private int todaySteps = 0;
    private int dailyGoal = 10000;

    private float lastMag = 9.81f;
    private long lastShake = 0;
    private static final float SHAKE_THRESHOLD = 12f;
    private static final long SHAKE_COOLDOWN = 350;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        stepCountText = findViewById(R.id.stepCountText);
        goalText = findViewById(R.id.goalText);
        streakText = findViewById(R.id.streakText);
        metDaysText = findViewById(R.id.metDaysText);
        tipText = findViewById(R.id.tipText);
        graphContainer = findViewById(R.id.graphContainer);

        resetBtn = findViewById(R.id.resetBtn);
        historyBtn = findViewById(R.id.historyBtn);
        changeGoalBtn = findViewById(R.id.changeGoalBtn);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) accelerometerSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        loadState();

        stepCountText.setText(String.valueOf(todaySteps));
        goalText.setText("Goal: " + dailyGoal);
        tipText.setText(TipsManager.getRandomTip());

        resetBtn.setOnClickListener(v -> {
            todaySteps = 0;
            stepCountText.setText("0");
            prefs.edit().putInt(KEY_STEPS, 0).apply();
            drawGraph();
            updateStreak();
        });

        historyBtn.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, HistoryActivity.class)));

        changeGoalBtn.setOnClickListener(v -> {
            GoalBottomSheet sheet = new GoalBottomSheet(MainActivity.this, g -> {
                dailyGoal = g;
                prefs.edit().putInt(KEY_GOAL, g).apply();
                goalText.setText("Goal: " + dailyGoal);
                drawGraph();
                updateStreak();
            });
            sheet.show();
        });

        drawGraph();
        updateStreak();
    }

    private void loadState() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String lastDate = prefs.getString(KEY_DATE, "");
        int saved = prefs.getInt(KEY_STEPS, 0);
        dailyGoal = prefs.getInt(KEY_GOAL, 10000);

        if (!today.equals(lastDate)) {
            if (saved > 0 && lastDate != null && lastDate.length() > 0) {
                appendHistory(lastDate, saved);
            }
            prefs.edit().putString(KEY_DATE, today).putInt(KEY_STEPS, 0).apply();
            todaySteps = 0;
        } else {
            todaySteps = saved;
        }
    }

    private void appendHistory(String date, int steps) {
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_HISTORY, "[]"));
            JSONObject obj = new JSONObject();
            obj.put("date", date);
            obj.put("steps", steps);
            JSONArray newArr = new JSONArray();
            newArr.put(obj);
            for (int i = 0; i < arr.length(); i++) newArr.put(arr.getJSONObject(i));
            prefs.edit().putString(KEY_HISTORY, newArr.toString()).apply();
        } catch (Exception ignored) {}
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometerSensor != null && sensorManager != null) {
            sensorManager.registerListener(this, accelerometerSensor, SensorManager.SENSOR_DELAY_UI);
        }
        stepCountText.setText(String.valueOf(todaySteps));
        drawGraph();
        updateStreak();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) sensorManager.unregisterListener(this);
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        prefs.edit().putInt(KEY_STEPS, todaySteps).putString(KEY_DATE, today).apply();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event == null) return;
        float x = event.values[0], y = event.values[1], z = event.values[2];
        float mag = (float) Math.sqrt(x*x + y*y + z*z);
        float accel = Math.abs(mag - lastMag);
        long now = System.currentTimeMillis();

        if (accel > SHAKE_THRESHOLD && now - lastShake > SHAKE_COOLDOWN) {
            lastShake = now;
            todaySteps++;
            stepCountText.setText(String.valueOf(todaySteps));
            prefs.edit().putInt(KEY_STEPS, todaySteps).apply();
            vibrateShort();
            drawGraph();
            updateStreak();
        }
        lastMag = mag;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }

    private void vibrateShort() {
        if (vibrator == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(25);
        }
    }

    // --------------------------
    // GRAPH (FAKE DATA ONLY)
    // --------------------------
    private void drawGraph() {
        graphContainer.removeAllViews();
        List<Integer> vals = loadFakeGraphData();

        int max = 1;
        for (int v : vals) if (v > max) max = v;

        for (int v : vals) {

            // parent container (fixed 90dp height)
            LinearLayout barContainer = new LinearLayout(this);
            barContainer.setOrientation(LinearLayout.VERTICAL);

            LinearLayout.LayoutParams containerLp =
                    new LinearLayout.LayoutParams(0, (int) dpToPx(90), 1f);

            containerLp.setMargins(8, 0, 8, 0);
            barContainer.setLayoutParams(containerLp);

            // actual bar height
            int heightPx = (int) ((v / (float) max) * dpToPx(80));
            if (heightPx < dpToPx(10)) heightPx = (int) dpToPx(10);

            // spacer (flexible top empty area)
            View spacer = new View(this);
            spacer.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    (int) dpToPx(90) - heightPx
            ));

            // bar (colored)
            View bar = new View(this);
            bar.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    heightPx
            ));
            bar.setBackgroundColor(0xFFBDAFFD);  // lavender

            // add: spacer on top → bar at bottom
            barContainer.addView(spacer);
            barContainer.addView(bar);

            graphContainer.addView(barContainer);
        }
    }


    private List<Integer> loadFakeGraphData() {
        return Arrays.asList(
                3000, 7000, 11000, 5000, 9000, 4000, 6000
        );
    }

    // --------------------------
    // STREAK (FAKE DATA ONLY)
    // --------------------------
    private void updateStreak() {
        List<Integer> fake = loadFakeGraphData();

        int streak = 0;
        int met = 0;

        for (int v : fake) {
            if (v >= dailyGoal) {
                streak++;
                met++;
            }
        }

        streakText.setText("🔥 Streak: " + streak);
        metDaysText.setText("Days met goal: " + met);
    }

    private float dpToPx(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }
}
