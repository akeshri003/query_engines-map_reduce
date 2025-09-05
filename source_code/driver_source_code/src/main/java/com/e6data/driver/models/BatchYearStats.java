package com.e6data.driver.models;

/**
 * Final aggregated statistics for a batch year
 * Used for generating the output.txt file
 */
public class BatchYearStats {
    private final int batchYear;
    private final int minScore;
    private final int maxScore;
    private final int avgScore; // Floor of average

    public BatchYearStats(int batchYear, int minScore, int maxScore, int avgScore) {
        this.batchYear = batchYear;
        this.minScore = minScore;
        this.maxScore = maxScore;
        this.avgScore = avgScore;
    }

    public int getBatchYear() {
        return batchYear;
    }

    public int getMinScore() {
        return minScore;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public int getAvgScore() {
        return avgScore;
    }

    /**
     * Format for output.txt: batch_year,min_score,max_score,avg_score
     */
    public String toOutputFormat() {
        return String.format("%d,%d,%d,%d", batchYear, minScore, maxScore, avgScore);
    }

    @Override
    public String toString() {
        return "BatchYearStats{" +
                "batchYear=" + batchYear +
                ", minScore=" + minScore +
                ", maxScore=" + maxScore +
                ", avgScore=" + avgScore +
                '}';
    }
}