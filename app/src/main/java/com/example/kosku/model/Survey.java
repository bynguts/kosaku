package com.example.kosku.model;

/** A visit to see a kos before renting (the "surveys" table). */
public class Survey {

    public static final String STATUS_REQUESTED = "REQUESTED";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private long id;
    private long userId;
    private long kosId;
    private String kosName;
    private String kosArea;
    private int kosColorIndex;
    private String date;   // yyyy-MM-dd
    private String time;   // HH:mm
    private String note;
    private String status;

    public boolean isCancelled() { return STATUS_CANCELLED.equals(status); }
    public boolean isConfirmed() { return STATUS_CONFIRMED.equals(status); }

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
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
