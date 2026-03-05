package com.example.doan.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doan.R;
import com.example.doan.adapter.HelpLineAdapter;
import com.example.doan.model.HelpLine;

import java.util.ArrayList;
import java.util.List;

public class HelpLinesActivity extends AppCompatActivity {

    private RecyclerView rvHelpLines;
    private List<HelpLine> helpLines;

    private LinearLayout btnHome, btnContact, btnHistory, btnHealth, btnHelpLine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help_lines);

        FooterHelper.setupFooter(this, R.id.iconHelpLine);
        initFooterViews();
        setupFooterNavigation();

        rvHelpLines = findViewById(R.id.rvHelpLines);
        rvHelpLines.setLayoutManager(new LinearLayoutManager(this));

        // ✅ DATA HOTLINE + ẢNH
        helpLines = new ArrayList<>();
        helpLines.add(new HelpLine("Công an Việt Nam", "113", "https://www.mps.gov.vn", R.drawable.logo_cong_an));
        helpLines.add(new HelpLine("Cứu hỏa - PCCC", "114", "https://canhsatpccc.gov.vn", R.drawable.fire));
        helpLines.add(new HelpLine("Cấp cứu Y tế", "115", "https://moh.gov.vn", R.drawable.ambulance));
        helpLines.add(new HelpLine("Hội LHPN Việt Nam", "19001773", "https://hoilhpn.org.vn", R.drawable.women));
        helpLines.add(new HelpLine("UN Women Việt Nam", "02438500100", "https://vietnam.un.org", R.drawable.unwomen));
        helpLines.add(new HelpLine("Cảnh sát Giao thông", "0692302000", "http://www.csgt.vn", R.drawable.traffic));

        HelpLineAdapter adapter = new HelpLineAdapter(this, helpLines);
        rvHelpLines.setAdapter(adapter);
    }

    private void initFooterViews() {
        btnHome = findViewById(R.id.btnHome);
        btnContact = findViewById(R.id.btnContact);
        btnHistory = findViewById(R.id.btnHistory);
        btnHealth = findViewById(R.id.btnHealth);
        btnHelpLine = findViewById(R.id.btnHelpLine);
    }

    private void setupFooterNavigation() {
        btnHome.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            overridePendingTransition(0, 0);
            finish();
        });
        btnContact.setOnClickListener(v -> {
            startActivity(new Intent(this, ContactActivity.class));
            overridePendingTransition(0, 0);
            finish();
        });
        btnHistory.setOnClickListener(v -> {
            startActivity(new Intent(this, HistoryActivity.class));
            overridePendingTransition(0, 0);
            finish();
        });
        btnHealth.setOnClickListener(v -> {
            startActivity(new Intent(this, HealthActivity.class));
            overridePendingTransition(0, 0);
            finish();
        });
        btnHelpLine.setOnClickListener(v -> {
            startActivity(new Intent(this, HelpLinesActivity.class));
            overridePendingTransition(0, 0);
            finish();
        });
    }
}
