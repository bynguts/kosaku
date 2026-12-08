package com.example.kosku.model;

/** Pengajuan sewa kos (tabel "bookings"). */
public class Booking {

    public static final String STATUS_PENDING = "MENUNGGU";
    public static final String STATUS_CANCELLED = "DIBATALKAN";

    private long id;
    private long userId;
    private long kosId;
    private String kosName;
    private String kosArea;
    private int kosColorIndex;
    private String startDate;      // format yyyy-MM-dd
    private int durationMonths;
    private String paymentMethod;
    private String note;
    private long totalPrice;
    private String status;
    private String createdAt;

    public Booking() { }

    public boolean isPending() {
        return STATUS_PENDING.equals(status);
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public long getKosId() { return kosId; }
    public void setKosId(long kosId) { this.kosId = kosId; }
    public String getKosName() { return kosName; }
    public void setKosName(String kosName) { this.kosName = kosName; }
    public String getKosArea() { return kosArea; }
    public void setKosArea(String kosArea) { this.kosArea = kosArea; }
    public int getKosColorIndex() { return kosColorIndex; }
    public void setKosColorIndex(int kosColorIndex) { this.kosColorIndex = kosColorIndex; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public int getDurationMonths() { return durationMonths; }
    public void setDurationMonths(int durationMonths) { this.durationMonths = durationMonths; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public long getTotalPrice() { return totalPrice; }
    public void setTotalPrice(long totalPrice) { this.totalPrice = totalPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
