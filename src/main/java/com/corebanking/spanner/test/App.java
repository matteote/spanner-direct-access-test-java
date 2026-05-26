package com.corebanking.spanner.test;

import com.google.cloud.spanner.*;
import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;
import jakarta.inject.Inject;

@QuarkusMain
public class App implements QuarkusApplication {

    @Inject
    SpannerConnectionManager connectionManager;

    @Override
    public int run(String... args) {
        System.out.println("Starting Quarkus Cloud Spanner Direct Access test using injected Connection Manager...");
        System.out.println("GOOGLE_SPANNER_ENABLE_DIRECT_ACCESS env: " + System.getenv("GOOGLE_SPANNER_ENABLE_DIRECT_ACCESS"));

        try {
            DatabaseClient dbClient = connectionManager.getConnection();

            System.out.println("Running query SELECT 1...");
            try (ResultSet resultSet = dbClient.singleUse().executeQuery(Statement.of("SELECT 1"))) {
                if (resultSet.next()) {
                    long val = resultSet.getLong(0);
                    System.out.println("SUCCESS: SELECT 1 returned: " + val);
                } else {
                    System.err.println("FAILURE: SELECT 1 query returned no rows.");
                    return 1;
                }
            }
            System.out.println("Direct Access test completed successfully.");
            return 0;
        } catch (Exception e) {
            System.err.println("Error testing Spanner connection:");
            e.printStackTrace();
            return 1;
        }
    }
}
