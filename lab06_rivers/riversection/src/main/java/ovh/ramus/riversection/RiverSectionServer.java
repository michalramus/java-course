package ovh.ramus.riversection;

import lombok.extern.log4j.Log4j2;
import ovh.ramus.rivers.common.AbstractServer;
import ovh.ramus.rivers.common.HostPort;
import ovh.ramus.rivers.common.Protocol;

/**
 * TCP server for the river section
 */
@Log4j2
public class RiverSectionServer extends AbstractServer {
    
    private final RiverSection riverSection;
    
    public RiverSectionServer(RiverSection riverSection) {
        super(riverSection.getPort());
        this.riverSection = riverSection;
    }
    
    @Override
    protected String getServerName() {
        return "River section server";
    }
    
    @Override
    protected String processRequest(String request) {
        log.info("Received request: " + request);
        
        try {
            // Set methods
            if (Protocol.isSetRealDischarge(request)) {
                int discharge = Protocol.parseSetRealDischarge(request);
                riverSection.setRealDischarge(discharge);
                return null; // No response for set methods
            } else if (Protocol.isSetRainfall(request)) {
                int rainfall = Protocol.parseSetRainfall(request);
                riverSection.setRainfall(rainfall);
                return null; // No response for set methods
            }
            // Assign methods
            else if (Protocol.isAssignRetentionBasin(request)) {
                HostPort hostPort = Protocol.parseAssignRetentionBasin(request);
                riverSection.assignRetentionBasin(hostPort.port(), hostPort.host());
                return null; // No response for assign methods
            } else {
                log.warn("Unknown request: " + request);
                return null;
            }
            
        } catch (Exception e) {
            log.error("Error processing request: " + e.getMessage());
            return null;
        }
    }
}
