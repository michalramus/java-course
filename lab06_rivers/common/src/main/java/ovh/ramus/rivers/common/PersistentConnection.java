package ovh.ramus.rivers.common;

import lombok.Getter;
import lombok.extern.log4j.Log4j2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Maintains a persistent TCP connection with automatic reconnection
 */
@Log4j2
@Getter
public class PersistentConnection {
    
    private final String host;
    private final int port;
    private final Lock lock = new ReentrantLock();
    
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private volatile boolean connected = false;
    
    public PersistentConnection(String host, int port) {
        this.host = host;
        this.port = port;
    }
    
    /**
     * Establishes connection if not already connected
     */
    private boolean ensureConnected() {
        lock.lock();
        try {
            if (connected && socket != null && !socket.isClosed()) {
                return true;
            }
            
            // Close old connection if exists
            closeQuietly();
            
            // Establish new connection
            try {
                socket = new Socket(host, port);
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                connected = true;
                log.debug("Connected to {}:{}", host, port);
                return true;
            } catch (IOException e) {
                log.warn("Failed to connect to {}:{} - {}", host, port, e.getMessage());
                connected = false;
                return false;
            }
        } finally {
            lock.unlock();
        }
    }
    
    /**
     * Sends a request and returns the response
     */
    public String sendRequest(String request) {
        lock.lock();
        try {
            if (!ensureConnected()) {
                return null;
            }
            
            try {
                out.println(request);
                if (out.checkError()) {
                    // Connection broken, try to reconnect
                    connected = false;
                    if (!ensureConnected()) {
                        return null;
                    }
                    out.println(request);
                }
                return in.readLine();
            } catch (IOException e) {
                log.warn("Error sending request to {}:{} - {}", host, port, e.getMessage());
                connected = false;
                return null;
            }
        } finally {
            lock.unlock();
        }
    }
    
    /**
     * Sends a request without waiting for response (fire and forget)
     */
    public void sendRequestAsync(String request) {
        lock.lock();
        try {
            if (!ensureConnected()) {
                return;
            }
            
            try {
                out.println(request);
                if (out.checkError()) {
                    // Connection broken, mark as disconnected
                    connected = false;
                }
            } catch (Exception e) {
                log.warn("Error sending async request to {}:{} - {}", host, port, e.getMessage());
                connected = false;
            }
        } finally {
            lock.unlock();
        }
    }
    
    /**
     * Closes the connection
     */
    public void close() {
        lock.lock();
        try {
            closeQuietly();
        } finally {
            lock.unlock();
        }
    }
    
    private void closeQuietly() {
        connected = false;
        
        if (in != null) {
            try {
                in.close();
            } catch (IOException ignored) {}
            in = null;
        }
        
        if (out != null) {
            out.close();
            out = null;
        }
        
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException ignored) {}
            socket = null;
        }
    }
}
