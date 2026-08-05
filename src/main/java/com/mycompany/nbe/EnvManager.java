package com.mycompany.nbe;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class EnvManager {
    private static final Properties properties = new Properties();

    static {
        try (FileInputStream input = new FileInputStream("config.properties")) {
            properties.load(input);
        } catch (IOException ex) {
            System.err.println("Warning: Could not load config.properties file. " + ex.getMessage());
        }
    }

    public static String get(String key) {
        return properties.getProperty(key);
    }
}