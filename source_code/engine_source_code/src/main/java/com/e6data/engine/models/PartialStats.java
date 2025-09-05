package com.e6data.engine.models;
import com.e6data.engine.utils.*;
/**
 * Holds partial statistics for aggregation
 * Used to accumulate min, max, sum, and count for a batch year
 */
public class PartialStats {
    private int minScore = Integer.MAX_VALUE;
    private int maxScore = Integer.MIN_VALUE;
    private long sumScore = 0;
    private int count = 0;

    public PartialStats() {}

    /**
     * Update statistics with a new score
     */
    public void updateWith(int score) {
        minScore = Math.min(minScore, score);
        maxScore = Math.max(maxScore, score);
        sumScore += score;
        count++;
    }

    /**
     * Merge with another PartialStats object
     */
    public void mergeWith(PartialStats other) {
        if (other.count == 0) return; // Nothing to merge

        minScore = Math.min(minScore, other.minScore);
        maxScore = Math.max(maxScore, other.maxScore);
        sumScore += other.sumScore;
        count += other.count;
    }

    /**
     * Calculate average score (floored)
     */
    public int getAverageScore() {
        if (count == 0) return 0;
        return (int) Math.floor((double) sumScore / count);
    }

    // Getters and setters
    public int getMinScore() {
        return count > 0 ? minScore : 0;
    }

    public void setMinScore(int minScore) {
        this.minScore = minScore;
    }

    public int getMaxScore() {
        return count > 0 ? maxScore : 0;
    }

    public void setMaxScore(int maxScore) {
        this.maxScore = maxScore;
    }

    public long getSumScore() {
        return sumScore;
    }

    public void setSumScore(long sumScore) {
        this.sumScore = sumScore;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "PartialStats{" +
                "min=" + getMinScore() +
                ", max=" + getMaxScore() +
                ", sum=" + sumScore +
                ", count=" + count +
                ", avg=" + getAverageScore() +
                '}';
    }
}