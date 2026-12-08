package com.example.kosku.model;

/**
 * A rental request (the "bookings" table). It moves through these steps:
 * PENDING (sent) → APPROVED (by the owner) → PAID → ACTIVE (moved in).
 * PENDING and APPROVED requests can still be cancelled.
 */
public class Booking {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_PAID = "PAID";
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_CANCELLED = "CANCELLED";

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
    private long deposit;
    private String status;
    private String createdAt;      // yyyy-MM-dd HH:mm:ss
    private String approvedAt;
    private String paidAt;
    private String movedInAt;

    public Booking() { }

    public boolean isPending() { return STATUS_PENDING.equals(status); }
    public boolean isApproved() { return STATUS_APPROVED.equals(status); }
    public boolean isPaid() { return STATUS_PAID.equals(status); }
    public boolean isActive() { return STATUS_ACTIVE.equals(status); }
    public boolean isCancelled() { return STATUS_CANCELLED.equals(status); }

    /** Still waiting for the owner or for payment: the tenant may cancel. */
    public boolean isCancellable() {
        return isPending() || isApproved();
    }

    /** How far the request got: 0 sent, 1 approved, 2 paid, 3 moved in. */
    public int getStep() {
        if (isActive()) return 3;
        if (isPaid()) return 2;
        if (isApproved()) return 1;
        return 0;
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
    public long getDeposit() { return deposit; }
    public void setDeposit(long deposit) { this.deposit = deposit; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getApprovedAt() { return approvedAt; }
    public void setApprovedAt(String approvedAt) { this.approvedAt = approvedAt; }
    public String getPaidAt() { return paidAt; }
    public void setPaidAt(String paidAt) { this.paidAt = paidAt; }
    public String getMovedInAt() { return movedInAt; }
    public void setMovedInAt(String movedInAt) { this.movedInAt = movedInAt; }
}
