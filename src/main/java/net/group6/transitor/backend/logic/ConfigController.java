package net.group6.transitor.backend.logic;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.File;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import net.group6.transitor.utils.Config;
import net.group6.transitor.utils.Logger;

/**
 * ConfigController
 * 
 * The RateLimitController class is used to manage the {@link Config}
 * object
 * This class implements the Singleton pattern using double-checked locking.
 * See {@link ConfigController#getRateLimiter()} for details on the
 * singleton instance.
 *
 * @see <a href="https://refactoring.guru/design-patterns/singleton">Singleton
 *      Pattern on refactoring.guru</a>
 */
public class ConfigController {
    private static Config config;

    public static Config getConfig() {
        if (config == null) {
            synchronized (RateLimitController.class) {
                if (config == null) {
                    // Initialize config
                    try {
                        loadConfig();
                    } catch (Exception e) {
                        config = null;
                        Logger.error("Failed to load config: " + e.getMessage());
                    }
                }
            }
        }
        return config;
    }

    public static void loadConfig() throws Exception {
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        try (InputStream is = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream("net/group6/transitor/config.yaml")) {
            if (is == null) {
                throw new FileNotFoundException("Resource not found: net/group6/transitor/frontend/config.yaml");
            }
            config = mapper.readValue(is, Config.class);
        } catch (Exception e) {
            config = null;
            throw e;
        }
    }

    public static void saveConfig(Config config) throws Exception {
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        mapper.writeValue(new File("src/main/resources/net/group6/transitor/config.yaml"), config);
    }
}