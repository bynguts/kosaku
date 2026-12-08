package com.example.kosku.model;

/** One row in Messages: the chat with the owner of one kos and its latest message. */
public class Conversation {

    public long kosId;
    public String kosName;
    public String ownerName;
    public int kosColorIndex;
    public String lastMessage;
    public boolean lastFromUser;
    public String lastSentAt;
    public int unread;
}
