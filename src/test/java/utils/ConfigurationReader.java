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

    public static String get(String keyName) {
        return properties.getProperty(keyName);
    }
}
