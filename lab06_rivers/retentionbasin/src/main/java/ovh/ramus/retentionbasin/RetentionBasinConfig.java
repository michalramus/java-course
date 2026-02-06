package ovh.ramus.retentionbasin;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Configuration for the retention basin
 */
public record RetentionBasinConfig(
    int port,
    String ipAddress,
    long maxVolume, // in m³
    long initialVolume, // in m³
    int initialDischarge, // in m³/s
    String controlCenterHost,
    int controlCenterPort,
    boolean enableExtendedProtocol // Enable optional inflow reporting
) {
    /**
     * Loads configuration from a properties file
     */
    public static RetentionBasinConfig load(String configPath) throws IOException {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(configPath)) {
            props.load(fis);
        }
        
        return new RetentionBasinConfig(
            Integer.parseInt(props.getProperty("port")),
            props.getProperty("ipAddress", "localhost"),
            Long.parseLong(props.getProperty("maxVolume")),
            Long.parseLong(props.getProperty("initialVolume", "0")),
            Integer.parseInt(props.getProperty("initialDischarge", "0")),
            props.getProperty("controlCenter.host"),
            Integer.parseInt(props.getProperty("controlCenter.port")),
            Boolean.parseBoolean(props.getProperty("enableExtendedProtocol", "false"))
        );
    }
}
