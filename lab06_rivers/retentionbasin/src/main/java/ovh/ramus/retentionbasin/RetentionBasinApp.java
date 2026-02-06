package ovh.ramus.retentionbasin;

import lombok.extern.log4j.Log4j2;
import ovh.ramus.rivers.common.Protocol;

import java.io.PrintWriter;
import java.net.Socket;

/**
 * Main application for the retention basin
 */
@Log4j2
public class RetentionBasinApp {
    
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java -jar retentionbasin.jar <config-file-path>");
            System.exit(1);
        }
        
        try {
            // Load configuration
            RetentionBasinConfig config = RetentionBasinConfig.load(args[0]);
            log.info("Configuration loaded: " + config);
            
            // Create retention basin
            RetentionBasin basin = new RetentionBasin(config.port(), config.maxVolume());
            
            // Set initial state
            basin.setInitialState(config.initialVolume(), config.initialDischarge());
            
            // Configure control center reporting if enabled
            if (config.controlCenterPort() > 0) {
                basin.setControlCenter(config.controlCenterHost(), config.controlCenterPort(), config.enableExtendedProtocol());
            }
            
            // Start TCP server
            RetentionBasinServer server = new RetentionBasinServer(basin);
            Thread serverThread = new Thread(server, "RetentionBasinServer-" + config.port());
            serverThread.setDaemon(false);
            serverThread.start();
            
            // Start simulation
            basin.start();
            
            // Register with control center
            registerWithControlCenter(config, basin);
            
            // Add shutdown hook
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                log.info("Shutting down retention basin...");
                server.stop();
                basin.shutdown();
            }));
            
            log.info("Retention basin application started successfully");
            
        } catch (Exception e) {
            log.error("Failed to start retention basin: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    private static void registerWithControlCenter(RetentionBasinConfig config, RetentionBasin basin) {
        // Register with control center
        String request = Protocol.createAssignRetentionBasinRequest(
            config.port(), 
            config.ipAddress()
        );
        
        new Thread(() -> {
            // Wait a bit for server to start
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            boolean registered = retryRegistration(
                "control center",
                config.controlCenterHost(), 
                config.controlCenterPort(), 
                request,
                5,  // max attempts
                2000,  // initial delay ms
                basin::isReceivingData  // Check if already receiving data
            );
            
            if (registered) {
                log.info("Registered with control center");
            } else {
                log.error("Failed to register with control center after retries");
            }
        }).start();
    }
    
    private static boolean retryRegistration(String target, String host, int port, String request, 
                                            int maxAttempts, long initialDelayMs,
                                            java.util.function.BooleanSupplier isConnected) {
        int attempt = 0;
        long delay = initialDelayMs;
        
        while (attempt < maxAttempts) {
            attempt++;
            log.info("Attempting to register with " + target + " (attempt " + attempt + "/" + maxAttempts + ")");
            
            String response = sendRegistrationRequest(host, port, request);
            
            if (response != null) {
                return true; // Registration sent successfully
            }
            
            if (attempt < maxAttempts) {
                log.warn("Registration with " + target + " failed, retrying in " + delay + "ms...");
                try {
                    Thread.sleep(delay);
                    delay *= 2; // exponential backoff
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
        }
        
        return false;
    }
    
    private static String sendRegistrationRequest(String host, int port, String request) {
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            
            out.println(request);

            return "OK"; 
        } catch (Exception e) {
            return null;
        }
    }
}
