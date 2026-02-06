package ovh.ramus.riversection;

import lombok.Getter;
import lombok.extern.log4j.Log4j2;
import ovh.ramus.rivers.common.PersistentConnection;
import ovh.ramus.rivers.common.Protocol;
import ovh.ramus.rivers.common.interfaces.IRiverSection;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Simulates a river section with delay and rainfall
 */
@Log4j2
public class RiverSection implements IRiverSection {
    
    @Getter
    private final int port;
    private final int delay; 
    
    private final AtomicInteger realDischarge = new AtomicInteger(0); // m³/s from upstream basin
    private final AtomicInteger rainfall = new AtomicInteger(0); // m³/s
    private final AtomicInteger lastWaterInput = new AtomicInteger(0); // m³/s - last water entering
    private final AtomicInteger lastWaterOutput = new AtomicInteger(0); // m³/s - last water exiting
    
    // Connection status flags
    private volatile boolean connectedToEnvironment = false;
    private volatile boolean connectedToUpstreamBasin = false;
    
    // Queue to simulate delay (each entry represents water at a given hour)
    private final Queue<Integer> waterQueue = new LinkedList<>();
    
    // Downstream basin
    private PersistentConnection downstreamBasin;
    
    // Control center (optional)
    private PersistentConnection controlCenter;
    private boolean enableExtendedProtocol;
    
    private final ScheduledExecutorService simulator = Executors.newSingleThreadScheduledExecutor();
    
    public RiverSection(int port, int delay) {
        this.port = port;
        this.delay = delay;
        
        // Initialize queue with zeros
        for (int i = 0; i < delay; i++) {
            waterQueue.add(0);
        }
    }
    
    /**
     * Starts the simulation
     */
    public void start() {
        // Simulate water flow every hour (1 second = 1 hour for simulation)
        simulator.scheduleAtFixedRate(this::simulate, 1, 1, TimeUnit.SECONDS);
        log.info("River section simulation started on port " + port);
    }
    
    /**
     * Simulates one time step (1 hour)
     */
    private void simulate() {
        //  inflow water from upstream basin goes through delay
        int inflowWater = realDischarge.get();
        
        // Add inflow to end of queue (water enters the section)
        waterQueue.add(inflowWater);
        
        // Get delayed water from beginning of queue 
        int delayedWater = waterQueue.poll();
        
        // Water exiting = delayed water + current rainfall (rainfall has no delay)
        int waterExiting = delayedWater + rainfall.get();
        
        // Store for reporting
        lastWaterInput.set(inflowWater);
        lastWaterOutput.set(waterExiting);
        
        // Notify downstream basin about water inflow
        if (downstreamBasin != null) {
            String request = Protocol.createSetWaterInflowRequest(waterExiting, port);
            downstreamBasin.sendRequestAsync(request);
        }
        
        // Report status to control center if enabled
        if (enableExtendedProtocol && controlCenter != null) {
            String request = Protocol.createReportSectionStatusRequest(
                inflowWater, waterExiting, rainfall.get(), port);
            controlCenter.sendRequestAsync(request);
        }
        
        log.info("Water flow: inflow=" + inflowWater + " m³/s (delayed), rainfall=" + rainfall.get() + " m³/s, output=" + waterExiting + " m³/s");
    }
    
    public void setRealDischarge(int discharge) {
        this.realDischarge.set(discharge);
        this.connectedToUpstreamBasin = true;  // Mark as connected when receiving data
        log.info("Real discharge set to: " + discharge + " m³/s");
    }
    
    public void setRainfall(int rainfall) {
        this.rainfall.set(rainfall);
        this.connectedToEnvironment = true;  // Mark as connected when receiving data
        log.info("Rainfall set to: " + rainfall + " m³/s");
    }
    
    public void assignRetentionBasin(int port, String host) {
        if (downstreamBasin != null) {
            downstreamBasin.close();
        }
        downstreamBasin = new PersistentConnection(host, port);
        log.info("Assigned downstream basin: " + host + ":" + port);
    }
    
    public void setControlCenter(String host, int port, boolean enableReporting) {
        if (controlCenter != null) {
            controlCenter.close();
        }
        controlCenter = new PersistentConnection(host, port);
        this.enableExtendedProtocol = enableReporting;
        log.info("Control center configured: " + host + ":" + port + " (reporting: " + enableReporting + ")");
    }
    
    public boolean isConnectedToEnvironment() {
        return connectedToEnvironment;
    }
    
    public boolean isConnectedToUpstreamBasin() {
        return connectedToUpstreamBasin;
    }
    
    public void shutdown() {
        simulator.shutdown();
        if (downstreamBasin != null) {
            downstreamBasin.close();
        }
        if (controlCenter != null) {
            controlCenter.close();
        }
    }
}
