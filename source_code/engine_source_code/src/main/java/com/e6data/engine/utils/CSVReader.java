package com.e6data.engine.utils;

import com.e6data.engine.models.StudentScore;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for reading CSV files
 */
public class CSVReader {

    /**
     * Reads a CSV file and returns list of StudentScore objects
     * CSV format: student_id,batch_year,score
     */
    public static List<StudentScore> readStudentScores(String csvFilePath) throws IOException {
        List<StudentScore> scores = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(csvFilePath), 32*1024)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                // Skip empty lines
                if (line.isEmpty()) {
                    continue;
                }

                try {
                    StudentScore score = parseCSVLine(line);
                    scores.add(score);
                } catch (Exception e) {
                    System.err.println("Error parsing line " + lineNumber + " in file " + csvFilePath + ": " + line);
                    System.err.println("Error: " + e.getMessage());
                    // Continue processing other lines
                }
            }
        }

        return scores;
    }

    /**
     * Parses a single CSV line into StudentScore object
     * Expected format: student_id,batch_year,score
     */
    private static StudentScore parseCSVLine(String line) {
        String[] parts = line.split(",");

        if (parts.length != 3) {
            throw new IllegalArgumentException("Expected 3 columns but found " + parts.length);
        }

        try {
            String studentId = parts[0].trim();
            int batchYear = Integer.parseInt(parts[1].trim());
            int score = Integer.parseInt(parts[2].trim());

            return new StudentScore(studentId, batchYear, score);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Error parsing numbers: " + e.getMessage());
        }
    }

    /**
     * Alternative method using simple string reading for better performance
     */
    public static List<StudentScore> readStudentScoresFast(String csvFilePath) throws IOException {
        List<StudentScore> scores = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(csvFilePath), 32*1024)) {
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                try {
                    // Quick parsing for performance
                    int firstComma = line.indexOf(',');
                    int secondComma = line.indexOf(',', firstComma + 1);

                    if (firstComma == -1 || secondComma == -1) {
                        continue; // Skip malformed lines
                    }

                    String studentId = line.substring(0, firstComma);
                    int batchYear = Integer.parseInt(line.substring(firstComma + 1, secondComma));
                    int score = Integer.parseInt(line.substring(secondComma + 1));

                    scores.add(new StudentScore(studentId, batchYear, score));
                } catch (Exception e) {
                    System.err.println("Skipping malformed line: " + line);
                }
            }
        }

        return scores;
    }
}