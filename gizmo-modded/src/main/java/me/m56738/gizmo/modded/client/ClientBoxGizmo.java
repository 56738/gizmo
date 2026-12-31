package me.m56738.gizmo.modded.client;

import me.m56738.gizmo.protocol.BoxGizmoPacket;
import org.joml.Vector3dc;

final class ClientBoxGizmo extends ClientGizmo {
    private final Interpolated<Vector3dc> size;
    private final Interpolated<Double> width;

    ClientBoxGizmo(BoxGizmoPacket packet) {
        super(packet.position(), packet.offset(), packet.rotation(), packet.color(),
                packet.interpolation());
        this.size = interpolated(packet.size());
        this.width = interpolated(packet.width());
    }

    void update(BoxGizmoPacket packet) {
        updateBase(packet.position(), packet.offset(), packet.rotation(), packet.color(),
                packet.interpolation());
        setTarget(size, packet.size());
        setTarget(width, packet.width());
    }

    @Override
    void emit(GizmoBatch batch, double partialTick) {
        GizmoGeometry.emitWireframeBox(
                batch,
                worldPosition(partialTick),
                rotation(partialTick),
                size.get(partialTick),
                width.get(partialTick),
                argb());
    }
}
