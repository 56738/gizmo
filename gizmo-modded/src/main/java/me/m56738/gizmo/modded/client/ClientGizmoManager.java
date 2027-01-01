package me.m56738.gizmo.modded.client;

import me.m56738.gizmo.protocol.BoxGizmoPacket;
import me.m56738.gizmo.protocol.CircleGizmoPacket;
import me.m56738.gizmo.protocol.LineGizmoPacket;
import me.m56738.gizmo.protocol.PointGizmoPacket;
import me.m56738.gizmo.protocol.RemoveGizmoPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.jetbrains.annotations.ApiStatus;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

@ApiStatus.Internal
public final class ClientGizmoManager {
    public static final ClientGizmoManager INSTANCE = new ClientGizmoManager();

    private final Map<UUID, ClientGizmo> gizmos = new LinkedHashMap<>();

    private ClientGizmoManager() {
    }

    public void handlePoint(PointGizmoPacket packet) {
        ClientGizmo existing = gizmos.get(packet.id());
        if (existing instanceof ClientPointGizmo point) {
            point.update(packet);
        } else {
            gizmos.put(packet.id(), new ClientPointGizmo(packet));
        }
    }

    public void handleLine(LineGizmoPacket packet) {
        ClientGizmo existing = gizmos.get(packet.id());
        if (existing instanceof ClientLineGizmo line) {
            line.update(packet);
        } else {
            gizmos.put(packet.id(), new ClientLineGizmo(packet));
        }
    }

    public void handleCircle(CircleGizmoPacket packet) {
        ClientGizmo existing = gizmos.get(packet.id());
        if (existing instanceof ClientCircleGizmo circle) {
            circle.update(packet);
        } else {
            gizmos.put(packet.id(), new ClientCircleGizmo(packet));
        }
    }

    public void handleBox(BoxGizmoPacket packet) {
        ClientGizmo existing = gizmos.get(packet.id());
        if (existing instanceof ClientBoxGizmo box) {
            box.update(packet);
        } else {
            gizmos.put(packet.id(), new ClientBoxGizmo(packet));
        }
    }

    public void handleRemove(RemoveGizmoPacket packet) {
        gizmos.remove(packet.id());
    }

    public void clear() {
        gizmos.clear();
    }

    /**
     * Advances the interpolation of all gizmos. Called once per level tick.
     */
    public void tick() {
        gizmos.values().forEach(ClientGizmo::tick);
    }

    /**
     * Submits all gizmos for rendering in the current frame.
     *
     * @param camera           the camera state of the current frame
     * @param collector        the collector of the current frame
     * @param alwaysOnTopPhase submits a node to the always-on-top phase of the current frame
     */
    public void submitGizmos(
            CameraRenderState camera, SubmitNodeCollector collector, Consumer<SubmitNode> alwaysOnTopPhase) {
        if (gizmos.isEmpty()) {
            return;
        }
        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
        GizmoBatch batch = new GizmoBatch(camera);
        for (ClientGizmo gizmo : gizmos.values()) {
            batch.nextGizmo();
            gizmo.emit(batch, partialTick);
        }
        batch.submit(collector, alwaysOnTopPhase);
    }
}
