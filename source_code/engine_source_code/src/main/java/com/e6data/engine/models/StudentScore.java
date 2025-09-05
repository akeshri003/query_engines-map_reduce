package com.e6data.engine.models;

/**
 * Represents a single student score record
 */
public class StudentScore {
    private String studentId;
    private int batchYear;
    private int score;

    public StudentScore() {}

    public StudentScore(String studentId, int batchYear, int score) {
        this.studentId = studentId;
        this.batchYear = batchYear;
        this.score = score;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public int getBatchYear() {
        return batchYear;
    }

    public void setBatchYear(int batchYear) {
        this.batchYear = batchYear;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    @Override
    public String toString() {
        return "StudentScore{" +
                "studentId='" + studentId + '\'' +
                ", batchYear=" + batchYear +
                ", score=" + score +
                '}';
    }
}