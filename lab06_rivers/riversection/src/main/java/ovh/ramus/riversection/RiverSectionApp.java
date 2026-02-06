package ovh.ramus.riversection;

import lombok.extern.log4j.Log4j2;
import ovh.ramus.rivers.common.Protocol;

import java.io.PrintWriter;
import java.net.Socket;

/**
 * Main application for the river section
 */
@Log4j2
public class RiverSectionApp {
    
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java -jar riversection.jar <config-file-path>");
            System.exit(1);
        }
        
        try {
            // Load configuration
            RiverSectionConfig config = RiverSectionConfig.load(args[0]);
            log.info("Configuration loaded: " + config);
            
            // Create river section
            RiverSection riverSection = new RiverSection(config.port(), config.delay());
            
            // Start TCP server
            RiverSectionServer server = new RiverSectionServer(riverSection);
            Thread serverThread = new Thread(server);
            serverThread.start();
            
            // Assign downstream basin to the river section (if configured)
            if (config.downstreamBasinPort() > 0) {
                riverSection.assignRetentionBasin(config.downstreamBasinPort(), config.downstreamBasinHost());
            }
            
            // Configure control center if provided
            if (config.controlCenterPort() > 0) {
                riverSection.setControlCenter(config.controlCenterHost(), config.controlCenterPort(), config.enableExtendedProtocol());
            }
            
            // Start simulation
            riverSection.start();
            
            // Register with environment and upstream basin (if configured)
            registerWithComponents(config, riverSection);
            
            // Add shutdown hook
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                log.info("Shutting down river section...");
                server.stop();
                riverSection.shutdown();
            }));
            
            log.info("River section application started successfully");
            
        } catch (Exception e) {
            log.error("Failed to start river section: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    private static void registerWithComponents(RiverSectionConfig config, RiverSection riverSection) {
        new Thread(() -> {
            // Wait a bit for server to start
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            // Register with environment with retry
            String envRequest = Protocol.createAssignRiverSectionRequest(
                config.port(), 
                config.ipAddress()
            );
            
            boolean envRegistered = retryRegistration(
                "environment",
                config.environmentHost(), 
                config.environmentPort(), 
                envRequest,
                5,  // max attempts
                2000,  // initial delay ms
                () -> riverSection.isConnectedToEnvironment()  // Check if already connected
            );
            
            if (envRegistered) {
                log.info("Registered with environment");
            } else {
                log.error("Failed to register with environment after retries");
            }
            
            // Register with upstream basin as outgoing river section with retry (if configured)
            if (config.upstreamBasinPort() > 0) {
                String basinRequest = Protocol.createAssignRiverSectionRequest(
                    config.port(), 
                    config.ipAddress()
                );
                
                boolean basinRegistered = retryRegistration(
                    "upstream basin",
                    config.upstreamBasinHost(), 
                    config.upstreamBasinPort(), 
                    basinRequest,
                    5,  // max attempts
                    2000,  // initial delay ms
                    () -> riverSection.isConnectedToUpstreamBasin()  // Check if already connected
                );
                
                if (basinRegistered) {
                    log.info("Registered with upstream basin");
                } else {
                    log.error("Failed to register with upstream basin after retries");
                }
            } else {
                log.info("No upstream basin configured - water from rainfall only");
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
