package me.m56738.gizmo.modded.client;

import me.m56738.gizmo.protocol.BoxGizmoPacket;
import me.m56738.gizmo.protocol.CircleGizmoPacket;
import me.m56738.gizmo.protocol.LineGizmoPacket;
import me.m56738.gizmo.protocol.PointGizmoPacket;
import me.m56738.gizmo.protocol.RemoveGizmoPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

@ApiStatus.Internal
public final class ClientGizmoManager {
    public static final ClientGizmoManager INSTANCE = new ClientGizmoManager();

    private final Map<UUID, ClientGizmo> gizmos = new LinkedHashMap<>();
    private @Nullable ClientLevel currentLevel;

    private ClientGizmoManager() {
    }

    public void handlePoint(PointGizmoPacket packet) {
        if (!syncLevel()) {
            return;
        }
        ClientGizmo existing = gizmos.get(packet.id());
        if (existing instanceof ClientPointGizmo point) {
            point.update(packet);
        } else {
            gizmos.put(packet.id(), new ClientPointGizmo(packet));
        }
    }

    public void handleLine(LineGizmoPacket packet) {
        if (!syncLevel()) {
            return;
        }
        ClientGizmo existing = gizmos.get(packet.id());
        if (existing instanceof ClientLineGizmo line) {
            line.update(packet);
        } else {
            gizmos.put(packet.id(), new ClientLineGizmo(packet));
        }
    }

    public void handleCircle(CircleGizmoPacket packet) {
        if (!syncLevel()) {
            return;
        }
        ClientGizmo existing = gizmos.get(packet.id());
        if (existing instanceof ClientCircleGizmo circle) {
            circle.update(packet);
        } else {
            gizmos.put(packet.id(), new ClientCircleGizmo(packet));
        }
    }

    public void handleBox(BoxGizmoPacket packet) {
        if (!syncLevel()) {
            return;
        }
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
        currentLevel = null;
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
        if (!syncLevel() || gizmos.isEmpty()) {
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

    private boolean syncLevel() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != currentLevel) {
            gizmos.clear();
            currentLevel = level;
        }
        return level != null;
    }
}
