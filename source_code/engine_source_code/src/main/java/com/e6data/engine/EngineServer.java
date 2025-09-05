package com.e6data.engine;

import com.e6data.engine.models.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;

/**
 * Socket-based Engine Server
 * Listens on specified port and processes tasks from the driver
 */
public class EngineServer {

    private final int port;
    private final TaskProcessor taskProcessor;
    private ServerSocket serverSocket;
    private final ExecutorService clientHandlerPool;
    private volatile boolean running = true;

    public EngineServer(int port) {
        this.port = port;
        this.taskProcessor = new TaskProcessor();
        this.clientHandlerPool = Executors.newFixedThreadPool(4); // Handle multiple concurrent requests
    }

    /**
     * Start the engine server
     */
    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Engine Server started on port " + port);
            System.out.println("Waiting for connections...");

            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("Client connected from: " + clientSocket.getRemoteSocketAddress());

                    // Handle each client in a separate thread
                    clientHandlerPool.submit(() -> handleClient(clientSocket));

                } catch (IOException e) {
                    if (running) {
                        System.err.println("Error accepting client connection: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to start server on port " + port + ": " + e.getMessage());
        }
    }

    /**
     * Handle a single client connection
     */
    private void handleClient(Socket clientSocket) {
        try (Socket socket = clientSocket;
             InputStream in = socket.getInputStream();
             OutputStream out = socket.getOutputStream()) {

            System.out.println("Handling client request...");

            // Read task from client
            String taskMessage = MessageProtocol.receiveMessage(in);
            System.out.println("Received task message: " + taskMessage);

            if (taskMessage == null) {
                System.err.println("Received null message from client");
                return;
            }

            // Handle special commands
            if (taskMessage.equals("SHUTDOWN")) {
                System.out.println("Shutdown command received");
                MessageProtocol.sendMessage(out, "OK");
                shutdown();
                return;
            }

            if (taskMessage.equals("HEALTH")) {
                System.out.println("Health check received");
                MessageProtocol.sendMessage(out, "ENGINE_HEALTHY");
                return;
            }

            // Process the task
            try {
                Task task = MessageProtocol.deserializeTask(taskMessage);
                System.out.println("Processing task: " + task);

                long startTime = System.currentTimeMillis();
                TaskResult result = taskProcessor.processTask(task);
                long endTime = System.currentTimeMillis();

                System.out.println("Task completed in " + (endTime - startTime) + " ms");

                // Send result back to client
                String resultMessage = MessageProtocol.serializeTaskResult(result);
                MessageProtocol.sendMessage(out, resultMessage);
                System.out.println("Result sent to client");

            } catch (Exception e) {
                System.err.println("Error processing task: " + e.getMessage());
                e.printStackTrace();

                // Send error result
                TaskResult errorResult = new TaskResult("Error processing task: " + e.getMessage());
                String errorMessage = MessageProtocol.serializeTaskResult(errorResult);
                MessageProtocol.sendMessage(out, errorMessage);
            }

        } catch (IOException e) {
            System.err.println("Error handling client: " + e.getMessage());
        }
    }

    /**
     * Shutdown the server
     */
    public void shutdown() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            clientHandlerPool.shutdown();
            taskProcessor.shutdown();
            System.out.println("Engine server stopped");
        } catch (IOException e) {
            System.err.println("Error during shutdown: " + e.getMessage());
        }
    }

    /**
     * Main method to start the engine
     */
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java EngineServer <port>");
            System.exit(1);
        }

        try {
            int port = Integer.parseInt(args[0]);
            EngineServer server = new EngineServer(port);

            // Add shutdown hook for graceful shutdown
            Runtime.getRuntime().addShutdownHook(new Thread(server::shutdown));

            server.start();

        } catch (NumberFormatException e) {
            System.err.println("Invalid port number: " + args[0]);
            System.exit(1);
        }
    }
}