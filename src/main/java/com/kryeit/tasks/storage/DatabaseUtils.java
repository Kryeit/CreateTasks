package com.kryeit.tasks.storage;

import com.kryeit.tasks.tasks.Task;
import org.jdbi.v3.core.Jdbi;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.UUID;

public class DatabaseUtils {
    public static void createTables() {
        Jdbi jdbi = Database.getJdbi();

        jdbi.withHandle(handle -> {

            // Create tasks table
            handle.execute("""
                    CREATE TABLE IF NOT EXISTS tasks (
                        id SERIAL PRIMARY KEY,
                        player UUID NOT NULL,
                        assignee UUID,
                        description TEXT NOT NULL,
                        type VARCHAR(50) NOT NULL,
                        goals jsonb NOT NULL,
                        status VARCHAR(50) NOT NULL,
                        manual BOOLEAN NOT NULL,
                        x INT NOT NULL,
                        y INT NOT NULL,
                        z INT NOT NULL,
                        ad_lifetime BIGINT NOT NULL,
                        resolution_lifetime BIGINT NOT NULL,
                        creation TIMESTAMP NOT NULL DEFAULT NOW(),
                        acceptation TIMESTAMP,
                        completion TIMESTAMP
                    );
                    """);

            return null;
        });

    }



}
