package com.example.doan.model;

public class HelpLine {
    private String name;
    private String phone;
    private String website;
    private int imageResId; // ✅ thêm để lưu ảnh

    public HelpLine(String name, String phone, String website, int imageResId) {
        this.name = name;
        this.phone = phone;
        this.website = website;
        this.imageResId = imageResId; // ✅ nhận ảnh
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getWebsite() { return website; }
    public int getImageResId() { return imageResId; } // ✅ lấy ảnh
}
