package me.m56738.gizmo.fabric.client;

import me.m56738.gizmo.modded.client.ClientGizmoManager;
import me.m56738.gizmo.modded.network.BoxGizmoPayload;
import me.m56738.gizmo.modded.network.CircleGizmoPayload;
import me.m56738.gizmo.modded.network.LineGizmoPayload;
import me.m56738.gizmo.modded.network.PointGizmoPayload;
import me.m56738.gizmo.modded.network.RemoveGizmoPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.SubmitRenderPhases;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

public class GizmoClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(PointGizmoPayload.TYPE,
                (payload, context) -> ClientGizmoManager.INSTANCE.handlePoint(payload.packet()));
        ClientPlayNetworking.registerGlobalReceiver(LineGizmoPayload.TYPE,
                (payload, context) -> ClientGizmoManager.INSTANCE.handleLine(payload.packet()));
        ClientPlayNetworking.registerGlobalReceiver(CircleGizmoPayload.TYPE,
                (payload, context) -> ClientGizmoManager.INSTANCE.handleCircle(payload.packet()));
        ClientPlayNetworking.registerGlobalReceiver(BoxGizmoPayload.TYPE,
                (payload, context) -> ClientGizmoManager.INSTANCE.handleBox(payload.packet()));
        ClientPlayNetworking.registerGlobalReceiver(RemoveGizmoPayload.TYPE,
                (payload, context) -> ClientGizmoManager.INSTANCE.handleRemove(payload.packet()));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> ClientGizmoManager.INSTANCE.clear());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientGizmoManager.INSTANCE.clear());

        ClientTickEvents.END_LEVEL_TICK.register(level -> ClientGizmoManager.INSTANCE.tick());
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> ClientGizmoManager.INSTANCE.submitGizmos(
                context.levelState().cameraRenderState,
                context.submitNodeCollector(),
                node -> context.submitNodeCollector().submitCustom(SubmitRenderPhases.ALWAYS_ON_TOP, node)));
    }
}
