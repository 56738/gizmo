package me.m56738.gizmo.fabric;

import me.m56738.gizmo.modded.network.BoxGizmoPayload;
import me.m56738.gizmo.modded.network.CircleGizmoPayload;
import me.m56738.gizmo.modded.network.LineGizmoPayload;
import me.m56738.gizmo.modded.network.PointGizmoPayload;
import me.m56738.gizmo.modded.network.RemoveGizmoPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class GizmoMod implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.clientboundPlay().register(PointGizmoPayload.TYPE, PointGizmoPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(LineGizmoPayload.TYPE, LineGizmoPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CircleGizmoPayload.TYPE, CircleGizmoPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(BoxGizmoPayload.TYPE, BoxGizmoPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(RemoveGizmoPayload.TYPE, RemoveGizmoPayload.STREAM_CODEC);
    }
}
