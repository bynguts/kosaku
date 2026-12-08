package com.example.kosku.model;

/** One chat message between a tenant and a kos owner (the "messages" table). */
public class ChatMessage {

    public static final String FROM_USER = "USER";
    public static final String FROM_OWNER = "OWNER";

    private long id;
    private long userId;
    private long kosId;
    private String sender;
    private String body;
    private String sentAt; // yyyy-MM-dd HH:mm:ss

    public ChatMessage() { }

    public ChatMessage(long userId, long kosId, String sender, String body) {
        this.userId = userId;
        this.kosId = kosId;
        this.sender = sender;
        this.body = body;
    }

    public boolean isFromUser() {
        return FROM_USER.equals(sender);
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public long getKosId() { return kosId; }
    public void setKosId(long kosId) { this.kosId = kosId; }
    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public String getSentAt() { return sentAt; }
    public void setSentAt(String sentAt) { this.sentAt = sentAt; }
}
