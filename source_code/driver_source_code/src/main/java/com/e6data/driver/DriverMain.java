package com.e6data.driver;

import com.e6data.driver.models.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * Main Driver class that orchestrates the distributed query processing
 */
public class DriverMain {

    private static final String DATASET_PATH = "sample_dataset/student_scores";
    private static final String OUTPUT_FILE = "output.txt";
    private static final String ENGINE_HOST = "localhost";

    private final TaskDistributor taskDistributor;
    private final EngineClient engineClient;
    private final ResultAggregator resultAggregator;
    private final ExecutorService executorService;

    public DriverMain() {
        this.taskDistributor = new TaskDistributor();
        this.engineClient = new EngineClient();
        this.resultAggregator = new ResultAggregator();
        this.executorService = Executors.newFixedThreadPool(5); // For parallel engine communication
    }

    /**
     * Main execution method
     */
    public void executeQuery(List<Integer> enginePorts) {
        System.out.println("=== E6Data Distributed Query Engine ===");
        System.out.println("Engine ports: " + enginePorts);
        System.out.println("Dataset path: " + DATASET_PATH);

        try {
            // Step 1: Wait for engines to be ready
            waitForEngines(enginePorts);

            // Step 2: Discover CSV files
            List<String> csvFiles = taskDistributor.discoverCSVFiles(DATASET_PATH);
            if (csvFiles.isEmpty()) {
                System.err.println("No CSV files found in " + DATASET_PATH);
                System.exit(1);
            }
            System.out.println("Found " + csvFiles.size() + " CSV files to process");

            // Step 3: Find schema file
            String schemaPath = taskDistributor.findSchemaFile(DATASET_PATH);
            if (schemaPath == null) {
                System.out.println("Warning: No schema file found, continuing without it");
            }

            // Step 4: Distribute tasks among engines
            List<Task> tasks = taskDistributor.distributeTasks(csvFiles, schemaPath, enginePorts.size());
            System.out.println("Tasks distributed among " + enginePorts.size() + " engines");

            // Step 5: Execute tasks in parallel
            long startTime = System.currentTimeMillis();
            List<TaskResult> results = executeTasksInParallel(enginePorts, tasks);
            long endTime = System.currentTimeMillis();

            System.out.println("All tasks completed in " + (endTime - startTime) + " ms");

            // Step 6: Aggregate results
            List<BatchYearStats> finalStats = resultAggregator.aggregateResults(results);

            // Step 7: Validate and write output
            if (resultAggregator.validateResults(finalStats)) {
                resultAggregator.writeOutput(finalStats, OUTPUT_FILE);
                resultAggregator.printSummary(finalStats);

                System.out.println("Query execution completed successfully!");
                System.out.println("Results written to " + OUTPUT_FILE);
            } else {
                System.err.println("Result validation failed!");
                System.exit(1);
            }

        } catch (Exception e) {
            System.err.println("Query execution failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        } finally {
            executorService.shutdown();
        }
    }

    /**
     * Wait for all engines to be ready
     */
    private void waitForEngines(List<Integer> enginePorts) {
        System.out.println("Checking engine health...");

        int maxRetries = 10;
        int retryDelay = 1000; // 1 second

        for (int port : enginePorts) {
            boolean healthy = false;
            int attempts = 0;

            while (!healthy && attempts < maxRetries) {
                healthy = engineClient.isEngineHealthy(ENGINE_HOST, port);
                if (!healthy) {
                    attempts++;
                    System.out.println("Engine " + port + " not ready, attempt " + attempts + "/" + maxRetries);
                    try {
                        Thread.sleep(retryDelay);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Interrupted while waiting for engines", e);
                    }
                }
            }

            if (!healthy) {
                throw new RuntimeException("Engine " + port + " failed to start after " + maxRetries + " attempts");
            }

            System.out.println("Engine " + port + " is healthy");
        }

        System.out.println("All engines are ready!");
    }

    /**
     * Execute tasks on all engines in parallel
     */
    private List<TaskResult> executeTasksInParallel(List<Integer> enginePorts, List<Task> tasks) {
        System.out.println("Executing tasks on engines in parallel...");

        List<CompletableFuture<TaskResult>> futures = new ArrayList<>();

        for (int i = 0; i < enginePorts.size(); i++) {
            int port = enginePorts.get(i);
            Task task = tasks.get(i);

            CompletableFuture<TaskResult> future = CompletableFuture.supplyAsync(() -> {
                System.out.println("Sending task to engine " + port);
                TaskResult result = engineClient.sendTask(ENGINE_HOST, port, task);
                System.out.println("Task completed on engine " + port);
                return result;
            }, executorService);

            futures.add(future);
        }

        // Wait for all tasks to complete
        List<TaskResult> results = futures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());

        System.out.println("All engine tasks completed");
        return results;
    }

    /**
     * Main entry point
     */
    public static void main(String[] args) {
        if (args.length < 3) {
            System.err.println("Usage: java DriverMain <port1> <port2> <port3>");
            System.err.println("Example: java DriverMain 9001 9002 9003");
            System.exit(1);
        }

        try {
            // Parse engine ports from command line
            List<Integer> enginePorts = new ArrayList<>();
            for (String arg : args) {
                enginePorts.add(Integer.parseInt(arg));
            }

            // Execute the distributed query
            DriverMain driver = new DriverMain();
            driver.executeQuery(enginePorts);

        } catch (NumberFormatException e) {
            System.err.println("Invalid port number in arguments");
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Driver execution failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}