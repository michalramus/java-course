package ovh.ramus.controlcenter;

import lombok.extern.log4j.Log4j2;
import ovh.ramus.rivers.common.AbstractServer;
import ovh.ramus.rivers.common.HostPort;
import ovh.ramus.rivers.common.Protocol;

/**
 * TCP server for the control center
 */
@Log4j2
public class ControlCenterServer extends AbstractServer {
    
    private final ControlCenter controlCenter;
    
    public ControlCenterServer(ControlCenter controlCenter, int port) {
        super(port);
        this.controlCenter = controlCenter;
    }
    
    @Override
    protected String getServerName() {
        return "Control center server";
    }
    
    @Override
    protected String processRequest(String request) {
        log.info("Received request: " + request);
        
        try {
            // Assign methods
            if (Protocol.isAssignRetentionBasin(request)) {
                HostPort hostPort = Protocol.parseAssignRetentionBasin(request);
                controlCenter.assignRetentionBasin(hostPort.port(), hostPort.host());
                return null; // No response for assign methods
            } 
            // Report methods
            else if (Protocol.isReportSectionStatus(request)) {
                Protocol.SectionStatusReport data = Protocol.parseReportSectionStatus(request);
                controlCenter.reportSectionStatus(data.waterInput(), data.waterOutput(), data.rainfall(), data.port());
                return null; // No response for report methods
            }
            else if (Protocol.isReportInflow(request)) {
                Protocol.InflowReport data = Protocol.parseReportInflow(request);
                controlCenter.reportInflow(data.inflow(), data.port());
                return null; // No response for report methods
            }
            else {
                log.warn("Unknown request: " + request);
                return null;
            }
            
        } catch (Exception e) {
            log.error("Error processing request: " + e.getMessage());
            return null;
        }
    }
}
