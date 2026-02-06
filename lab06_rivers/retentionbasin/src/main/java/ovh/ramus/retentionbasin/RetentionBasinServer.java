package ovh.ramus.retentionbasin;

import lombok.extern.log4j.Log4j2;
import ovh.ramus.rivers.common.AbstractServer;
import ovh.ramus.rivers.common.HostPort;
import ovh.ramus.rivers.common.Protocol;

/**
 * TCP server for the retention basin
 */
@Log4j2
public class RetentionBasinServer extends AbstractServer {
    
    private final RetentionBasin basin;
    
    public RetentionBasinServer(RetentionBasin basin) {
        super(basin.getPort());
        this.basin = basin;
    }
    
    @Override
    protected String getServerName() {
        return "Retention basin server";
    }
    
    @Override
    protected String processRequest(String request) {
        log.info("Received request: " + request);
        
        try {
            // Get methods
            if (Protocol.GET_WATER_DISCHARGE.equals(request)) {
                return Protocol.createResponse(basin.getWaterDischarge());
            } else if (Protocol.GET_FILLING_PERCENTAGE.equals(request)) {
                return Protocol.createResponse(basin.getFillingPercentage());
            }
            // Set methods
            else if (Protocol.isSetWaterDischarge(request)) {
                int discharge = Protocol.parseSetWaterDischarge(request);
                basin.setWaterDischarge(discharge);
                return null; // No response for set methods
            } else if (Protocol.isSetWaterInflow(request)) {
                Protocol.WaterInflowData data = Protocol.parseSetWaterInflow(request);
                basin.setWaterInflow(data.waterInflow(), data.port());
                return null;
            }
            // Assign methods
            else if (Protocol.isAssignRiverSection(request)) {
                HostPort hostPort = Protocol.parseAssignRiverSection(request);
                basin.assignRiverSection(hostPort.port(), hostPort.host());
                return null; // No response for assign methods
            }
            
            log.warn("Unknown request: " + request);
            return null;
            
        } catch (Exception e) {
            log.error("Error processing request: " + e.getMessage());
            return null;
        }
    }
}
