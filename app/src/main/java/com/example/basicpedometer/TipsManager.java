package com.example.basicpedometer;

import java.util.Random;

public class TipsManager {
    private static final String[] TIPS = {
            "💧 Drink water often.",
            "🚶 Walk in short intervals.",
            "🔥 Warm up before long walks.",
            "🍎 Eat a healthy snack after walking.",
            "💤 Sleep well to recover muscles.",
            "🦶 Keep proper posture while walking."
    };

    public static String getRandomTip() {
        return TIPS[new Random().nextInt(TIPS.length)];
    }
}
