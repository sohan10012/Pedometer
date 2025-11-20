package com.example.basicpedometer;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.graphics.drawable.GradientDrawable;

public class GoalBottomSheet extends Dialog {

    public interface GoalListener { void onGoalSelected(int goal); }

    private final GoalListener listener;

    public GoalBottomSheet(Context ctx, GoalListener listener) {
        super(ctx);
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.bottom_sheet_goal);

        // style the inner background programmatically so no drawable file required
        LinearLayout bg = findViewById(R.id.goalSheetBg);
        if (bg != null) {
            GradientDrawable gd = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0xFFE9D5FF, 0xFFC4B5FD}
            );
            gd.setCornerRadius(24f);
            bg.setBackground(gd);
        }

        Button g5 = findViewById(R.id.goal5k);
        Button g8 = findViewById(R.id.goal8k);
        Button g10 = findViewById(R.id.goal10k);
        Button cancel = findViewById(R.id.cancelGoal);

        if (g5 != null) g5.setOnClickListener(v -> select(5000));
        if (g8 != null) g8.setOnClickListener(v -> select(8000));
        if (g10 != null) g10.setOnClickListener(v -> select(10000));
        if (cancel != null) cancel.setOnClickListener(v -> dismiss());

        Window w = getWindow();
        if (w != null) {
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
            w.setGravity(Gravity.BOTTOM);
            w.setBackgroundDrawableResource(android.R.color.transparent);
        }
    }

    private void select(int g) {
        if (listener != null) listener.onGoalSelected(g);
        dismiss();
    }
}
