package com.kryeit.tasks.gui.create_task;

import com.kryeit.tasks.tasks.Task;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class TaskCreateMenu extends AbstractContainerMenu {
    private final Container container;
    private final int containerRows;

    public static TaskCreateMenu threeRows(int containerId, Inventory playerInventory, Container container) {
        return new TaskCreateMenu(MenuType.GENERIC_9x3, containerId, playerInventory, container, 3);
    }

    public TaskCreateMenu(MenuType<?> type, int containerId, Inventory playerInventory, Container container, int rows) {
        super(type, containerId);
        checkContainerSize(container, rows * 9);
        this.container = container;
        this.containerRows = rows;
        container.startOpen(playerInventory.player);
        int i = (this.containerRows - 4) * 18;

        for(int j = 0; j < this.containerRows; ++j) {
            for(int k = 0; k < 9; ++k) {
                this.addSlot(new ItemDropSlot(container, k + j * 9, 8 + k * 18, 18 + j * 18));
            }
        }

        for(int l = 0; l < 3; ++l) {
            for(int j1 = 0; j1 < 9; ++j1) {
                this.addSlot(new Slot(playerInventory, j1 + l * 9 + 9, 8 + j1 * 18, 103 + l * 18 + i));
            }
        }

        for(int i1 = 0; i1 < 9; ++i1) {
            this.addSlot(new Slot(playerInventory, i1, 8 + i1 * 18, 161 + i));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index >= this.containerRows * 9) {
            ItemStack stack = this.slots.get(index).getItem();
            TaskCreateContainer container = (TaskCreateContainer) this.container;

            if (!stack.isEmpty() && container.getDraft().type == Task.Type.ITEMS) {
                container.handleItemDrop(11, stack);
                this.slots.get(index).set(ItemStack.EMPTY);
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }

    @Override
    public void clicked(int slotId, int dragType, ClickType clickType, Player p) {
        ServerPlayer player = (ServerPlayer) p;
        TaskCreateContainer container = (TaskCreateContainer) this.container;

        if (slotId < 0 || slotId >= this.containerRows * 9) return;

        // Handle item drops on slot 11 BEFORE calling super
        if (slotId == 11 && clickType == ClickType.PICKUP && dragType == 0 &&
                container.getDraft().type == Task.Type.ITEMS) {
            ItemStack cursorStack = this.getCarried();
            if (!cursorStack.isEmpty()) {
                container.handleItemDrop(11, cursorStack);
                this.setCarried(ItemStack.EMPTY);
                return;
            }
        }

        super.clicked(slotId, dragType, clickType, p);

        // Handle right-clicks for time selectors
        if (clickType == ClickType.PICKUP && dragType == 1) {
            if (slotId == 14) {
                container.getDraft().cycleAdLifetime(false);
                container.populate();
                return;
            } else if (slotId == 15) {
                container.getDraft().cycleResolutionLifetime(false);
                container.populate();
                return;
            }
        }

        // Handle left clicks
        if (clickType == ClickType.PICKUP && dragType == 0) {
            container.handleSlotClick(slotId, player, false);
        } else if (clickType == ClickType.QUICK_MOVE) {
            container.handleSlotClick(slotId, player, true);
        }
    }

    private static class ItemDropSlot extends Slot {
        public ItemDropSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return this.getSlotIndex() == 11;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }
    }
}