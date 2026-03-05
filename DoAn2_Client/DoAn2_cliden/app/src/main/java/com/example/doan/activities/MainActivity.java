package com.example.doan.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;

import com.example.doan.R;
import com.example.doan.model.Contact;
import com.example.doan.model.History;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private Button btnSOS;

    private ImageView iconHome, iconContact, iconHistory, iconHealth, iconHelpLine;
    private LinearLayout btnHome, btnContact, btnHistory, btnHealth, btnHelpLine;

    // Firebase
    private DatabaseReference contactRef, historyRef;
    private ArrayList<Contact> contactList = new ArrayList<>();
    private FirebaseUser currentUser;

    private String userKey; // 🔹 key riêng cho mỗi user

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.start_gradient_color));

        FooterHelper.setupFooter(this, R.id.iconHome);
        initFooterViews();
        setActiveTab(iconHome);
        setupFooterNavigation();

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        btnSOS = findViewById(R.id.btnSOS);

        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://sos-alert-cc754-default-rtdb.asia-southeast1.firebasedatabase.app/"
        );

        contactRef = database.getReference("contacts");
        historyRef = database.getReference("history");

        // 🔹 Lấy user hiện tại
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "⚠️ Vui lòng đăng nhập!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // 🔹 Tạo key riêng cho user theo email hoặc displayName
        if (currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()) {
            userKey = currentUser.getDisplayName();
        } else {
            userKey = currentUser.getEmail();
        }
        userKey = userKey.replace(".", "_");

        // Load danh bạ
        loadContacts();

        // Khởi tạo bản đồ
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null)
            mapFragment.getMapAsync(this);

        // Yêu cầu quyền
        requestPermissionsIfNeeded();

        // Nút SOS
        btnSOS.setOnClickListener(v -> sendSOSForCurrentUser());
    }

    // 🔹 Chỉ load danh bạ của user hiện tại (theo email)
    private void loadContacts() {
        if (currentUser == null) return;

        DatabaseReference userContactsRef = contactRef.child(userKey);

        userContactsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                contactList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Contact contact = child.getValue(Contact.class);
                    if (contact != null) contactList.add(contact);
                }

                if (contactList.isEmpty()) {
                    Toast.makeText(MainActivity.this, "📭 Danh bạ trống!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "❌ Lỗi tải danh bạ: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 🔹 Gửi SOS và ghi lịch sử cho user hiện tại
    private void sendSOSForCurrentUser() {
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (contactList.isEmpty()) {
            Toast.makeText(this, "Danh bạ của bạn trống!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!hasPermissions()) {
            requestPermissionsIfNeeded();
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            String time = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(new Date());
            String locationLink = (location != null)
                    ? "https://www.google.com/maps?q=" + location.getLatitude() + "," + location.getLongitude()
                    : "Không xác định vị trí";
            String message = "⚠️ KHẨN CẤP!\nTôi đang gặp nguy hiểm!\nVị trí: " + locationLink + "\nThời gian: " + time;

            SmsManager smsManager = SmsManager.getDefault();

            // Gửi SMS và gọi cho contact đầu tiên
            Contact first = contactList.get(0);
            sendSMS(first, message, smsManager, time, true, true);
            new Handler(Looper.getMainLooper()).postDelayed(() -> makeCall(first), 500);

            // Gửi SMS cho các contact còn lại
            for (int i = 1; i < contactList.size(); i++) {
                sendSMS(contactList.get(i), message, smsManager, time, true, false);
            }
        });
    }

    // 🔹 Lưu lịch sử theo từng user
    private void sendSMS(Contact contact, String message, SmsManager smsManager, String date, boolean smsStatus, boolean callStatus) {
        try {
            ArrayList<String> parts = smsManager.divideMessage(message);
            smsManager.sendMultipartTextMessage(contact.getPhone(), null, parts, null, null);

            // ✅ Ghi lịch sử vào Firebase theo userKey
            DatabaseReference userHistoryRef = historyRef.child(userKey);
            String id = userHistoryRef.push().getKey();

            if (id != null) {
                History history = new History(id, contact.getName(), contact.getPhone(), message, date, smsStatus, callStatus);
                userHistoryRef.child(id).setValue(history);
            }
        } catch (Exception e) {
            Toast.makeText(this, "❌ Gửi SMS thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void makeCall(Contact contact) {
        Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + contact.getPhone()));
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                == PackageManager.PERMISSION_GRANTED) {
            startActivity(intent);
        }
    }

    private boolean hasPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermissionsIfNeeded() {
        ArrayList<String> permissionsNeeded = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED)
            permissionsNeeded.add(Manifest.permission.SEND_SMS);
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED)
            permissionsNeeded.add(Manifest.permission.CALL_PHONE);
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)
            permissionsNeeded.add(Manifest.permission.ACCESS_FINE_LOCATION);

        if (!permissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this, permissionsNeeded.toArray(new String[0]), 1);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);

        if (hasLocationPermission()) {
            try {
                mMap.setMyLocationEnabled(true);
                showUserLocation();
            } catch (SecurityException e) {
                Toast.makeText(this, "Không thể bật GPS", Toast.LENGTH_SHORT).show();
            }
        } else {
            requestPermissionsIfNeeded();
        }
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void showUserLocation() {
        if (!hasLocationPermission()) return;
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        LatLng current = new LatLng(location.getLatitude(), location.getLongitude());
                        mMap.addMarker(new MarkerOptions().position(current).title("Vị trí hiện tại"));
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(current, 16));
                    }
                });
    }

    // Footer
    private void initFooterViews() {
        btnHome = findViewById(R.id.btnHome);
        btnContact = findViewById(R.id.btnContact);
        btnHistory = findViewById(R.id.btnHistory);
        btnHealth = findViewById(R.id.btnHealth);
        btnHelpLine = findViewById(R.id.btnHelpLine);

        iconHome = findViewById(R.id.iconHome);
        iconContact = findViewById(R.id.iconContact);
        iconHistory = findViewById(R.id.iconHistory);
        iconHealth = findViewById(R.id.iconHealth);
        iconHelpLine = findViewById(R.id.iconHelpLine);
    }

    private void setActiveTab(ImageView activeIcon) {
        iconHome.setSelected(false);
        iconContact.setSelected(false);
        iconHistory.setSelected(false);
        iconHealth.setSelected(false);
        iconHelpLine.setSelected(false);
        activeIcon.setSelected(true);
    }

    private void setupFooterNavigation() {
        btnHome.setOnClickListener(v -> { startActivity(new Intent(this, MainActivity.class)); finish(); });
        btnContact.setOnClickListener(v -> { startActivity(new Intent(this, ContactActivity.class)); finish(); });
        btnHistory.setOnClickListener(v -> { startActivity(new Intent(this, HistoryActivity.class)); finish(); });
        btnHealth.setOnClickListener(v -> { startActivity(new Intent(this, HealthActivity.class)); finish(); });
        btnHelpLine.setOnClickListener(v -> { startActivity(new Intent(this, HelpLinesActivity.class)); finish(); });
    }
}
