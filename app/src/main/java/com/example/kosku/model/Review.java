package com.example.kosku.model;

/** A tenant's review of a kos (stored in the reviews table). */
public class Review {

    private long id;
    private long kosId;
    private String author;
    private int rating;
    private String comment;
    private String date; // yyyy-MM-dd

    public Review() { }

    public Review(long id, long kosId, String author, int rating, String comment, String date) {
        this.id = id;
        this.kosId = kosId;
        this.author = author;
        this.rating = rating;
        this.comment = comment;
        this.date = date;
    }

    public long getId() { return id; }
    public long getKosId() { return kosId; }
    public String getAuthor() { return author; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public String getDate() { return date; }

    /** First letter of the author's name, for the round avatar. */
    public String getInitial() {
        return author == null || author.isEmpty() ? "?" : author.substring(0, 1).toUpperCase();
    }
}
