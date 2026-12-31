package me.m56738.gizmo.modded.client;

import me.m56738.gizmo.protocol.PointGizmoPacket;
import org.joml.Quaterniond;
import org.joml.Vector3d;

final class ClientPointGizmo extends ClientGizmo {
    private double prevSize;
    private double targetSize;
    private boolean billboard;

    ClientPointGizmo(PointGizmoPacket packet, long nowNanos) {
        super(packet.position(), packet.offset(), packet.rotation(), packet.color(), nowNanos);
        this.prevSize = packet.size();
        this.targetSize = packet.size();
        this.billboard = packet.billboard();
    }

    void update(PointGizmoPacket packet, long nowNanos) {
        double progress = updateBase(packet.position(), packet.offset(), packet.rotation(), packet.color(), nowNanos);
        this.prevSize = lerp(prevSize, targetSize, progress);
        this.targetSize = packet.size();
        this.billboard = packet.billboard();
    }

    @Override
    void emit(GizmoBatch batch, long nowNanos) {
        double progress = interpolationProgress(nowNanos);
        Vector3d center = interpolatedWorldPosition(progress);
        Quaterniond rotation = interpolatedRotation(progress);
        double size = lerp(prevSize, targetSize, progress);
        GizmoGeometry.emitPoint(batch, center, rotation, size, billboard, argb());
    }
}
