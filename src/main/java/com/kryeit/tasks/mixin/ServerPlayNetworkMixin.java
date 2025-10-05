package com.kryeit.tasks.mixin;

import com.kryeit.tasks.GerenteClient;
import com.kryeit.tasks.Tasks;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerPlayNetworkMixin {
    @Shadow
    public ServerPlayer player;

    @Inject(method = "handleChat", at = @At("HEAD"), cancellable = true)
    private void onChatMessage(ServerboundChatPacket packet, CallbackInfo ci) {
        boolean muted = Tasks.GERENTE.getCachedJoinInfo(player.getUUID())
                .map(GerenteClient.PlayerJoinInfo::muted)
                .orElse(false);

        if (muted) ci.cancel();
    }
}