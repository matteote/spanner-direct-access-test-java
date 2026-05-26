package com.corebanking.spanner.test;

import com.google.cloud.spanner.*;
import jakarta.annotation.PostConstruct;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

@Singleton
public class SpannerConnectionManager {

    @Inject
    SpannerConfig spannerConfig;

    private DatabaseClient dbClient;

    @PostConstruct
    void init() {
        final DatabaseId id = DatabaseId.of(
            spannerConfig.projectId(),
            spannerConfig.instanceId(),
            spannerConfig.databaseId()
        );
        Spanner spanner = SpannerOptions.newBuilder()
            //.setEnableDirectAccess(true)
            .build()
            .getService();
        dbClient = spanner.getDatabaseClient(id);
    }

    public DatabaseClient getConnection() {
        return dbClient;
    }
}
