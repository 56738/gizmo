package me.m56738.gizmo.neoforge.client;

import me.m56738.gizmo.modded.client.ClientGizmoManager;
import me.m56738.gizmo.modded.network.BoxGizmoPayload;
import me.m56738.gizmo.modded.network.CircleGizmoPayload;
import me.m56738.gizmo.modded.network.LineGizmoPayload;
import me.m56738.gizmo.modded.network.PointGizmoPayload;
import me.m56738.gizmo.modded.network.RemoveGizmoPayload;
import me.m56738.gizmo.neoforge.GizmoMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.client.submit.RenderPhaseKeys;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@Mod(value = GizmoMod.MOD_ID, dist = Dist.CLIENT)
public class GizmoClientMod {
    public GizmoClientMod(IEventBus modBus) {
        modBus.addListener(this::onRegisterClientPayloads);
        NeoForge.EVENT_BUS.addListener(this::onLevelTick);
        NeoForge.EVENT_BUS.addListener(this::onSubmitCustomGeometry);
        NeoForge.EVENT_BUS.addListener(this::onClientLoggingIn);
        NeoForge.EVENT_BUS.addListener(this::onClientLoggingOut);
    }

    private void onRegisterClientPayloads(RegisterClientPayloadHandlersEvent event) {
        event.register(PointGizmoPayload.TYPE,
                (payload, context) -> ClientGizmoManager.INSTANCE.handlePoint(payload.packet()));
        event.register(LineGizmoPayload.TYPE,
                (payload, context) -> ClientGizmoManager.INSTANCE.handleLine(payload.packet()));
        event.register(CircleGizmoPayload.TYPE,
                (payload, context) -> ClientGizmoManager.INSTANCE.handleCircle(payload.packet()));
        event.register(BoxGizmoPayload.TYPE,
                (payload, context) -> ClientGizmoManager.INSTANCE.handleBox(payload.packet()));
        event.register(RemoveGizmoPayload.TYPE,
                (payload, context) -> ClientGizmoManager.INSTANCE.handleRemove(payload.packet()));
    }

    private void onLevelTick(LevelTickEvent.Post event) {
        // The integrated server fires this event too
        if (event.getLevel().isClientSide()) {
            ClientGizmoManager.INSTANCE.tick();
        }
    }

    private void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
        ClientGizmoManager.INSTANCE.submitGizmos(
                event.getLevelRenderState().cameraRenderState,
                event.getSubmitNodeCollector(),
                node -> event.getSubmitNodeCollector().submitSpecial(RenderPhaseKeys.ALWAYS_ON_TOP, node));
    }

    private void onClientLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        ClientGizmoManager.INSTANCE.clear();
    }

    private void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientGizmoManager.INSTANCE.clear();
    }
}
