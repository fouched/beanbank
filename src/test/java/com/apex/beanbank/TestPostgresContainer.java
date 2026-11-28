package com.apex.beanbank;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;

public abstract class TestPostgresContainer {

    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("apex_bank_test")
            .withUsername("apex")
            .withPassword("apex");

    static {
        POSTGRES.start();
    }
}