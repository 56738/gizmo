package me.m56738.gizmo.protocol;

import me.m56738.gizmo.api.BoxGizmo;
import me.m56738.gizmo.api.CircleGizmo;
import me.m56738.gizmo.api.GizmoFactory;
import me.m56738.gizmo.api.LineGizmo;
import me.m56738.gizmo.api.PointGizmo;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

@ApiStatus.Internal
public final class ProtocolGizmoFactory implements GizmoFactory {
    private final GizmoPacketSender sender;
    private final ProtocolGizmoTracker tracker;
    private final Supplier<GizmoFactory> fallbackSupplier;
    private @Nullable GizmoFactory fallback;

    public ProtocolGizmoFactory(
            GizmoPacketSender sender,
            ProtocolGizmoTracker tracker,
            Supplier<GizmoFactory> fallbackSupplier) {
        this.sender = sender;
        this.tracker = tracker;
        this.fallbackSupplier = fallbackSupplier;
    }

    private boolean canUse(String channel) {
        return sender.supports(RemoveGizmoPacket.CHANNEL) && sender.supports(channel);
    }

    private GizmoFactory fallback() {
        if (fallback == null) {
            fallback = fallbackSupplier.get();
        }
        return fallback;
    }

    @Override
    public PointGizmo createPoint() {
        if (canUse(PointGizmoPacket.CHANNEL)) {
            return new ProtocolPointGizmo(sender, tracker);
        }
        return fallback().createPoint();
    }

    @Override
    public LineGizmo createLine() {
        if (canUse(LineGizmoPacket.CHANNEL)) {
            return new ProtocolLineGizmo(sender, tracker);
        }
        return fallback().createLine();
    }

    @Override
    public CircleGizmo createCircle() {
        if (canUse(CircleGizmoPacket.CHANNEL)) {
            return new ProtocolCircleGizmo(sender, tracker);
        }
        if (canUse(LineGizmoPacket.CHANNEL)) {
            return CircleGizmo.of(16, this::createLine);
        }
        return fallback().createCircle();
    }

    @Override
    public BoxGizmo createBox() {
        if (canUse(BoxGizmoPacket.CHANNEL)) {
            return new ProtocolBoxGizmo(sender, tracker);
        }
        if (canUse(LineGizmoPacket.CHANNEL)) {
            return BoxGizmo.of(this::createLine);
        }
        return fallback().createBox();
    }

    @Override
    public boolean isVisibleThroughWalls() {
        if (canUse(PointGizmoPacket.CHANNEL) && canUse(LineGizmoPacket.CHANNEL)) {
            return true;
        }
        return fallback().isVisibleThroughWalls();
    }
}
