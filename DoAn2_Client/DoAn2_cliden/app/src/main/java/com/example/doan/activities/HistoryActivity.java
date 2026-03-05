package com.example.doan.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.doan.R;
import com.example.doan.adapter.HistoryAdapter;
import com.example.doan.model.History;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    private ListView lvHistory;
    private HistoryAdapter adapter;
    private ArrayList<History> historyList;

    private DatabaseReference historyRef;
    private ValueEventListener historyListener;
    private FirebaseAuth auth;

    // Footer
    private LinearLayout btnHome, btnContact, btnHistory, btnHealth, btnHelpLine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // 🦶 Footer setup
        FooterHelper.setupFooter(this, R.id.iconHistory);
        initFooterViews();
        setupFooterNavigation();

        lvHistory = findViewById(R.id.lvHistory);

        // 🟢 Firebase Authentication
        auth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "⚠️ Vui lòng đăng nhập trước!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(HistoryActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // 🟢 Lấy userKey từ displayName hoặc email
        String userKey;
        if (currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()) {
            userKey = currentUser.getDisplayName();
        } else {
            userKey = currentUser.getEmail();
        }

        if (userKey == null) {
            Toast.makeText(this, "❌ Không thể xác định người dùng!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Firebase không cho ký tự "." trong key
        userKey = userKey.replace(".", "_");

        // 🟢 Kết nối Firebase
        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://sos-alert-cc754-default-rtdb.asia-southeast1.firebasedatabase.app/"
        );

        // 🔹 Mỗi user có một danh sách lịch sử riêng
        historyRef = database.getReference("history").child(userKey);

        historyList = new ArrayList<>();
        adapter = new HistoryAdapter(this, historyList);
        lvHistory.setAdapter(adapter);

        // 🟢 Tải lịch sử người dùng hiện tại
        loadHistory();

        // 🧹 Xóa bản ghi khi nhấn giữ
        lvHistory.setOnItemLongClickListener((parent, view, position, id) -> {
            History h = historyList.get(position);
            confirmDeleteHistory(h);
            return true;
        });
    }

    // 🧩 Tải lịch sử realtime từ Firebase (chỉ của user hiện tại)
    private void loadHistory() {
        historyListener = historyRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                historyList.clear();
                for (DataSnapshot s : snapshot.getChildren()) {
                    History h = s.getValue(History.class);
                    if (h != null) historyList.add(h);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(HistoryActivity.this, "❌ Lỗi tải lịch sử: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 🗑️ Xác nhận và xóa bản ghi
    private void confirmDeleteHistory(History h) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa lịch sử")
                .setMessage("Bạn có chắc muốn xóa bản ghi này không?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    if (h.getId() != null) {
                        historyRef.child(h.getId()).removeValue()
                                .addOnSuccessListener(unused ->
                                        Toast.makeText(this, "🗑️ Đã xóa!", Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "❌ Xóa thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                    }
                })
                .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())
                .show();
    }

    // 🧹 Dọn listener khi thoát Activity
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (historyRef != null && historyListener != null)
            historyRef.removeEventListener(historyListener);
    }

    // 🦶 Footer setup
    private void initFooterViews() {
        btnHome = findViewById(R.id.btnHome);
        btnContact = findViewById(R.id.btnContact);
        btnHistory = findViewById(R.id.btnHistory);
        btnHealth = findViewById(R.id.btnHealth);
        btnHelpLine = findViewById(R.id.btnHelpLine);
    }

    private void setupFooterNavigation() {
        btnHome.setOnClickListener(v -> {
            startActivity(new Intent(HistoryActivity.this, MainActivity.class));
            overridePendingTransition(0, 0);
            finish();
        });

        btnContact.setOnClickListener(v -> {
            startActivity(new Intent(HistoryActivity.this, ContactActivity.class));
            overridePendingTransition(0, 0);
            finish();
        });

        // Nếu đang ở HistoryActivity thì không reload lại
        btnHistory.setOnClickListener(v -> { /* Không làm gì */ });

        btnHealth.setOnClickListener(v -> {
            startActivity(new Intent(HistoryActivity.this, HealthActivity.class));
            overridePendingTransition(0, 0);
            finish();
        });

        btnHelpLine.setOnClickListener(v -> {
            startActivity(new Intent(HistoryActivity.this, HelpLinesActivity.class));
            overridePendingTransition(0, 0);
            finish();
        });
    }
}
