package com.corebanking.spanner.test;

import jakarta.enterprise.context.ApplicationScoped;
import org.yaml.snakeyaml.Yaml;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Map;

@ApplicationScoped
public class SpannerConfig {
    private String projectId;
    private String instanceId;
    private String databaseId;

    public SpannerConfig() {
        String configPath = "config.yaml";
        String customConfigPath = System.getProperty("config.file");
        if (customConfigPath != null) {
            configPath = customConfigPath;
        }

        try {
            Yaml yaml = new Yaml();
            Map<String, Object> config;
            try (InputStream in = new FileInputStream(configPath)) {
                config = yaml.load(in);
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> gcp = (Map<String, Object>) config.get("gcp");
            this.projectId = (String) gcp.get("project_id");

            @SuppressWarnings("unchecked")
            Map<String, Object> spannerCfg = (Map<String, Object>) config.get("spanner");
            this.instanceId = (String) spannerCfg.get("instance_id");
            this.databaseId = (String) spannerCfg.get("database_id");
        } catch (Exception e) {
            System.err.println("Failed to load SpannerConfig from " + configPath + ": " + e.getMessage());
        }
    }

    public String projectId() {
        return projectId;
    }

    public String instanceId() {
        return instanceId;
    }

    public String databaseId() {
        return databaseId;
    }
}
