package com.e6data.engine.models;

import java.io.*;
import java.util.*;

/**
 * Simple protocol for communication between Driver and Engine
 * Format: JSON-like string messages
 */
public class MessageProtocol {

    /**
     * Serialize Task to string format
     * Format: TASK|file1.csv,file2.csv,file3.csv|schema.csv
     */
    public static String serializeTask(Task task) {
        StringBuilder sb = new StringBuilder();
        sb.append("TASK|");
        sb.append(String.join(",", task.getCsvFilePaths()));
        sb.append("|");
        sb.append(task.getSchemaPath());
        return sb.toString();
    }

    /**
     * Deserialize string to Task
     */
    public static Task deserializeTask(String message) {
        String[] parts = message.split("\\|");
        if (parts.length != 3 || !parts[0].equals("TASK")) {
            throw new IllegalArgumentException("Invalid task message format");
        }

        String[] filePaths = parts[1].split(",");
        List<String> csvFilePaths = Arrays.asList(filePaths);
        String schemaPath = parts[2];

        return new Task(csvFilePaths, schemaPath);
    }

    /**
     * Serialize TaskResult to string format
     * Format: RESULT|SUCCESS|2019:70,85,1500,20;2020:75,90,1800,24
     * or: RESULT|ERROR|Error message here
     */
    public static String serializeTaskResult(TaskResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("RESULT|");

        if (result.isSuccess()) {
            sb.append("SUCCESS|");

            List<String> batchData = new ArrayList<>();
            for (Map.Entry<Integer, PartialStats> entry : result.getBatchYearStats().entrySet()) {
                int batchYear = entry.getKey();
                PartialStats stats = entry.getValue();

                // Format: batchYear:min,max,sum,count
                String batchInfo = String.format("%d:%d,%d,%d,%d",
                        batchYear, stats.getMinScore(), stats.getMaxScore(),
                        stats.getSumScore(), stats.getCount());
                batchData.add(batchInfo);
            }

            sb.append(String.join(";", batchData));
        } else {
            sb.append("ERROR|");
            sb.append(result.getErrorMessage());
        }

        return sb.toString();
    }

    /**
     * Deserialize string to TaskResult
     */
    public static TaskResult deserializeTaskResult(String message) {
        String[] parts = message.split("\\|", 3);
        if (parts.length < 3 || !parts[0].equals("RESULT")) {
            throw new IllegalArgumentException("Invalid result message format");
        }

        if (parts[1].equals("ERROR")) {
            return new TaskResult(parts[2]);
        }

        if (parts[1].equals("SUCCESS")) {
            Map<Integer, PartialStats> batchStats = new HashMap<>();

            if (!parts[2].isEmpty()) {
                String[] batchEntries = parts[2].split(";");
                for (String batchEntry : batchEntries) {
                    String[] batchParts = batchEntry.split(":");
                    int batchYear = Integer.parseInt(batchParts[0]);

                    String[] statsParts = batchParts[1].split(",");
                    PartialStats stats = new PartialStats();
                    stats.setMinScore(Integer.parseInt(statsParts[0]));
                    stats.setMaxScore(Integer.parseInt(statsParts[1]));
                    stats.setSumScore(Long.parseLong(statsParts[2]));
                    stats.setCount(Integer.parseInt(statsParts[3]));

                    batchStats.put(batchYear, stats);
                }
            }

            return new TaskResult(batchStats);
        }

        throw new IllegalArgumentException("Unknown result status: " + parts[1]);
    }

    /**
     * Send message over socket
     */
    public static void sendMessage(OutputStream out, String message) throws IOException {
        PrintWriter writer = new PrintWriter(out, true);
        writer.println(message);
    }

    /**
     * Receive message from socket
     */
    public static String receiveMessage(InputStream in) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(in));
        return reader.readLine();
    }
}