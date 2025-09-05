package com.e6data.driver;

import com.e6data.driver.models.Task;
import java.io.File;
import java.util.*;

/**
 * Distributes CSV files among multiple engines for parallel processing
 */
public class TaskDistributor {

    /**
     * Discover all CSV files in the dataset directory
     */
    public List<String> discoverCSVFiles(String datasetPath) {
        List<String> csvFiles = new ArrayList<>();

        File datasetDir = new File(datasetPath);
        if (!datasetDir.exists() || !datasetDir.isDirectory()) {
            System.err.println("Dataset directory not found: " + datasetPath);
            return csvFiles;
        }

        File[] files = datasetDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".csv"));
        if (files != null) {
            for (File file : files) {
                // Skip schema file
                if (!file.getName().toLowerCase().contains("schema")) {
                    csvFiles.add(file.getAbsolutePath());
                }
            }
        }

        Collections.sort(csvFiles); // Consistent ordering
        System.out.println("Discovered " + csvFiles.size() + " CSV files");
        return csvFiles;
    }

    /**
     * Find schema file in the dataset directory
     */
    public String findSchemaFile(String datasetPath) {
        File datasetDir = new File(datasetPath);
        if (!datasetDir.exists()) {
            return null;
        }

        File[] schemaFiles = datasetDir.listFiles((dir, name) ->
                name.toLowerCase().contains("schema") && name.toLowerCase().endsWith(".csv"));

        if (schemaFiles != null && schemaFiles.length > 0) {
            return schemaFiles[0].getAbsolutePath();
        }

        return null;
    }

    /**
     * Distribute CSV files among engines using round-robin
     */
    public List<Task> distributeTasks(List<String> csvFiles, String schemaPath, int numEngines) {
        List<Task> tasks = new ArrayList<>();

        // Initialize lists for each engine
        List<List<String>> engineFiles = new ArrayList<>();
        for (int i = 0; i < numEngines; i++) {
            engineFiles.add(new ArrayList<>());
        }

        // Distribute files using round-robin
        for (int i = 0; i < csvFiles.size(); i++) {
            int engineIndex = i % numEngines;
            engineFiles.get(engineIndex).add(csvFiles.get(i));
        }

        // Create tasks
        for (int i = 0; i < numEngines; i++) {
            List<String> files = engineFiles.get(i);
            if (!files.isEmpty()) {
                Task task = new Task(files, schemaPath);
                tasks.add(task);
                System.out.println("Engine " + i + " assigned " + files.size() + " files");
            } else {
                // Create empty task if no files assigned
                Task task = new Task(new ArrayList<>(), schemaPath);
                tasks.add(task);
                System.out.println("Engine " + i + " assigned 0 files");
            }
        }

        return tasks;
    }

    /**
     * Distribute files by trying to balance the file sizes
     * (More sophisticated distribution - optional enhancement)
     */
    public List<Task> distributeTasksBySize(List<String> csvFiles, String schemaPath, int numEngines) {
        // Get file sizes
        List<FileInfo> fileInfos = new ArrayList<>();
        for (String filePath : csvFiles) {
            File file = new File(filePath);
            fileInfos.add(new FileInfo(filePath, file.length()));
        }

        // Sort by size (largest first)
        fileInfos.sort((a, b) -> Long.compare(b.size, a.size));

        // Initialize engine loads
        List<EngineLoad> engineLoads = new ArrayList<>();
        for (int i = 0; i < numEngines; i++) {
            engineLoads.add(new EngineLoad(i));
        }

        // Assign files to engines (greedy approach)
        for (FileInfo fileInfo : fileInfos) {
            // Find engine with minimum load
            EngineLoad minLoadEngine = engineLoads.stream()
                    .min(Comparator.comparingLong(e -> e.totalSize))
                    .orElse(engineLoads.get(0));

            minLoadEngine.addFile(fileInfo.path, fileInfo.size);
        }

        // Create tasks
        List<Task> tasks = new ArrayList<>();
        for (EngineLoad engineLoad : engineLoads) {
            Task task = new Task(engineLoad.files, schemaPath);
            tasks.add(task);
            System.out.println("Engine " + engineLoad.engineId + " assigned " +
                    engineLoad.files.size() + " files (total size: " + engineLoad.totalSize + " bytes)");
        }

        return tasks;
    }

    // Helper classes for size-based distribution
    private static class FileInfo {
        String path;
        long size;

        FileInfo(String path, long size) {
            this.path = path;
            this.size = size;
        }
    }

    private static class EngineLoad {
        int engineId;
        List<String> files = new ArrayList<>();
        long totalSize = 0;

        EngineLoad(int engineId) {
            this.engineId = engineId;
        }

        void addFile(String filePath, long size) {
            files.add(filePath);
            totalSize += size;
        }
    }
}