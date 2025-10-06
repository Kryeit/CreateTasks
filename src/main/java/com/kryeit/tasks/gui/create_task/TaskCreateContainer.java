package com.kryeit.tasks.gui.create_task;

import com.kryeit.tasks.tasks.Task;
import com.kryeit.tasks.tasks.TaskContainerUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.entity.BlockEntity;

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

    public void populate() {
        for (int i = 0; i < getContainerSize(); i++) {
            setItem(i, ItemStack.EMPTY);
        }

        for (int i = 0; i < 9; i++) {
            setItem(i, createPaneItem());
        }
        for (int i = 18; i < 27; i++) {
            setItem(i, createPaneItem());
        }
        setItem(9, createPaneItem());
        setItem(17, createPaneItem());

        setItem(10, createDescriptionItem());
        setItem(11, createItemsOrFluidItem());
        setItem(12, createManualItem());
        setItem(13, createLocationItem());
        setItem(14, createAdLifetimeItem());
        setItem(15, createResolutionLifetimeItem());
        setItem(16, createSubmitItem());
        setItem(22, createTypeSwitchItem());
    }

    private ItemStack createPaneItem() {
        ItemStack stack = null;
        switch (draft.type) {
            case ITEMS -> stack = Items.ORANGE_STAINED_GLASS_PANE.getDefaultInstance();
            case FLUIDS -> stack = Items.CYAN_STAINED_GLASS_PANE.getDefaultInstance();
        }

        if (stack == null) {
            stack = Items.GRAY_STAINED_GLASS_PANE.getDefaultInstance();
        }

        stack.set(DataComponents.ITEM_NAME, Component.literal(" "));
        return stack;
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
        stack.set(DataComponents.ITEM_NAME, Component.literal("Do you want to be given the items manually?")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW).withItalic(false)));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.literal("Click to toggle")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(false)));
        lore.add(Component.literal("If yes, items may be given to you directly (by dropping them to you)")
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

        lore.add(Component.literal("Or run ").withStyle(Style.EMPTY.withColor(ChatFormatting.AQUA).withItalic(false)).append(
                Component.literal("/task create ").withStyle(Style.EMPTY.withColor(ChatFormatting.GOLD).withItalic(false)).append(
                        Component.literal("again but looking at the CONTAINER you want to link")
                                .withStyle(Style.EMPTY.withColor(ChatFormatting.AQUA).withItalic(false))
                )
        ));

        if (draft.x == null) {
            lore.add(Component.literal("Current: NONE")
                    .withStyle(Style.EMPTY.withColor(ChatFormatting.WHITE).withItalic(false)));
        } else {
            lore.add(Component.literal("Current: " + draft.x + ", " + draft.y + ", " + draft.z)
                    .withStyle(Style.EMPTY.withColor(ChatFormatting.WHITE).withItalic(false)));

            BlockEntity be = TaskContainerUtil.getContainer(new BlockPos(draft.x, draft.y, draft.z));

            String message = be != null ? " (linked to " + be.getBlockState().getBlock().getName().getString() + ")" : " (not linked to any SUITABLE container) (CHEST/BARREL/FLUID_INTERFACE/ITEM_INTERFACE)";
            lore.add(Component.literal(message)
                    .withStyle(Style.EMPTY.withColor(ChatFormatting.RED).withItalic(false)));

        }
        lore.add(Component.literal("Shift+Click to clear")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY).withItalic(false)));

        stack.set(DataComponents.LORE, new ItemLore(lore));
        return stack;
    }

    private ItemStack createAdLifetimeItem() {
        ItemStack stack = Items.CLOCK.getDefaultInstance();
        stack.set(DataComponents.ITEM_NAME, Component.literal("Ad Lifetime")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW).withItalic(false)));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.literal("The time interval the ad will be active")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(false)));
        lore.add(Component.literal("Current: " + draft.getAdLifetimeLabel())
                .withStyle(Style.EMPTY.withColor(ChatFormatting.WHITE).withItalic(false)));
        lore.add(Component.literal("Left click: next | Right click: previous")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY).withItalic(false)));

        stack.set(DataComponents.LORE, new ItemLore(lore));
        return stack;
    }

    private ItemStack createResolutionLifetimeItem() {
        ItemStack stack = Items.CLOCK.getDefaultInstance();
        stack.set(DataComponents.ITEM_NAME, Component.literal("Resolution Lifetime")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW).withItalic(false)));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.literal("The time interval the asignee has to complete the task")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(false)));
        lore.add(Component.literal("Current: " + draft.getResolutionLifetimeLabel())
                .withStyle(Style.EMPTY.withColor(ChatFormatting.WHITE).withItalic(false)));
        lore.add(Component.literal("Left click: next | Right click: previous")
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
            case 11 -> {
                if (draft.type == Task.Type.FLUIDS) {
                    ChatInputHandler.promptForInput(player, "fluid description", input -> {
                        draft.fluidDescription = input;
                        TaskCreateMenuProvider.open(player);
                    });
                    player.closeContainer();
                }
            }
            case 12 -> {
                draft.manual = !draft.manual;
                populate();
            }
            case 13 -> {
                draft.x = (int) player.getX();
                draft.y = (int) player.getY();
                draft.z = (int) player.getZ();
                populate();
            }
            case 14 -> {
                draft.cycleAdLifetime(true);
                populate();
            }
            case 15 -> {
                draft.cycleResolutionLifetime(true);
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
            case 22 -> {
                draft.type = draft.type == Task.Type.ITEMS ? Task.Type.FLUIDS : Task.Type.ITEMS;
                populate();
            }
        }
    }

    private void handleShiftClick(int slotId) {
        switch (slotId) {
            case 10 -> draft.clearDescription();
            case 11 -> {
                if (draft.type == Task.Type.ITEMS) {
                    draft.clearItems();
                } else {
                    draft.clearFluidDescription();
                }
            }
            case 13 -> draft.clearLocation();
        }
        populate();
    }

    public void handleItemDrop(int slotId, ItemStack stack) {
        if (slotId == 11 && draft.type == Task.Type.ITEMS) {
            ItemStack copy = stack.copy();
            draft.items.add(copy);
            populate();
        }
    }

    public TaskDraftManager.TaskDraft getDraft() {
        return draft;
    }

    private void createTask() {
        List<ItemStack> goals = draft.type == Task.Type.ITEMS ? draft.items : List.of();

        try {
            Task.createTask(
                    player.getUUID(),
                    draft.description,
                    draft.type,
                    goals,
                    draft.manual,
                    draft.x,
                    draft.y,
                    draft.z,
                    draft.getAdLifetimeHours(),
                    draft.getResolutionLifetimeHours()
            );

            TaskDraftManager.clearDraft(player.getUUID());
            player.sendSystemMessage(Component.literal("Task created successfully")
                    .withStyle(ChatFormatting.GREEN));
        } catch (Exception e) {
            player.sendSystemMessage(Component.literal("Failed to create task: " + e.getMessage())
                    .withStyle(ChatFormatting.RED));
        }
    }
}