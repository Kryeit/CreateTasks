package com.kryeit.tasks;

import com.kryeit.tasks.commands.TaskCommands;
import com.kryeit.tasks.storage.DatabaseUtils;
import com.mojang.brigadier.CommandDispatcher;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.UUID;

@Mod(Tasks.MODID)
public class Tasks {
    public static final String MODID = "tasks";

    public Tasks() {
        DatabaseUtils.createTables();
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Pre event) {
    }

    @SubscribeEvent
    public void onCommandRegistration(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        TaskCommands.register(dispatcher);
    }

    public static boolean checkPermission(UUID playerUUID, String permission) {
        User user = LuckPermsProvider.get().getUserManager().getUser(playerUUID);
        return user != null && user.getCachedData().getPermissionData().checkPermission(permission).asBoolean();
    }
}
