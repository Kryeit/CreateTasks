package com.kryeit.tasks.gui.create_task;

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
        public int adLifetimeIndex = 2; // Default to 3h
        public int resolutionLifetimeIndex = 2; // Default to 8h
        public Integer x = null;
        public Integer y = null;
        public Integer z = null;

        private static final int[] AD_INTERVALS = {1, 2, 3, 5, 12, 24, 48}; // hours, 2d = 48h
        private static final String[] AD_LABELS = {"1h", "2h", "3h", "5h", "12h", "24h", "2d"};

        private static final int[] RESOLUTION_INTERVALS = {2, 4, 8, 12, 24, 72, 168}; // hours
        private static final String[] RESOLUTION_LABELS = {"2h", "4h", "8h", "12h", "24h", "3d", "7d"};

        public int getAdLifetimeHours() {
            return AD_INTERVALS[adLifetimeIndex];
        }

        public String getAdLifetimeLabel() {
            return AD_LABELS[adLifetimeIndex];
        }

        public int getResolutionLifetimeHours() {
            return RESOLUTION_INTERVALS[resolutionLifetimeIndex];
        }

        public String getResolutionLifetimeLabel() {
            return RESOLUTION_LABELS[resolutionLifetimeIndex];
        }

        public void cycleAdLifetime(boolean forward) {
            if (forward) {
                adLifetimeIndex = (adLifetimeIndex + 1) % AD_INTERVALS.length;
            } else {
                adLifetimeIndex = (adLifetimeIndex - 1 + AD_INTERVALS.length) % AD_INTERVALS.length;
            }
        }

        public void cycleResolutionLifetime(boolean forward) {
            if (forward) {
                resolutionLifetimeIndex = (resolutionLifetimeIndex + 1) % RESOLUTION_INTERVALS.length;
            } else {
                resolutionLifetimeIndex = (resolutionLifetimeIndex - 1 + RESOLUTION_INTERVALS.length) % RESOLUTION_INTERVALS.length;
            }
        }

        public void clearItems() {
            items.clear();
        }

        public void clearFluidDescription() {
            fluidDescription = null;
        }

        public void clearDescription() {
            description = null;
        }

        public void clearLocation() {
            x = null;
            y = null;
            z = null;
        }
    }
}