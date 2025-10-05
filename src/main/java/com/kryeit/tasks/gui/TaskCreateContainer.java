package com.kryeit.tasks.gui;

import com.kryeit.tasks.tasks.Task;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.List;

public class TaskCreateContainer extends SimpleContainer {

    private final ServerPlayer player;
    private final TaskDraftManager.TaskDraft draft;

    public TaskCreateContainer(int size, ServerPlayer player) {
        super(size);
        this.player = player;
        this.draft = TaskDraftManager.getDraft(player.getUUID());
        populate();
    }

    private void populate() {
        for (int i = 0; i < getContainerSize(); i++) {
            setItem(i, ItemStack.EMPTY);
        }

        setItem(10, createDescriptionItem());
        setItem(12, createItemsOrFluidItem());
        setItem(13, createManualItem());
        setItem(14, createLocationItem());
        setItem(16, createSubmitItem());
        setItem(18, createTypeSwitchItem());
        setItem(22, createExitItem());
    }

    private ItemStack createDescriptionItem() {
        ItemStack stack = Items.OAK_HANGING_SIGN.getDefaultInstance();
        stack.set(DataComponents.ITEM_NAME, Component.literal("Description")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW).withItalic(false)));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.literal("Click to change the description")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(false)));
        lore.add(Component.literal("Current: " + (draft.description == null ? "NONE" : draft.description))
                .withStyle(Style.EMPTY.withColor(ChatFormatting.WHITE).withItalic(false)));
        lore.add(Component.literal("Shift+Click to clear")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY).withItalic(false)));

        stack.set(DataComponents.LORE, new ItemLore(lore));
        return stack;
    }

    private ItemStack createTypeSwitchItem() {
        ItemStack stack = Items.NETHER_STAR.getDefaultInstance();
        stack.set(DataComponents.ITEM_NAME, Component.literal("Switch Type")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW).withItalic(false)));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.literal("Click to switch task type")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(false)));
        lore.add(Component.literal(""));

        ChatFormatting itemsColor = draft.type == Task.Type.ITEMS ? ChatFormatting.GREEN : ChatFormatting.GRAY;
        ChatFormatting fluidsColor = draft.type == Task.Type.FLUIDS ? ChatFormatting.GREEN : ChatFormatting.GRAY;

        lore.add(Component.literal("ITEMS").withStyle(Style.EMPTY.withColor(itemsColor).withItalic(false)));
        lore.add(Component.literal("FLUIDS").withStyle(Style.EMPTY.withColor(fluidsColor).withItalic(false)));

        stack.set(DataComponents.LORE, new ItemLore(lore));
        return stack;
    }

    private ItemStack createItemsOrFluidItem() {
        if (draft.type == Task.Type.ITEMS) {
            return createItemsItem();
        } else {
            return createFluidItem();
        }
    }

    private ItemStack createItemsItem() {
        ItemStack stack = Items.CHEST.getDefaultInstance();
        stack.set(DataComponents.ITEM_NAME, Component.literal("Items")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW).withItalic(false)));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.literal("Drop items here")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(false)));

        if (draft.items.isEmpty()) {
            lore.add(Component.literal("Current: NONE")
                    .withStyle(Style.EMPTY.withColor(ChatFormatting.WHITE).withItalic(false)));
        } else {
            lore.add(Component.literal("Current:")
                    .withStyle(Style.EMPTY.withColor(ChatFormatting.WHITE).withItalic(false)));
            for (ItemStack item : draft.items) {
                lore.add(Component.literal("  " + item.getCount() + "x " + item.getHoverName().getString())
                        .withStyle(Style.EMPTY.withColor(ChatFormatting.AQUA).withItalic(false)));
            }
        }
        lore.add(Component.literal("Shift+Click to clear")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY).withItalic(false)));

        stack.set(DataComponents.LORE, new ItemLore(lore));
        return stack;
    }

    private ItemStack createFluidItem() {
        ItemStack stack = Items.WATER_BUCKET.getDefaultInstance();
        stack.set(DataComponents.ITEM_NAME, Component.literal("Fluid")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW).withItalic(false)));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.literal("Click to set fluid description")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(false)));
        lore.add(Component.literal("Current: " + (draft.fluidDescription == null ? "NONE" : draft.fluidDescription))
                .withStyle(Style.EMPTY.withColor(ChatFormatting.WHITE).withItalic(false)));
        lore.add(Component.literal("Shift+Click to clear")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY).withItalic(false)));

        stack.set(DataComponents.LORE, new ItemLore(lore));
        return stack;
    }

    private ItemStack createManualItem() {
        ItemStack stack = draft.manual ? Items.LIME_DYE.getDefaultInstance() : Items.GRAY_DYE.getDefaultInstance();
        stack.set(DataComponents.ITEM_NAME, Component.literal("Manual Review")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW).withItalic(false)));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.literal("Click to toggle")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(false)));
        lore.add(Component.literal("Current: " + (draft.manual ? "YES" : "NO"))
                .withStyle(Style.EMPTY.withColor(ChatFormatting.WHITE).withItalic(false)));
        lore.add(Component.literal("Shift+Click to reset")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY).withItalic(false)));

        stack.set(DataComponents.LORE, new ItemLore(lore));
        return stack;
    }

    private ItemStack createLocationItem() {
        ItemStack stack = Items.COMPASS.getDefaultInstance();
        stack.set(DataComponents.ITEM_NAME, Component.literal("Location")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW).withItalic(false)));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.literal("Click to set current location")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(false)));

        if (draft.x == null) {
            lore.add(Component.literal("Current: NONE")
                    .withStyle(Style.EMPTY.withColor(ChatFormatting.WHITE).withItalic(false)));
        } else {
            lore.add(Component.literal("Current: " + draft.x + ", " + draft.y + ", " + draft.z)
                    .withStyle(Style.EMPTY.withColor(ChatFormatting.WHITE).withItalic(false)));
        }
        lore.add(Component.literal("Shift+Click to clear")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY).withItalic(false)));

        stack.set(DataComponents.LORE, new ItemLore(lore));
        return stack;
    }

    private ItemStack createSubmitItem() {
        ItemStack stack = Items.LIME_CONCRETE.getDefaultInstance();
        stack.set(DataComponents.ITEM_NAME, Component.literal("Create Task")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.GREEN).withItalic(false)));

        List<Component> lore = new ArrayList<>();

        boolean hasGoals = draft.type == Task.Type.ITEMS ? !draft.items.isEmpty() : draft.fluidDescription != null;
        boolean canSubmit = draft.description != null && hasGoals
                && draft.x != null && draft.y != null && draft.z != null;

        if (canSubmit) {
            lore.add(Component.literal("Click to create task")
                    .withStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(false)));
        } else {
            lore.add(Component.literal("Cannot create task")
                    .withStyle(Style.EMPTY.withColor(ChatFormatting.RED).withItalic(false)));
            if (draft.description == null) {
                lore.add(Component.literal("  Missing: Description")
                        .withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_RED).withItalic(false)));
            }
            if (!hasGoals) {
                String goalType = draft.type == Task.Type.ITEMS ? "Items" : "Fluid";
                lore.add(Component.literal("  Missing: " + goalType)
                        .withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_RED).withItalic(false)));
            }
            if (draft.x == null) {
                lore.add(Component.literal("  Missing: Location")
                        .withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_RED).withItalic(false)));
            }
        }

        stack.set(DataComponents.LORE, new ItemLore(lore));
        return stack;
    }

    private ItemStack createExitItem() {
        ItemStack stack = Items.BARRIER.getDefaultInstance();
        stack.set(DataComponents.ITEM_NAME, Component.literal("Exit")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.RED).withItalic(false)));
        return stack;
    }

    public void handleSlotClick(int slotId, ServerPlayer player, boolean shift) {
        if (shift) {
            handleShiftClick(slotId);
            return;
        }

        switch (slotId) {
            case 10 -> {
                ChatInputHandler.promptForInput(player, "description", input -> {
                    draft.description = input;
                    TaskCreateMenuProvider.open(player);
                });
                player.closeContainer();
            }
            case 12 -> {
                if (draft.type == Task.Type.FLUIDS) {
                    ChatInputHandler.promptForInput(player, "fluid description", input -> {
                        draft.fluidDescription = input;
                        TaskCreateMenuProvider.open(player);
                    });
                    player.closeContainer();
                }
            }
            case 13 -> {
                draft.manual = !draft.manual;
                populate();
            }
            case 14 -> {
                draft.x = (int) player.getX();
                draft.y = (int) player.getY();
                draft.z = (int) player.getZ();
                populate();
            }
            case 16 -> {
                boolean hasGoals = draft.type == Task.Type.ITEMS ? !draft.items.isEmpty() : draft.fluidDescription != null;
                if (draft.description != null && hasGoals
                        && draft.x != null && draft.y != null && draft.z != null) {
                    createTask();
                    player.closeContainer();
                }
            }
            case 18 -> {
                draft.type = draft.type == Task.Type.ITEMS ? Task.Type.FLUIDS : Task.Type.ITEMS;
                populate();
            }
        }
    }

    private void handleShiftClick(int slotId) {
        switch (slotId) {
            case 10 -> draft.clearDescription();
            case 12 -> {
                if (draft.type == Task.Type.ITEMS) {
                    draft.clearItems();
                } else {
                    draft.clearFluidDescription();
                }
            }
            case 13 -> draft.clearManual();
            case 14 -> draft.clearLocation();
        }
        populate();
    }

    public void handleItemDrop(int slotId, ItemStack stack) {
        if (slotId == 12 && draft.type == Task.Type.ITEMS) {
            draft.items.add(stack.copy());
            populate();
        }
    }

    private void createTask() {
        List<ItemStack> goals = draft.type == Task.Type.ITEMS ? draft.items : List.of();

        Task.createTask(
                player.getUUID(),
                draft.description,
                draft.type,
                goals,
                draft.manual,
                draft.x,
                draft.y,
                draft.z
        );

        TaskDraftManager.clearDraft(player.getUUID());
        player.sendSystemMessage(Component.literal("Task created successfully")
                .withStyle(ChatFormatting.GREEN));
    }
}