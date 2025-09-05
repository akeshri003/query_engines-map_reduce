package com.e6data.engine.models;

import java.util.Map;

/**
 * Represents the result returned by an Engine after processing a task
 * Contains partial statistics grouped by batch_year
 */
public class TaskResult {
    private Map<Integer, PartialStats> batchYearStats;
    private boolean success;
    private String errorMessage;

    // Default constructor for JSON deserialization
    public TaskResult() {}

    public TaskResult(Map<Integer, PartialStats> batchYearStats) {
        this.batchYearStats = batchYearStats;
        this.success = true;
    }

    public TaskResult(String errorMessage) {
        this.errorMessage = errorMessage;
        this.success = false;
    }

    public Map<Integer, PartialStats> getBatchYearStats() {
        return batchYearStats;
    }

    public void setBatchYearStats(Map<Integer, PartialStats> batchYearStats) {
        this.batchYearStats = batchYearStats;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString() {
        return "TaskResult{" +
                "batchYearStats=" + batchYearStats +
                ", success=" + success +
                ", errorMessage='" + errorMessage + '\'' +
                '}';
    }
}