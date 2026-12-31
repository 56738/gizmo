package me.m56738.gizmo.protocol;

import me.m56738.gizmo.AbstractCircleGizmo;

import java.util.UUID;

final class ProtocolCircleGizmo extends AbstractCircleGizmo implements ProtocolGizmo {
    private final UUID id = UUID.randomUUID();
    private final GizmoPacketSender sender;
    private final ProtocolGizmoTracker tracker;
    private boolean visible;

    ProtocolCircleGizmo(GizmoPacketSender sender, ProtocolGizmoTracker tracker) {
        this.sender = sender;
        this.tracker = tracker;
    }

    @Override
    public void show() {
        if (visible) {
            return;
        }
        visible = true;
        tracker.add(this);
        checkAndClearDirty();
        sender.send(toPacket());
    }

    @Override
    public void update() {
        if (!visible) {
            return;
        }
        if (checkAndClearDirty()) {
            sender.send(toPacket());
        }
    }

    @Override
    public void hide() {
        if (!visible) {
            return;
        }
        visible = false;
        tracker.remove(this);
        sender.send(new RemoveGizmoPacket(id));
    }

    @Override
    public void markHidden() {
        visible = false;
    }

    private CircleGizmoPacket toPacket() {
        return new CircleGizmoPacket(
                id,
                getPosition(),
                getOffset(),
                getRotation(),
                getColor().asRGB(),
                getInterpolation(),
                getAxis(),
                getRadius(),
                getWidth()
        );
    }
}
