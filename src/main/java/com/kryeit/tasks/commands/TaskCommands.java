package com.kryeit.tasks.commands;

import com.kryeit.tasks.gui.create_task.TaskCreateContainer;
import com.kryeit.tasks.gui.create_task.TaskCreateMenuProvider;
import com.kryeit.tasks.gui.create_task.TaskDraftManager;
import com.kryeit.tasks.tasks.Task;
import com.kryeit.tasks.tasks.TaskContainerUtil;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class TaskCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("task")
                .then(Commands.literal("create")
                        .executes(TaskCommands::createTask))
                .then(Commands.literal("list")
                        .executes(TaskCommands::listTasks))
                .then(Commands.literal("accept")
                        .then(Commands.argument("taskId", StringArgumentType.string())
                                .executes(ctx -> acceptTask(ctx, StringArgumentType.getString(ctx, "taskId"))))));
    }

    private static int createTask(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();

        // Check if player is looking at a container
        BlockHitResult hitResult = (BlockHitResult) player.pick(5.0, 0.0f, false);
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = hitResult.getBlockPos();
            BlockEntity be = player.level().getBlockEntity(pos);
            TaskDraftManager.TaskDraft draft = TaskDraftManager.getDraft(player.getUUID());

            if (TaskContainerUtil.isFluidContainer(be)) {
                draft.type = Task.Type.FLUIDS;
                draft.x = pos.getX();
                draft.y = pos.getY();
                draft.z = pos.getZ();
            } else {
                draft.type = Task.Type.ITEMS;
                draft.x = pos.getX();
                draft.y = pos.getY();
                draft.z = pos.getZ();
            }
        }

        TaskCreateMenuProvider.open(player);
        return 1;
    }

    private static int listTasks(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        player.sendSystemMessage(Component.literal("Task list"));
        return 1;
    }

    private static int acceptTask(CommandContext<CommandSourceStack> ctx, String taskId) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        player.sendSystemMessage(Component.literal("Accepted task: " + taskId));
        return 1;
    }
}