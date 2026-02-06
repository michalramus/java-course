package ovh.ramus.rivers.common;

import lombok.extern.log4j.Log4j2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Abstract base class for TCP servers
 */
@Log4j2
public abstract class AbstractServer implements Runnable {
    
    protected final int port;
    protected volatile boolean running = true;
    protected ServerSocket serverSocket;
    
    public AbstractServer(int port) {
        this.port = port;
    }
    
    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(port);
            serverSocket.setReuseAddress(true);
            log.info("{} started on port {}", getServerName(), port);
            
            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    handleClient(clientSocket);
                } catch (IOException e) {
                    if (running) {
                        log.warn("Error accepting client connection: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            if (running) {
                log.error("Failed to start server on port " + port + ": " + e.getMessage());
            }
        } finally {
            closeServerSocket();
        }
    }
    
    protected void handleClient(Socket clientSocket) {
        Thread clientThread = new Thread(() -> {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                 PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {
                
                String request;
                // Keep connection open and handle multiple requests
                while ((request = in.readLine()) != null) {
                    String response = processRequest(request);
                    if (response != null) {
                        out.println(response);
                    }
                }
                
            } catch (IOException e) {
                log.warn("Error handling client: " + e.getMessage());
            }
        });
        clientThread.setDaemon(true);
        clientThread.start();
    }
    
    /**
     * Process a request and return a response (or null if no response needed)
     */
    protected abstract String processRequest(String request);
    
    /**
     * Get the name of this server for logging purposes
     */
    protected abstract String getServerName();
    
    public void stop() {
        running = false;
        closeServerSocket();
    }
    
    protected void closeServerSocket() {
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
                log.info("Server socket closed on port " + port);
            } catch (IOException e) {
                log.warn("Error closing server socket: " + e.getMessage());
            }
        }
    }
}
