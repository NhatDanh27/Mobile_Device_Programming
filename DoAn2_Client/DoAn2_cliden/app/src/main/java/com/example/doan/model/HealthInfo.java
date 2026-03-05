package com.example.doan.model;

public class HealthInfo {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String weight;
    private String bloodType;
    private String disease;
    private String allergy;
    private long timestamp; // Dùng để xác định bản ghi mới nhất

    // ⚠️ Bắt buộc: Firebase cần constructor rỗng
    public HealthInfo() { }

    // 🔹 Constructor đầy đủ
    public HealthInfo(String id, String name, String email, String phone,
                      String weight, String bloodType, String disease,
                      String allergy, long timestamp) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.weight = weight;
        this.bloodType = bloodType;
        this.disease = disease;
        this.allergy = allergy;
        this.timestamp = timestamp;
    }

    // 🔹 Getter / Setter
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getWeight() { return weight; }
    public void setWeight(String weight) { this.weight = weight; }

    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }

    public String getDisease() { return disease; }
    public void setDisease(String disease) { this.disease = disease; }

    public String getAllergy() { return allergy; }
    public void setAllergy(String allergy) { this.allergy = allergy; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
