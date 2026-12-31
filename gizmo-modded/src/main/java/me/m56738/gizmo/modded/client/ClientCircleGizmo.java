package me.m56738.gizmo.modded.client;

import me.m56738.gizmo.api.GizmoAxis;
import me.m56738.gizmo.protocol.CircleGizmoPacket;

final class ClientCircleGizmo extends ClientGizmo {
    private GizmoAxis axis;
    private final Interpolated<Double> radius;
    private final Interpolated<Double> width;

    ClientCircleGizmo(CircleGizmoPacket packet) {
        super(packet.position(), packet.offset(), packet.rotation(), packet.color(),
                packet.interpolation());
        this.axis = packet.axis();
        this.radius = interpolated(packet.radius());
        this.width = interpolated(packet.width());
    }

    void update(CircleGizmoPacket packet) {
        updateBase(packet.position(), packet.offset(), packet.rotation(), packet.color(),
                packet.interpolation());
        axis = packet.axis();
        setTarget(radius, packet.radius());
        setTarget(width, packet.width());
    }

    @Override
    void emit(GizmoBatch batch, double partialTick) {
        GizmoGeometry.emitCircle(
                batch,
                worldPosition(partialTick),
                rotation(partialTick),
                axis,
                radius.get(partialTick),
                width.get(partialTick),
                argb());
    }
}
