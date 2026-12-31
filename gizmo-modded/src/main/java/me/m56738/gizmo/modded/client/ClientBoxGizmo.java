package me.m56738.gizmo.modded.client;

import me.m56738.gizmo.protocol.BoxGizmoPacket;
import org.joml.Quaterniond;
import org.joml.Vector3d;

final class ClientBoxGizmo extends ClientGizmo {
    private final Vector3d prevSize = new Vector3d();
    private final Vector3d targetSize = new Vector3d();
    private double prevWidth;
    private double targetWidth;

    ClientBoxGizmo(BoxGizmoPacket packet, long nowNanos) {
        super(packet.position(), packet.offset(), packet.rotation(), packet.color(), nowNanos);
        this.prevSize.set(packet.size());
        this.targetSize.set(packet.size());
        this.prevWidth = packet.width();
        this.targetWidth = packet.width();
    }

    void update(BoxGizmoPacket packet, long nowNanos) {
        double progress = updateBase(packet.position(), packet.offset(), packet.rotation(), packet.color(), nowNanos);
        this.prevSize.lerp(targetSize, progress);
        this.targetSize.set(packet.size());
        this.prevWidth = lerp(prevWidth, targetWidth, progress);
        this.targetWidth = packet.width();
    }

    @Override
    void emit(GizmoBatch batch, long nowNanos) {
        double progress = interpolationProgress(nowNanos);
        Vector3d center = interpolatedWorldPosition(progress);
        Quaterniond rotation = interpolatedRotation(progress);
        Vector3d size = prevSize.lerp(targetSize, progress, new Vector3d());
        double width = lerp(prevWidth, targetWidth, progress);
        GizmoGeometry.emitWireframeBox(batch, center, rotation, size, width, argb());
    }
}
