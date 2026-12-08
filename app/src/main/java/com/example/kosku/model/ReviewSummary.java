package com.example.kosku.model;

/** Average scores of every review of one kos (for the Reviews section on Detail). */
public class ReviewSummary {

    public final int count;
    public final double overall;
    public final double cleanliness;
    public final double safety;
    public final double comfort;
    public final double value;

    public ReviewSummary(int count, double overall, double cleanliness, double safety,
                         double comfort, double value) {
        this.count = count;
        this.overall = overall;
        this.cleanliness = cleanliness;
        this.safety = safety;
        this.comfort = comfort;
        this.value = value;
    }
}
