package me.m56738.gizmo.modded.server;

import me.m56738.gizmo.api.GizmoFactory;
import me.m56738.gizmo.modded.api.ModdedServerGizmos;
import me.m56738.gizmo.modded.network.GizmoPayloads;
import me.m56738.gizmo.protocol.GizmoPacket;
import me.m56738.gizmo.protocol.GizmoPacketSender;
import me.m56738.gizmo.protocol.ProtocolGizmoFactory;
import me.m56738.gizmo.protocol.ProtocolGizmoTracker;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

@ApiStatus.Internal
public abstract class ModdedServerGizmosBase implements ModdedServerGizmos {
    private final Map<ServerPlayer, ProtocolGizmoTracker> trackers = new WeakHashMap<>();

    protected abstract boolean canSend(ServerPlayer player, CustomPacketPayload.Type<?> type);

    protected abstract void sendPayload(ServerPlayer player, CustomPacketPayload payload);

    protected abstract ServerGizmoFactory createFallbackFactory(ServerPlayer player);

    @Override
    public GizmoFactory player(ServerPlayer player) {
        ProtocolGizmoTracker tracker = trackers.computeIfAbsent(player, ignored -> new ProtocolGizmoTracker());
        GizmoPacketSender sender = new GizmoPacketSender() {
            @Override
            public boolean supports(String channel) {
                if (player.hasDisconnected()) {
                    return false;
                }
                CustomPacketPayload.Type<?> type = GizmoPayloads.typeForChannel(channel);
                return type != null && canSend(player, type);
            }

            @Override
            public void send(GizmoPacket packet) {
                if (player.hasDisconnected()) {
                    return;
                }
                CustomPacketPayload payload = GizmoPayloads.toPayload(packet);
                if (canSend(player, payload.type())) {
                    sendPayload(player, payload);
                }
            }
        };
        return new ProtocolGizmoFactory(sender, tracker, () -> createFallbackFactory(player));
    }

    @Override
    public void close() {
        List<ProtocolGizmoTracker> snapshot = new ArrayList<>(trackers.values());
        trackers.clear();
        for (ProtocolGizmoTracker tracker : snapshot) {
            tracker.hideAll();
        }
    }
}
