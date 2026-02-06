package ovh.ramus.controlcenter;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Configuration for the control center
 */
public record ControlCenterConfig(int port) {
    /**
     * Loads configuration from a properties file
     */
    public static ControlCenterConfig load(String configPath) throws IOException {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(configPath)) {
            props.load(fis);
        }
        
        return new ControlCenterConfig(
            Integer.parseInt(props.getProperty("port"))
        );
    }
}
