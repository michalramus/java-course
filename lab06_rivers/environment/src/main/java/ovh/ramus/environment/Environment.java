package ovh.ramus.environment;

import lombok.extern.log4j.Log4j2;
import ovh.ramus.rivers.common.HostPort;
import ovh.ramus.rivers.common.PersistentConnection;
import ovh.ramus.rivers.common.Protocol;
import ovh.ramus.rivers.common.interfaces.IEnvironment;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Simulates environmental conditions (rainfall) for river sections
 */
@Log4j2
public class Environment implements IEnvironment {
    
    private final int minRainfall;
    private final int maxRainfall;
    private final int updateIntervalSeconds;
    
    // Map of registered river sections with persistent connections
    private final Map<HostPort, PersistentConnection> riverSections = new ConcurrentHashMap<>();
    
    private final Random random = new Random();
    private final ScheduledExecutorService simulator = Executors.newSingleThreadScheduledExecutor();
    
    public Environment(int minRainfall, int maxRainfall, int updateIntervalSeconds) {
        this.minRainfall = minRainfall;
        this.maxRainfall = maxRainfall;
        this.updateIntervalSeconds = updateIntervalSeconds;
    }
    
    /**
     * Starts the simulation
     */
    public void start() {
        // Generate rainfall at configured intervals
        simulator.scheduleAtFixedRate(this::generateRainfall, 
            updateIntervalSeconds, updateIntervalSeconds, TimeUnit.SECONDS);
        log.info("Environment simulation started");
    }
    
    /**
     * Generates and distributes rainfall to all registered river sections
     */
    private void generateRainfall() {
        for (Map.Entry<HostPort, PersistentConnection> entry : riverSections.entrySet()) {
            // Generate random rainfall
            int rainfall = minRainfall + random.nextInt(maxRainfall - minRainfall + 1);
            
            // Send to river section
            String request = Protocol.createSetRainfallRequest(rainfall);
            entry.getValue().sendRequestAsync(request);
            
            HostPort section = entry.getKey();
            log.info("Sent rainfall " + rainfall + " m³/s to river section at " + section.host() + ":" + section.port());
        }
    }
    
    public void assignRiverSection(int port, String host) {
        HostPort hostPort = new HostPort(host, port);
        PersistentConnection connection = new PersistentConnection(host, port);
        riverSections.put(hostPort, connection);
        log.info("Registered river section: " + host + ":" + port);
    }
    
    public void shutdown() {
        simulator.shutdown();
        // Close all persistent connections
        for (PersistentConnection connection : riverSections.values()) {
            connection.close();
        }
    }
}
