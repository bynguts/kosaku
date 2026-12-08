package com.example.kosku.model;

import java.util.Locale;

/**
 * A tenant's review of a kos (the reviews table): an overall star rating plus four
 * aspects scored 1–5. userId is 0 for the sample reviews that come with the app.
 */
public class Review {

    private long id;
    private long kosId;
    private long userId;
    private String author;
    private int rating;
    private int cleanliness;
    private int safety;
    private int comfort;
    private int value;
    private String comment;
    private String date; // yyyy-MM-dd

    public Review() { }

    /** Overall stars: the rounded average of the four aspects. */
    public static int overallOf(int cleanliness, int safety, int comfort, int value) {
        return Math.round((cleanliness + safety + comfort + value) / 4f);
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getKosId() { return kosId; }
    public void setKosId(long kosId) { this.kosId = kosId; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public int getCleanliness() { return cleanliness; }
    public void setCleanliness(int cleanliness) { this.cleanliness = cleanliness; }
    public int getSafety() { return safety; }
    public void setSafety(int safety) { this.safety = safety; }
    public int getComfort() { return comfort; }
    public void setComfort(int comfort) { this.comfort = comfort; }
    public int getValue() { return value; }
    public void setValue(int value) { this.value = value; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    /** First letter of the author's name, for the round avatar. */
    public String getInitial() {
        return author == null || author.isEmpty() ? "?" : author.substring(0, 1).toUpperCase(Locale.ROOT);
    }
}
