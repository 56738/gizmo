package me.m56738.gizmo.neoforge.api;

import me.m56738.gizmo.modded.server.ModdedServerGizmosBase;
import me.m56738.gizmo.modded.server.ServerGizmoFactory;
import me.m56738.gizmo.neoforge.GizmoMod;
import me.m56738.gizmo.neoforge.server.NeoForgeServerGizmoFactory;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;

public class NeoForgeServerGizmos extends ModdedServerGizmosBase {
    private NeoForgeServerGizmos() {
    }

    public static NeoForgeServerGizmos create() {
        return new NeoForgeServerGizmos();
    }

    @Override
    protected boolean canSend(ServerPlayer player, CustomPacketPayload.Type<?> type) {
        return player.connection.hasChannel(type);
    }

    @Override
    protected void sendPayload(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    @Override
    protected ServerGizmoFactory createFallbackFactory(ServerPlayer player) {
        return new NeoForgeServerGizmoFactory(player);
    }

    @Override
    public boolean isGizmo(Entity entity) {
        return entity.getExistingData(GizmoMod.GIZMO_MARKER).orElse(false);
    }
}
