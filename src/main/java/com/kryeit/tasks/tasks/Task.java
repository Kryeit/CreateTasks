package com.kryeit.tasks.tasks;

import com.kryeit.tasks.ItemStackUtils;
import com.kryeit.tasks.storage.Database;
import it.unimi.dsi.fastutil.Hash;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import org.jdbi.v3.core.mapper.reflect.ColumnName;
import org.jdbi.v3.json.Json;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public record Task(
        long id, UUID player, UUID assignee,
        String description, Type type,
        @ColumnName("goals") @Json List<String> goals,
        Status status,
        boolean manual,
        int x, int y, int z,
        Timestamp creation, Timestamp completion
) {

    public static void createTask(UUID player, String description, Type type, List<ItemStack> items, boolean manual, int x, int y, int z) {
        List<String> goals = new ArrayList<>();
        for (ItemStack item : items) {
            String key = ItemStackUtils.serialize(item);
            goals.add(key);
        }

        Database.getJdbi().withHandle(handle ->
                handle.createUpdate("""
                        INSERT INTO tasks (player, description, type, goals, status, manual, x, y, z)
                        VALUES (:player, :description, :type, :goals::jsonb, 'PENDING', :manual, :x, :y, :z)
                        """)
                        .bind("player", player)
                        .bind("description", description)
                        .bind("type", type.name())
                        .bind("goals", goals)
                        .bind("manual", manual)
                        .bind("x", x)
                        .bind("y", y)
                        .bind("z", z)
                        .execute()
        );
    }

    public enum Type {
        ITEMS,
        FLUIDS,
    }

    public enum Status {
        PENDING,
        ACCEPTED,
        COMPLETED,
        WITHDRAWN,
        DELETED,
        CANCELLED,
    }
}
