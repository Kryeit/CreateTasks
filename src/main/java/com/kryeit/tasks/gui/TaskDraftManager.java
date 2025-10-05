package com.kryeit.tasks.gui;

import com.kryeit.tasks.tasks.Task;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TaskDraftManager {

    private static final Map<UUID, TaskDraft> DRAFTS = new ConcurrentHashMap<>();

    public static TaskDraft getDraft(UUID player) {
        return DRAFTS.computeIfAbsent(player, k -> new TaskDraft());
    }

    public static void clearDraft(UUID player) {
        DRAFTS.remove(player);
    }

    public static class TaskDraft {
        public String description = null;
        public Task.Type type = Task.Type.ITEMS;
        public List<ItemStack> items = new ArrayList<>();
        public String fluidDescription = null;
        public boolean manual = false;
        public Integer x = null;
        public Integer y = null;
        public Integer z = null;

        public void clearItems() {
            items.clear();
        }

        public void clearFluidDescription() {
            fluidDescription = null;
        }

        public void clearDescription() {
            description = null;
        }

        public void clearType() {
            type = Task.Type.ITEMS;
        }

        public void clearManual() {
            manual = false;
        }

        public void clearLocation() {
            x = null;
            y = null;
            z = null;
        }
    }
}