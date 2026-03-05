package com.example.doan.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.doan.R;
import com.example.doan.model.HealthInfo;
import com.example.doan.model.User;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.UUID;

public class HealthActivity extends AppCompatActivity {

    private static final String TAG = "HealthActivity";

    private EditText editName, editEmail, editPhone, editWeight, editDisease, editAllergy, editBlood;
    private Button btnSave;
    private HealthInfo currentInfo;

    private DatabaseReference healthRef;
    private DatabaseReference usersRef;

    // Footer
    private LinearLayout btnHome, btnContact, btnHistory, btnHealth, btnHelpLine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health);

        // Footer setup
        FooterHelper.setupFooter(this, R.id.iconHealth);
        initFooterViews();
        setupFooterNavigation();

        // Ánh xạ View
        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editPhone = findViewById(R.id.editPhone);
        editWeight = findViewById(R.id.editWeight);
        editDisease = findViewById(R.id.editDisease);
        editAllergy = findViewById(R.id.editAllergy);
        editBlood = findViewById(R.id.editBlood);
        btnSave = findViewById(R.id.btnSave);

        // Lấy email đã lưu khi đăng nhập
        final SharedPreferences prefs = getSharedPreferences("USER_DATA", MODE_PRIVATE);
        final String email = prefs.getString("email", null);

        if (email == null) {
            Toast.makeText(this, "⚠️ Vui lòng đăng nhập trước!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Kết nối Firebase
        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://sos-alert-cc754-default-rtdb.asia-southeast1.firebasedatabase.app/"
        );
        usersRef = database.getReference("Users");
        healthRef = database.getReference("health");

        // Lấy dữ liệu
        loadUserProfile(email);
        loadHealthInfo(email);

        // Sự kiện lưu
        btnSave.setOnClickListener(v -> saveHealthInfo(email));
    }

    // ================== LẤY THÔNG TIN USER ==================
    private void loadUserProfile(String email) {
        usersRef.orderByChild("email").equalTo(email)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (DataSnapshot child : snapshot.getChildren()) {
                                User user = child.getValue(User.class);
                                if (user != null) {
                                    editName.setText(user.getName() != null ? user.getName() : "");
                                    editEmail.setText(user.getEmail());
                                    editPhone.setText(user.getPhone() != null ? user.getPhone() : "");
                                    Log.d(TAG, "✅ User loaded: " + user.getEmail());
                                }
                            }
                        } else {
                            Log.w(TAG, "⚠️ Không tìm thấy user có email: " + email);
                            Toast.makeText(HealthActivity.this, "Không tìm thấy thông tin người dùng!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "loadUserProfile cancelled: " + error.getMessage());
                    }
                });
    }

    // ================== LẤY THÔNG TIN SỨC KHỎE ==================
    private void loadHealthInfo(String email) {
        String userKey = sanitizeEmail(email);

        healthRef.child(userKey)
                .orderByChild("timestamp")
                .limitToLast(1)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (DataSnapshot s : snapshot.getChildren()) {
                                currentInfo = s.getValue(HealthInfo.class);
                                if (currentInfo != null) {
                                    editWeight.setText(currentInfo.getWeight() != null ? currentInfo.getWeight() : "");
                                    editDisease.setText(currentInfo.getDisease() != null ? currentInfo.getDisease() : "");
                                    editAllergy.setText(currentInfo.getAllergy() != null ? currentInfo.getAllergy() : "");
                                    editBlood.setText(currentInfo.getBloodType() != null ? currentInfo.getBloodType() : "");
                                    Log.d(TAG, "✅ Health info loaded for: " + email);
                                }
                            }
                        } else {
                            Log.w(TAG, "⚠️ Không có dữ liệu health cho user: " + email);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "loadHealthInfo cancelled: " + error.getMessage());
                    }
                });
    }

    // ================== LƯU THÔNG TIN SỨC KHỎE ==================
    private void saveHealthInfo(String email) {
        String name = editName.getText().toString().trim();
        String phone = editPhone.getText().toString().trim();
        String weight = editWeight.getText().toString().trim();
        String disease = editDisease.getText().toString().trim();
        String allergy = editAllergy.getText().toString().trim();
        String blood = editBlood.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "⚠️ Vui lòng nhập đủ họ tên và số điện thoại!", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSave.setEnabled(false);

        String userKey = sanitizeEmail(email);
        String id = (currentInfo != null && currentInfo.getId() != null)
                ? currentInfo.getId()
                : UUID.randomUUID().toString();

        long ts = System.currentTimeMillis();
        HealthInfo info = new HealthInfo(id, name, email, phone, weight, blood, disease, allergy, ts);

        healthRef.child(userKey).child(id).setValue(info)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "✅ Đã lưu thông tin sức khỏe!", Toast.LENGTH_SHORT).show();
                    currentInfo = info;
                    btnSave.setEnabled(true);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "❌ Lưu thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnSave.setEnabled(true);
                    Log.e(TAG, "saveHealthInfo failed", e);
                });
    }

    // ================== CHUYỂN EMAIL THÀNH KEY ==================
    private String sanitizeEmail(String email) {
        return email.replace(".", "_")
                .replace("#", "_")
                .replace("$", "_")
                .replace("[", "_")
                .replace("]", "_");
    }

    // ================== FOOTER ==================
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
        btnHealth.setOnClickListener(v -> {}); // đang ở trang này
        btnHelpLine.setOnClickListener(v -> {
            startActivity(new Intent(this, HelpLinesActivity.class));
            overridePendingTransition(0, 0);
            finish();
        });
    }
}
