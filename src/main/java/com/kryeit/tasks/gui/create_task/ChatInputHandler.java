package com.kryeit.tasks.gui.create_task;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

@EventBusSubscriber(modid = "tasks")
public class ChatInputHandler {

    private static final Map<UUID, InputContext> AWAITING_INPUT = new ConcurrentHashMap<>();

    public static void promptForInput(ServerPlayer player, String field, Consumer<String> callback) {
        AWAITING_INPUT.put(player.getUUID(), new InputContext(field, callback));
        player.sendSystemMessage(Component.literal("Type your " + field + " in chat (or type 'cancel' to cancel)"));
    }

    @SubscribeEvent
    public static void onChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        InputContext context = AWAITING_INPUT.get(player.getUUID());

        if (context != null) {
            event.setCanceled(true);
            String message = event.getRawText();

            AWAITING_INPUT.remove(player.getUUID());

            if (message.equalsIgnoreCase("cancel")) {
                player.sendSystemMessage(Component.literal("Input cancelled"));
                TaskCreateMenuProvider.open(player);
                return;
            }

            context.callback.accept(message);
        }
    }

    @SubscribeEvent
    public static void onPlayerDisconnect(PlayerEvent.PlayerLoggedOutEvent event) {
        AWAITING_INPUT.remove(event.getEntity().getUUID());
    }

    private record InputContext(String field, Consumer<String> callback) {}
}