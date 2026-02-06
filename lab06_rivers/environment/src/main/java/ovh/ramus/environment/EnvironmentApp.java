package ovh.ramus.environment;

import lombok.extern.log4j.Log4j2;

/**
 * Main application for the environment
 */
@Log4j2
public class EnvironmentApp {
    
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java -jar environment.jar <config-file-path>");
            System.exit(1);
        }
        
        try {
            // Load configuration
            EnvironmentConfig config = EnvironmentConfig.load(args[0]);
            log.info("Configuration loaded: " + config);
            
            // Create environment
            Environment environment = new Environment(
                config.minRainfall(), 
                config.maxRainfall(), 
                config.updateIntervalSeconds()
            );
            
            // Start TCP server
            EnvironmentServer server = new EnvironmentServer(environment, config.port());
            Thread serverThread = new Thread(server);
            serverThread.start();
            
            // Start simulation
            environment.start();
            
            // Add shutdown hook
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                log.info("Shutting down environment...");
                server.stop();
                environment.shutdown();
            }));
            
            log.info("Environment application started successfully");
            
        } catch (Exception e) {
            log.error("Failed to start environment: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
