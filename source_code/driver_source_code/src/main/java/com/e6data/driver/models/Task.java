package com.e6data.driver.models;

import java.util.List;

/**
 * Represents a task sent from Driver to Engine
 * Contains list of CSV files to process
 */
public class Task {
    private List<String> csvFilePaths;
    private String schemaPath;

    // Default constructor for JSON deserialization
    public Task() {}

    public Task(List<String> csvFilePaths, String schemaPath) {
        this.csvFilePaths = csvFilePaths;
        this.schemaPath = schemaPath;
    }

    public List<String> getCsvFilePaths() {
        return csvFilePaths;
    }

    public void setCsvFilePaths(List<String> csvFilePaths) {
        this.csvFilePaths = csvFilePaths;
    }

    public String getSchemaPath() {
        return schemaPath;
    }

    public void setSchemaPath(String schemaPath) {
        this.schemaPath = schemaPath;
    }

    @Override
    public String toString() {
        return "Task{" +
                "csvFilePaths=" + csvFilePaths +
                ", schemaPath='" + schemaPath + '\'' +
                '}';
    }
}