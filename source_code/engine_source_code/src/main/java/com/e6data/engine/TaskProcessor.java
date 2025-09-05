package com.e6data.engine;

import com.e6data.engine.models.*;
import com.e6data.engine.utils.CSVReader;
import java.io.File;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Processes tasks by reading CSV files and computing partial statistics
 */
public class TaskProcessor {

    private final ExecutorService executorService;

    public TaskProcessor() {
        // Use available CPU cores for parallel processing
        // int cpuCores = Runtime.getRuntime().availableProcessors();
        // int ioThreads = Math.max(cpuCores*3, 16);
        int numThreads = Runtime.getRuntime().availableProcessors();
        this.executorService = Executors.newFixedThreadPool(numThreads);
        System.out.println("TaskProcessor initialized with " + numThreads + " threads");
    }

    /**
     * Process a task by reading assigned CSV files and computing statistics
     */
    public TaskResult processTask(Task task) {
        System.out.println("Processing task with " + task.getCsvFilePaths().size() + " files");

        try {
            // Process files in parallel
            List<CompletableFuture<Map<Integer, PartialStats>>> futures = task.getCsvFilePaths().stream()
                    .map(filePath -> CompletableFuture.supplyAsync(() ->
                            processFile(filePath), executorService))
                    .collect(Collectors.toList());

            // Wait for all files to be processed
            List<Map<Integer, PartialStats>> allResults = futures.stream()
                    .map(CompletableFuture::join)
                    .collect(Collectors.toList());

            // Merge results from all files
            Map<Integer, PartialStats> mergedStats = mergeResults(allResults);

            System.out.println("Task completed. Processed batch years: " + mergedStats.keySet());
            return new TaskResult(mergedStats);

        } catch (Exception e) {
            System.err.println("Error processing task: " + e.getMessage());
            e.printStackTrace();
            return new TaskResult("Error processing task: " + e.getMessage());
        }
    }

    /**
     * Process a single CSV file and return statistics per batch year
     */
    private Map<Integer, PartialStats> processFile(String filePath) {
        Map<Integer, PartialStats> batchYearStats = new HashMap<>();

        try {
            System.out.println("Processing file: " + filePath);

            // Check if file exists
            File file = new File(filePath);
            if (!file.exists()) {
                System.err.println("File not found: " + filePath);
                return batchYearStats;
            }

            // Read student scores from CSV
            List<StudentScore> scores = CSVReader.readStudentScoresFast(filePath);
            System.out.println("Read " + scores.size() + " records from " + filePath);

            // Compute statistics for each batch year
            for (StudentScore score : scores) {
                int batchYear = score.getBatchYear();
                int scoreValue = score.getScore();

                batchYearStats.computeIfAbsent(batchYear, k -> new PartialStats())
                        .updateWith(scoreValue);
            }

            System.out.println("File " + filePath + " processed. Found batch years: " + batchYearStats.keySet());

        } catch (Exception e) {
            System.err.println("Error processing file " + filePath + ": " + e.getMessage());
            e.printStackTrace();
        }

        return batchYearStats;
    }

    /**
     * Merge statistics from multiple files
     */
    private Map<Integer, PartialStats> mergeResults(List<Map<Integer, PartialStats>> allResults) {
        Map<Integer, PartialStats> merged = new HashMap<>();

        for (Map<Integer, PartialStats> fileResult : allResults) {
            for (Map.Entry<Integer, PartialStats> entry : fileResult.entrySet()) {
                int batchYear = entry.getKey();
                PartialStats stats = entry.getValue();

                merged.computeIfAbsent(batchYear, k -> new PartialStats())
                        .mergeWith(stats);
            }
        }

        return merged;
    }

    /**
     * Shutdown the executor service
     */
    public void shutdown() {
        executorService.shutdown();
    }
}