package com.e6data.driver;

import com.e6data.driver.models.*;
import java.io.*;
import java.net.*;

/**
 * Client to communicate with Engine instances via sockets
 */
public class EngineClient {

    private static final int CONNECTION_TIMEOUT = 5000; // 5 seconds
    private static final int READ_TIMEOUT = 30000; // 30 seconds

    /**
     * Send a task to an engine and get the result
     */
    public TaskResult sendTask(String host, int port, Task task) {
        try (Socket socket = new Socket()) {
            // Set timeouts
            socket.connect(new InetSocketAddress(host, port), CONNECTION_TIMEOUT);
            socket.setSoTimeout(READ_TIMEOUT);

            System.out.println("Connected to engine at " + host + ":" + port);

            // Send task
            String taskMessage = MessageProtocol.serializeTask(task);
            MessageProtocol.sendMessage(socket.getOutputStream(), taskMessage);
            System.out.println("Task sent to engine " + port);

            // Receive result
            String resultMessage = MessageProtocol.receiveMessage(socket.getInputStream());
            System.out.println("Result received from engine " + port);

            if (resultMessage == null) {
                return new TaskResult("No response from engine " + port);
            }

            TaskResult result = MessageProtocol.deserializeTaskResult(resultMessage);
            System.out.println("Engine " + port + " processed task successfully");
            return result;

        } catch (IOException e) {
            System.err.println("Error communicating with engine " + port + ": " + e.getMessage());
            return new TaskResult("Communication error with engine " + port + ": " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Unexpected error with engine " + port + ": " + e.getMessage());
            return new TaskResult("Unexpected error with engine " + port + ": " + e.getMessage());
        }
    }

    /**
     * Check if an engine is healthy
     */
    public boolean isEngineHealthy(String host, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 2000); // 2 second timeout

            MessageProtocol.sendMessage(socket.getOutputStream(), "HEALTH");
            String response = MessageProtocol.receiveMessage(socket.getInputStream());

            return "ENGINE_HEALTHY".equals(response);

        } catch (Exception e) {
            System.err.println("Engine " + port + " health check failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Send shutdown command to an engine
     */
    public void shutdownEngine(String host, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 2000);

            MessageProtocol.sendMessage(socket.getOutputStream(), "SHUTDOWN");
            String response = MessageProtocol.receiveMessage(socket.getInputStream());

            System.out.println("Engine " + port + " shutdown response: " + response);

        } catch (Exception e) {
            System.err.println("Error shutting down engine " + port + ": " + e.getMessage());
        }
    }
}