package com.kryeit.tasks.commands;

import com.kryeit.tasks.gui.TaskCreateMenuProvider;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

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