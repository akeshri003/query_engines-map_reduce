package com.e6data.driver;

import com.e6data.driver.models.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Aggregates results from multiple engines and generates output.txt
 */
public class ResultAggregator {
    /**
     * Combine results from all engines into final statistics
     */
    public List<BatchYearStats> aggregateResults(List<TaskResult> engineResults) {
        System.out.println("Aggregating results from " + engineResults.size() + " engines");

        // Combine all partial stats by batch year
        Map<Integer, PartialStats> combinedStats = new HashMap<>();

        for (TaskResult result : engineResults) {
            if (!result.isSuccess()) {
                System.err.println("Engine returned error: " + result.getErrorMessage());
                continue;
            }

            Map<Integer, PartialStats> engineStats = result.getBatchYearStats();
            if (engineStats == null) {
                continue;
            }

            for (Map.Entry<Integer, PartialStats> entry : engineStats.entrySet()) {
                int batchYear = entry.getKey();
                PartialStats stats = entry.getValue();

                combinedStats.computeIfAbsent(batchYear, k -> new PartialStats())
                        .mergeWith(stats);
            }
        }

        // Convert to final statistics
        List<BatchYearStats> finalStats = new ArrayList<>();
        for (Map.Entry<Integer, PartialStats> entry : combinedStats.entrySet()) {
            int batchYear = entry.getKey();
            PartialStats stats = entry.getValue();

            if (stats.getCount() > 0) { // Only include batch years with data
                int minScore = stats.getMinScore();
                int maxScore = stats.getMaxScore();
                int avgScore = calculateFlooredAverage(stats.getSumScore(), stats.getCount());

                finalStats.add(new BatchYearStats(batchYear, minScore, maxScore, avgScore));

                System.out.println("Batch " + batchYear + ": min=" + minScore +
                        ", max=" + maxScore + ", avg=" + avgScore + ", count=" + stats.getCount());
            }
        }

        // Sort by batch year (ascending)
        finalStats.sort(Comparator.comparingInt(BatchYearStats::getBatchYear));

        System.out.println("Final aggregation complete. Found " + finalStats.size() + " batch years");
        return finalStats;
    }

    /**
     * Calculate floored average
     */
    private int calculateFlooredAverage(long sumScore, int count) {
        if (count == 0) return 0;
        double average = (double) sumScore / count;
        return (int) Math.floor(average);
    }

    /**
     * Write final results to output.txt
     */
    public void writeOutput(List<BatchYearStats> finalStats, String outputFilePath) {
        try (FileWriter writer = new FileWriter(outputFilePath)) {
            System.out.println("Writing results to " + outputFilePath);

            for (BatchYearStats stats : finalStats) {
                writer.write(stats.toOutputFormat());
                writer.write("\n");
            }

            System.out.println("Output written successfully. " + finalStats.size() + " records.");

        } catch (IOException e) {
            System.err.println("Error writing output file: " + e.getMessage());
            throw new RuntimeException("Failed to write output file", e);
        }
    }

    /**
     * Print summary of results
     */
    public void printSummary(List<BatchYearStats> finalStats) {
        System.out.println("\n=== QUERY RESULTS SUMMARY ===");
        System.out.printf("%-10s %-10s %-10s %-10s%n", "Batch Year", "Min Score", "Max Score", "Avg Score");
        System.out.println("--------------------------------------------");

        for (BatchYearStats stats : finalStats) {
            System.out.printf("%-10d %-10d %-10d %-10d%n",
                    stats.getBatchYear(), stats.getMinScore(),
                    stats.getMaxScore(), stats.getAvgScore());
        }

        System.out.println("============================\n");
    }

    /**
     * Validate that we have meaningful results
     */
    public boolean validateResults(List<BatchYearStats> finalStats) {
        if (finalStats.isEmpty()) {
            System.err.println("No results found! Check if CSV files contain valid data.");
            return false;
        }

        // Check for reasonable data
        for (BatchYearStats stats : finalStats) {
            if (stats.getMinScore() > stats.getMaxScore()) {
                System.err.println("Invalid data: min > max for batch " + stats.getBatchYear());
                return false;
            }

            if (stats.getAvgScore() < stats.getMinScore() || stats.getAvgScore() > stats.getMaxScore()) {
                System.err.println("Invalid data: average out of range for batch " + stats.getBatchYear());
                return false;
            }
        }

        return true;
    }
}