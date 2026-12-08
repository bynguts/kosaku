package com.example.kosku.model;

import java.util.ArrayList;
import java.util.List;

/** A kos seeker's account and preferences (filled in on the Register form). */
public class User {

    private long id;
    private String name;
    private String email;
    private String phone;
    private String city;            // preferred city, e.g. "Jakarta Barat"
    private String kosType;
    private List<String> facilities = new ArrayList<>();
    private long maxBudget;

    public User() { }

    public User(long id, String name, String email, String phone, String city,
                String kosType, List<String> facilities, long maxBudget) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.city = city;
        this.kosType = kosType;
        this.facilities = facilities != null ? facilities : new ArrayList<>();
        this.maxBudget = maxBudget;
    }

    /** First name, for the "Hi, Budi" greeting. */
    public String getFirstName() {
        if (name == null || name.trim().isEmpty()) {
            return "";
        }
        return name.trim().split("\\s+")[0];
    }

    /** Initials for the avatar, e.g. "Budi Santoso" -> "BS". */
    public String getInitials() {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        String initials = parts[0].substring(0, 1);
        if (parts.length > 1) {
            initials += parts[parts.length - 1].substring(0, 1);
        }
        return initials.toUpperCase(java.util.Locale.ROOT);
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getKosType() { return kosType; }
    public void setKosType(String kosType) { this.kosType = kosType; }
    public List<String> getFacilities() { return facilities; }
    public void setFacilities(List<String> facilities) {
        this.facilities = facilities != null ? facilities : new ArrayList<>();
    }
    public long getMaxBudget() { return maxBudget; }
    public void setMaxBudget(long maxBudget) { this.maxBudget = maxBudget; }
}
