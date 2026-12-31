package me.m56738.gizmo.modded.client;

import me.m56738.gizmo.api.GizmoAxis;
import me.m56738.gizmo.protocol.LineGizmoPacket;

final class ClientLineGizmo extends ClientGizmo {
    private GizmoAxis axis;
    private final Interpolated<Double> length;
    private final Interpolated<Double> width;

    ClientLineGizmo(LineGizmoPacket packet) {
        super(packet.position(), packet.offset(), packet.rotation(), packet.color(),
                packet.interpolation());
        this.axis = packet.axis();
        this.length = interpolated(packet.length());
        this.width = interpolated(packet.width());
    }

    void update(LineGizmoPacket packet) {
        updateBase(packet.position(), packet.offset(), packet.rotation(), packet.color(),
                packet.interpolation());
        axis = packet.axis();
        setTarget(length, packet.length());
        setTarget(width, packet.width());
    }

    @Override
    void emit(GizmoBatch batch, double partialTick) {
        GizmoGeometry.emitLine(
                batch,
                worldPosition(partialTick),
                rotation(partialTick),
                axis,
                length.get(partialTick),
                width.get(partialTick),
                argb());
    }
}
