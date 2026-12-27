package utils;

import java.io.InputStream;
import java.util.Properties;

public class ConfigurationReader {


    private static Properties properties;

    static {

        try (InputStream input = ConfigurationReader.class.getClassLoader()
                .getResourceAsStream("configuration.properties")) {
            properties = new Properties();
            properties.load(input);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Precedence: system property -> environment variable (CI) -> configuration.properties
    public static String get(String keyName) {
        String fromSystem = System.getProperty(keyName);
        if (fromSystem != null && !fromSystem.isBlank()) return fromSystem;
        String envName = switch (keyName) {
            case "url" -> "OHRM_URL";
            case "username" -> "OHRM_USER";
            case "password" -> "OHRM_PASS";
            default -> null;
        };
        String fromEnv = envName == null ? null : System.getenv(envName);
        if (fromEnv != null && !fromEnv.isBlank()) return fromEnv;
        return properties.getProperty(keyName);
    }
}
