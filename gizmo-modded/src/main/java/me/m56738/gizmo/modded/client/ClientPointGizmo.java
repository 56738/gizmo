package me.m56738.gizmo.modded.client;

import me.m56738.gizmo.protocol.PointGizmoPacket;

final class ClientPointGizmo extends ClientGizmo {
    private boolean billboard;
    private final Interpolated<Double> size;

    ClientPointGizmo(PointGizmoPacket packet) {
        super(packet.position(), packet.offset(), packet.rotation(), packet.color(),
                packet.interpolation());
        this.billboard = packet.billboard();
        this.size = interpolated(packet.size());
    }

    void update(PointGizmoPacket packet) {
        updateBase(packet.position(), packet.offset(), packet.rotation(), packet.color(),
                packet.interpolation());
        billboard = packet.billboard();
        setTarget(size, packet.size());
    }

    @Override
    void emit(GizmoBatch batch, double partialTick) {
        GizmoGeometry.emitPoint(
                batch,
                worldPosition(partialTick),
                rotation(partialTick),
                size.get(partialTick),
                billboard,
                argb());
    }
}
