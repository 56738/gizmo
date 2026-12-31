package me.m56738.gizmo.protocol;

import me.m56738.gizmo.AbstractLineGizmo;

import java.util.UUID;

final class ProtocolLineGizmo extends AbstractLineGizmo implements ProtocolGizmo {
    private final UUID id = UUID.randomUUID();
    private final GizmoPacketSender sender;
    private final ProtocolGizmoTracker tracker;
    private boolean visible;

    ProtocolLineGizmo(GizmoPacketSender sender, ProtocolGizmoTracker tracker) {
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

    private LineGizmoPacket toPacket() {
        return new LineGizmoPacket(
                id,
                getPosition(),
                getOffset(),
                getRotation(),
                getColor().asRGB(),
                getInterpolation(),
                getAxis(),
                getLength(),
                getWidth()
        );
    }
}
