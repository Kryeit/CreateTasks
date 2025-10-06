package com.kryeit.tasks.gui.create_task;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class TaskCreateMenuProvider implements MenuProvider {
    
    @Override
    public Component getDisplayName() {
        return Component.literal("Create Task");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return TaskCreateMenu.threeRows(containerId, playerInventory, 
                new TaskCreateContainer(9 * 3, (ServerPlayer) player));
    }

    public static void open(ServerPlayer player) {
        player.openMenu(new TaskCreateMenuProvider());
    }
}