package ovh.ramus.environment;

import lombok.extern.log4j.Log4j2;
import ovh.ramus.rivers.common.AbstractServer;
import ovh.ramus.rivers.common.HostPort;
import ovh.ramus.rivers.common.Protocol;

/**
 * TCP server for the environment
 */
@Log4j2
public class EnvironmentServer extends AbstractServer {
    
    private final Environment environment;
    
    public EnvironmentServer(Environment environment, int port) {
        super(port);
        this.environment = environment;
    }
    
    @Override
    protected String getServerName() {
        return "Environment server";
    }
    
    @Override
    protected String processRequest(String request) {
        log.info("Received request: " + request);
        
        try {
            // Assign methods
            if (Protocol.isAssignRiverSection(request)) {
                HostPort hostPort = Protocol.parseAssignRiverSection(request);
                environment.assignRiverSection(hostPort.port(), hostPort.host());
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
