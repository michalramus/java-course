package ovh.ramus.riversection;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Configuration for the river section
 */
public record RiverSectionConfig(
    int port,
    String ipAddress,
    int delay, 
    String environmentHost,
    int environmentPort,
    String upstreamBasinHost,
    int upstreamBasinPort,
    String downstreamBasinHost,
    int downstreamBasinPort,
    String controlCenterHost,
    int controlCenterPort,
    boolean enableExtendedProtocol // Enable optional rainfall reporting
) {
    /**
     * Loads configuration from a properties file
     */
    public static RiverSectionConfig load(String configPath) throws IOException {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(configPath)) {
            props.load(fis);
        }
        
        String upstreamPortStr = props.getProperty("upstreamBasin.port");
        String downstreamPortStr = props.getProperty("downstreamBasin.port");
        
        return new RiverSectionConfig(
            Integer.parseInt(props.getProperty("port")),
            props.getProperty("ipAddress", "localhost"),
            Integer.parseInt(props.getProperty("delay")),
            props.getProperty("environment.host"),
            Integer.parseInt(props.getProperty("environment.port")),
            props.getProperty("upstreamBasin.host"),
            upstreamPortStr != null ? Integer.parseInt(upstreamPortStr) : 0,
            props.getProperty("downstreamBasin.host"),
            downstreamPortStr != null ? Integer.parseInt(downstreamPortStr) : 0,
            props.getProperty("controlCenter.host", "localhost"),
            Integer.parseInt(props.getProperty("controlCenter.port", "0")),
            Boolean.parseBoolean(props.getProperty("enableExtendedProtocol", "false"))
        );
    }
}
