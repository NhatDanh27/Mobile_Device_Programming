package com.example.doan.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.doan.R;
import com.example.doan.adapter.ContactAdapter;
import com.example.doan.model.Contact;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.util.ArrayList;

public class ContactActivity extends AppCompatActivity {

    private EditText edtName, edtPhone;
    private Button btnAdd;
    private ListView lvContact;
    private ContactAdapter adapter;
    private ArrayList<Contact> list;
    private DatabaseReference contactRef;
    private ValueEventListener contactListener;
    private FirebaseAuth auth;

    // Footer
    private LinearLayout btnHome, btnContact, btnHistory, btnHealth, btnHelpLine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact);

        // 🦶 Setup footer
        FooterHelper.setupFooter(this, R.id.iconContact);
        initFooterViews();
        setupFooterNavigation();

        // Ánh xạ view
        edtName = findViewById(R.id.edtName);
        edtPhone = findViewById(R.id.edtPhone);
        btnAdd = findViewById(R.id.btnAdd);
        lvContact = findViewById(R.id.lvContact);

        auth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "⚠️ Vui lòng đăng nhập trước!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(ContactActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // 🔹 Dùng email làm key, thay dấu '.' bằng '_'
        String emailKey = currentUser.getEmail().replace(".", "_");

        // Kết nối Firebase
        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://sos-alert-cc754-default-rtdb.asia-southeast1.firebasedatabase.app/"
        );

        contactRef = database.getReference("contacts").child(emailKey);

        list = new ArrayList<>();
        adapter = new ContactAdapter(this, list);
        lvContact.setAdapter(adapter);

        loadContacts();

        btnAdd.setOnClickListener(v -> addContact());

        lvContact.setOnItemLongClickListener((parent, view, position, id) -> {
            Contact selectedContact = list.get(position);
            confirmDeleteContact(selectedContact);
            return true;
        });
    }

    private void addContact() {
        String name = edtName.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "⚠️ Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = contactRef.push().getKey();
        if (id == null) {
            Toast.makeText(this, "❌ Lỗi tạo ID liên hệ!", Toast.LENGTH_SHORT).show();
            return;
        }

        Contact contact = new Contact(id, name, phone);

        contactRef.child(id).setValue(contact)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "✅ Đã thêm liên hệ!", Toast.LENGTH_SHORT).show();
                    edtName.setText("");
                    edtPhone.setText("");
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "❌ Lỗi khi thêm liên hệ: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void loadContacts() {
        contactListener = contactRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                list.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Contact contact = data.getValue(Contact.class);
                    if (contact != null) list.add(contact);
                }

                adapter.notifyDataSetChanged();

                if (list.isEmpty()) {
                    Toast.makeText(ContactActivity.this, "📭 Danh bạ trống!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ContactActivity.this,
                        "❌ Lỗi tải danh bạ: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDeleteContact(Contact contact) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa liên hệ")
                .setMessage("Bạn có chắc muốn xóa \"" + contact.getName() + "\" không?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    contactRef.child(contact.getId()).removeValue()
                            .addOnSuccessListener(unused ->
                                    Toast.makeText(this, "🗑️ Đã xóa liên hệ!", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "❌ Xóa thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (contactRef != null && contactListener != null) {
            contactRef.removeEventListener(contactListener);
        }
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
            startActivity(new Intent(ContactActivity.this, MainActivity.class));
            overridePendingTransition(0, 0);
            finish();
        });

        btnContact.setOnClickListener(v -> {});

        btnHistory.setOnClickListener(v -> {
            startActivity(new Intent(ContactActivity.this, HistoryActivity.class));
            overridePendingTransition(0, 0);
            finish();
        });

        btnHealth.setOnClickListener(v -> {
            startActivity(new Intent(ContactActivity.this, HealthActivity.class));
            overridePendingTransition(0, 0);
            finish();
        });

        btnHelpLine.setOnClickListener(v -> {
            startActivity(new Intent(ContactActivity.this, HelpLinesActivity.class));
            overridePendingTransition(0, 0);
            finish();
        });
    }
}
