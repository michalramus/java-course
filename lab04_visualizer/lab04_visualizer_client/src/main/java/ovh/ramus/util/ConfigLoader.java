package ovh.ramus.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;


public class ConfigLoader {
    
    public static String loadApiBaseUrl() {
        Properties props = new Properties();
        try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream("api.properties")) {
            if (input == null) {
                throw new RuntimeException("Unable to find api.properties");
            }
            props.load(input);
            String url = props.getProperty("api.base.url");
            if (url == null || url.isEmpty()) {
                throw new RuntimeException("api.base.url not found in api.properties");
            }
            return url;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load API configuration", e);
        }
    }
}
