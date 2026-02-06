package ovh.ramus.retentionbasin;

import lombok.Getter;
import lombok.extern.log4j.Log4j2;
import ovh.ramus.rivers.common.PersistentConnection;
import ovh.ramus.rivers.common.Protocol;
import ovh.ramus.rivers.common.interfaces.IRetentionBasin;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Simulates a retention basin with water inflow/outflow
 */
@Log4j2
public class RetentionBasin implements IRetentionBasin {
    
    @Getter
    private final int port;
    private final long maxVolume; // m³
    
    private final AtomicLong currentVolume = new AtomicLong(0); // m³
    private final AtomicInteger waterDischarge = new AtomicInteger(0); // m³/s - actual discharge
    private final AtomicInteger desiredDischarge = new AtomicInteger(0); // m³/s - set by control center
    
    // Map of port -> inflow rate (m³/s)
    private final Map<Integer, Integer> inflows = new ConcurrentHashMap<>();
    
    // Outgoing river section
    private PersistentConnection outgoingRiverSection;
    
    // Control center (optional)
    private PersistentConnection controlCenter;
    private boolean enableExtendedProtocol;
    
    // Connection status
    private volatile boolean receivingData = false;
    

    private final ScheduledExecutorService simulator = Executors.newSingleThreadScheduledExecutor();
    
    public RetentionBasin(int port, long maxVolume) {
        this.port = port;
        this.maxVolume = maxVolume;
    }
    
    /**
     * Sets initial volume and discharge
     */
    public void setInitialState(long volume, int discharge) {
        this.currentVolume.set(volume);
        this.waterDischarge.set(discharge);
        this.desiredDischarge.set(discharge);
        log.info("Initial state set: volume=" + volume + " m³, discharge=" + discharge + " m³/s");
    }
    
    /**
     * Starts the simulation
     */
    public void start() {
        // Simulate water level changes every second
        simulator.scheduleAtFixedRate(this::simulate, 1, 1, TimeUnit.SECONDS);
        log.info("Retention basin simulation started on port " + port);
    }
    
    /**
     * Simulates one time step
     */
    private void simulate() {
        // Calculate total inflow
        int totalInflow = inflows.values().stream().mapToInt(Integer::intValue).sum();
        
        // Determine actual discharge based on basin state
        int actualDischarge;
        long currentVol = currentVolume.get();
        
        if (currentVol >= maxVolume && totalInflow > desiredDischarge.get()) {
            // Basin is full and inflow exceeds desired discharge - increase discharge to prevent overflow
            actualDischarge = totalInflow;
            log.info("Basin at 100% - auto-adjusting discharge to " + actualDischarge + " m³/s");
        } else if (currentVol < desiredDischarge.get()) {
            // Basin has less water than desired discharge - discharge only what's available
            actualDischarge = (int) currentVol;
            if (actualDischarge > 0) {
                log.info("Basin low - discharging available water: " + actualDischarge + " m³/s");
            }
        } else {
            // Basin not full or inflow is manageable - use desired discharge
            actualDischarge = desiredDischarge.get();
        }
        
        waterDischarge.set(actualDischarge);
        
        // Calculate volume change (inflow - outflow) per second
        long volumeChange = totalInflow - actualDischarge;
        
        // Update current volume
        long newVolume = currentVol + volumeChange;
        
        // Clamp volume to valid range
        if (newVolume > maxVolume) {
            newVolume = maxVolume;
        } else if (newVolume < 0) {
            newVolume = 0;
        }
        
        currentVolume.set(newVolume);
        
        // Notify outgoing river section about actual discharge
        if (outgoingRiverSection != null) {
            String request = Protocol.createSetRealDischargeRequest(actualDischarge);
            outgoingRiverSection.sendRequestAsync(request);
        }
    }
    
    public int getWaterDischarge() {
        return waterDischarge.get();
    }
    
    public long getFillingPercentage() {
        if (maxVolume == 0) return 0;
        return (currentVolume.get() * 100) / maxVolume;
    }
    
    public void setWaterDischarge(int discharge) {
        this.desiredDischarge.set(discharge);
        this.receivingData = true; 
        log.info("Desired water discharge set to: " + discharge + " m³/s");
    }
    
    public void setWaterInflow(int waterInflow, int port) {
        inflows.put(port, waterInflow);
        this.receivingData = true; 
        log.info("Water inflow from port " + port + " set to: " + waterInflow + " m³/s");
        
        // Report total inflow to control center if enabled
        if (enableExtendedProtocol && controlCenter != null) {
            int totalInflow = inflows.values().stream().mapToInt(Integer::intValue).sum();
            String request = Protocol.createReportInflowRequest(totalInflow, this.port);
            controlCenter.sendRequestAsync(request);
        }
    }
    
    public void assignRiverSection(int port, String host) {
        if (outgoingRiverSection != null) {
            outgoingRiverSection.close();
        }
        outgoingRiverSection = new PersistentConnection(host, port);
        log.info("Assigned outgoing river section: " + host + ":" + port);
    }
    
    public void setControlCenter(String host, int port, boolean enableReporting) {
        if (controlCenter != null) {
            controlCenter.close();
        }
        controlCenter = new PersistentConnection(host, port);
        this.enableExtendedProtocol = enableReporting;
        log.info("Control center configured: " + host + ":" + port + " (reporting: " + enableReporting + ")");
    }
    
    public boolean isReceivingData() {
        return receivingData;
    }
    
    public void shutdown() {
        simulator.shutdown();
        if (outgoingRiverSection != null) {
            outgoingRiverSection.close();
        }
        if (controlCenter != null) {
            controlCenter.close();
        }
    }
}
