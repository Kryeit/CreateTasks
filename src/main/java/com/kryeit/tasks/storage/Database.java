package com.kryeit.tasks.storage;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kryeit.tasks.Config;
import com.kryeit.tasks.tasks.Task;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.jackson2.Jackson2Plugin;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class Database {
    public static ObjectMapper MAPPER = new ObjectMapper();
    private static final Jdbi JDBI;

    static {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setUsername(Config.DB_USER);
        hikariConfig.setPassword(Config.DB_PASSWORD);
        hikariConfig.setJdbcUrl(Config.DB_URL);

        JDBI = Jdbi.create(new HikariDataSource(hikariConfig));
        JDBI.installPlugin(new Jackson2Plugin());

        JDBI.registerRowMapper(Task.class, (rs, ctx) -> {
            try {
                return new Task(
                        rs.getLong("id"),
                        UUID.fromString(rs.getString("player")),
                        rs.getString("assignee") != null ? UUID.fromString(rs.getString("assignee")) : null,
                        rs.getString("description"),
                        Task.Type.valueOf(rs.getString("type")),
                        MAPPER.readValue(rs.getString("goals"), new TypeReference<List<String>>() {}),
                        Task.Status.valueOf(rs.getString("status")),
                        rs.getBoolean("manual"),
                        rs.getInt("x"),
                        rs.getInt("y"),
                        rs.getInt("z"),
                        rs.getLong("ad_lifetime"),
                        rs.getLong("resolution_lifetime"),
                        rs.getTimestamp("creation"),
                        rs.getTimestamp("acceptation"),
                        rs.getTimestamp("completion")
                );
            } catch (JsonProcessingException e) {
                throw new SQLException("Failed to parse goals JSON", e);
            }
        });
    }

    public static Jdbi getJdbi() {
        return JDBI;
    }
}