package com.example.doan.activities;

import android.app.Activity;
import android.content.Intent;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.example.doan.R;

public class FooterHelper {

    public static void setupFooter(Activity activity, int activeIconId) {

        LinearLayout btnHome = activity.findViewById(R.id.btnHome);
        LinearLayout btnContact = activity.findViewById(R.id.btnContact);
        LinearLayout btnHistory = activity.findViewById(R.id.btnHistory);
        LinearLayout btnHealth = activity.findViewById(R.id.btnHealth);

        ImageView iconHome = activity.findViewById(R.id.iconHome);
        ImageView iconContact = activity.findViewById(R.id.iconContact);
        ImageView iconHistory = activity.findViewById(R.id.iconHistory);
        ImageView iconHealth = activity.findViewById(R.id.iconHealth);

        // Reset active
        iconHome.setSelected(false);
        iconContact.setSelected(false);
        iconHistory.setSelected(false);
        iconHealth.setSelected(false);

        // Set tab đang active
        ImageView activeIcon = activity.findViewById(activeIconId);
        if (activeIcon != null) activeIcon.setSelected(true);

        btnHome.setOnClickListener(v -> {
            if (!(activity instanceof MainActivity)) {
                activity.startActivity(new Intent(activity, MainActivity.class));
            }
        });

        btnContact.setOnClickListener(v -> {
            if (!(activity instanceof ContactActivity)) {
                activity.startActivity(new Intent(activity, ContactActivity.class));
            }
        });

        btnHistory.setOnClickListener(v -> {
            if (!(activity instanceof HistoryActivity)) {
                activity.startActivity(new Intent(activity, HistoryActivity.class));
            }
        });

        btnHealth.setOnClickListener(v -> {
            if (!(activity instanceof HealthActivity)) {
                activity.startActivity(new Intent(activity, HealthActivity.class));
            }
        });
    }
}
