package ovh.ramus.environment;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Configuration for the environment
 */
public record EnvironmentConfig(
    int port,
    int minRainfall, // minimum rainfall in m³/s
    int maxRainfall, // maximum rainfall in m³/s
    int updateIntervalSeconds // how often to generate new rainfall
) {
    /**
     * Loads configuration from a properties file
     */
    public static EnvironmentConfig load(String configPath) throws IOException {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(configPath)) {
            props.load(fis);
        }
        
        return new EnvironmentConfig(
            Integer.parseInt(props.getProperty("port")),
            Integer.parseInt(props.getProperty("minRainfall", "0")),
            Integer.parseInt(props.getProperty("maxRainfall", "10")),
            Integer.parseInt(props.getProperty("updateIntervalSeconds", "5"))
        );
    }
}
