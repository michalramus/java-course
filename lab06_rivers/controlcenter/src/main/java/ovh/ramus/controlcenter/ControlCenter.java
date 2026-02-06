package ovh.ramus.controlcenter;

import lombok.extern.log4j.Log4j2;
import ovh.ramus.rivers.common.HostPort;
import ovh.ramus.rivers.common.PersistentConnection;
import ovh.ramus.rivers.common.Protocol;
import ovh.ramus.rivers.common.interfaces.IControlCenter;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages retention basins
 */
@Log4j2
public class ControlCenter implements IControlCenter {
    
    // Map of registered retention basins with persistent connections
    private final Map<HostPort, PersistentConnection> retentionBasins = new ConcurrentHashMap<>();
    
    // Map of river section port -> current rainfall (m³/s)
    private final Map<Integer, Integer> riverSectionRainfall = new ConcurrentHashMap<>();
    
    // Map of river section port -> water input (m³/s)
    private final Map<Integer, Integer> riverSectionInput = new ConcurrentHashMap<>();
    
    // Map of river section port -> water output (m³/s)
    private final Map<Integer, Integer> riverSectionOutput = new ConcurrentHashMap<>();
    
    // Map of basin port -> current total inflow (m³/s)
    private final Map<Integer, Integer> basinInflow = new ConcurrentHashMap<>();
    
    public void assignRetentionBasin(int port, String host) {
        HostPort hostPort = new HostPort(host, port);
        PersistentConnection connection = new PersistentConnection(host, port);
        retentionBasins.put(hostPort, connection);
        log.info("Registered retention basin: " + host + ":" + port);
    }
    
    public void reportSectionStatus(int waterInput, int waterOutput, int rainfall, int sectionPort) {
        riverSectionInput.put(sectionPort, waterInput);
        riverSectionOutput.put(sectionPort, waterOutput);
        riverSectionRainfall.put(sectionPort, rainfall);
        log.info("Section " + sectionPort + " status: input=" + waterInput + ", output=" + waterOutput + ", rainfall=" + rainfall + " m³/s");
    }
    
    public void reportInflow(int inflow, int basinPort) {
        basinInflow.put(basinPort, inflow);
        log.info("Inflow report from basin " + basinPort + ": " + inflow + " m³/s");
    }
    
    public Map<Integer, Integer> getRiverSectionRainfall() {
        return new ConcurrentHashMap<>(riverSectionRainfall);
    }
    
    public Map<Integer, Integer> getRiverSectionInput() {
        return new ConcurrentHashMap<>(riverSectionInput);
    }
    
    public Map<Integer, Integer> getRiverSectionOutput() {
        return new ConcurrentHashMap<>(riverSectionOutput);
    }
    
    public Map<Integer, Integer> getBasinInflow() {
        return new ConcurrentHashMap<>(basinInflow);
    }
    
    /**
     * Gets water discharge from a retention basin
     */
    public Integer getWaterDischarge(int port) {
        Map.Entry<HostPort, PersistentConnection> entry = retentionBasins.entrySet().stream()
                .filter(e -> e.getKey().port() == port)
                .findFirst()
                .orElse(null);
        
        if (entry == null) {
            log.warn("Basin not found: " + port);
            return null;
        }
        
        String request = Protocol.createGetWaterDischargeRequest();
        String response = entry.getValue().sendRequest(request);
        
        if (response != null) {
            return (int) Protocol.parseResponse(response);
        }
        return null;
    }
    
    /**
     * Gets filling percentage from a retention basin
     */
    public Long getFillingPercentage(int port) {
        Map.Entry<HostPort, PersistentConnection> entry = retentionBasins.entrySet().stream()
                .filter(e -> e.getKey().port() == port)
                .findFirst()
                .orElse(null);
        
        if (entry == null) {
            log.warn("Basin not found: " + port);
            return null;
        }
        
        String request = Protocol.createGetFillingPercentageRequest();
        String response = entry.getValue().sendRequest(request);
        
        if (response != null) {
            return Protocol.parseResponse(response);
        }
        return null;
    }
    
    /**
     * Sets water discharge for a retention basin
     */
    public void setWaterDischarge(int port, int discharge) {
        Map.Entry<HostPort, PersistentConnection> entry = retentionBasins.entrySet().stream()
                .filter(e -> e.getKey().port() == port)
                .findFirst()
                .orElse(null);
        
        if (entry == null) {
            log.warn("Basin not found: " + port);
            return;
        }
        
        String request = Protocol.createSetWaterDischargeRequest(discharge);
        entry.getValue().sendRequestAsync(request);
    }
    
    /**
     * Gets all registered retention basin ports
     */
    public List<HostPort> getRetentionBasins() {
        return List.copyOf(retentionBasins.keySet());
    }
    
    /**
     * Closes all persistent connections
     */
    public void shutdown() {
        for (PersistentConnection connection : retentionBasins.values()) {
            connection.close();
        }
    }
}
