package me.m56738.gizmo.fabric.api;

import me.m56738.gizmo.fabric.server.FabricServerDisplayCubeGizmo;
import me.m56738.gizmo.fabric.server.FabricServerGizmoFactory;
import me.m56738.gizmo.modded.server.ModdedServerGizmosBase;
import me.m56738.gizmo.modded.server.ServerGizmoFactory;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class FabricServerGizmos extends ModdedServerGizmosBase {
    private FabricServerGizmos() {
    }

    public static FabricServerGizmos create() {
        return new FabricServerGizmos();
    }

    @Override
    protected boolean canSend(ServerPlayer player, CustomPacketPayload.Type<?> type) {
        return ServerPlayNetworking.canSend(player, type);
    }

    @Override
    protected void sendPayload(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }

    @Override
    protected ServerGizmoFactory createFallbackFactory(ServerPlayer player) {
        return new FabricServerGizmoFactory(player);
    }

    @Override
    public boolean isGizmo(Entity entity) {
        return entity.getAttachedOrElse(FabricServerDisplayCubeGizmo.GIZMO_MARKER, false);
    }
}
