package utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigLoader {
    private static Properties properties = new Properties();

    static {
        try (FileInputStream input = new FileInputStream("config.properties")) {
            properties.load(input);
        } catch (IOException e) {
            System.err.println("Could not load config.properties! Using defaults.");
            e.printStackTrace();
        }
    }

    public static String get(String key) {
        return properties.getProperty(key);
    }

    public static String getServerIp() {
        return properties.getProperty("server.ip", "localhost");
    }

    public static int getServerPort() {
        return Integer.parseInt(properties.getProperty("server.port", "1212"));
    }

    public static void reload() {
        try (FileInputStream input = new FileInputStream("config.properties")) {
            properties.load(input);
        } catch (IOException e) {
            System.err.println("Could not reload config.properties!");
            e.printStackTrace();
        }
    }
}
