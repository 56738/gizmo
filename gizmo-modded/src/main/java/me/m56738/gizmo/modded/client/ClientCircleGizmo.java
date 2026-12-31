package me.m56738.gizmo.modded.client;

import me.m56738.gizmo.api.GizmoAxis;
import me.m56738.gizmo.protocol.CircleGizmoPacket;
import org.joml.Quaterniond;
import org.joml.Vector3d;

final class ClientCircleGizmo extends ClientGizmo {
    private GizmoAxis axis;
    private double prevRadius;
    private double targetRadius;
    private double prevWidth;
    private double targetWidth;

    ClientCircleGizmo(CircleGizmoPacket packet, long nowNanos) {
        super(packet.position(), packet.offset(), packet.rotation(), packet.color(), nowNanos);
        this.axis = packet.axis();
        this.prevRadius = packet.radius();
        this.targetRadius = packet.radius();
        this.prevWidth = packet.width();
        this.targetWidth = packet.width();
    }

    void update(CircleGizmoPacket packet, long nowNanos) {
        double progress = updateBase(packet.position(), packet.offset(), packet.rotation(), packet.color(), nowNanos);
        this.axis = packet.axis();
        this.prevRadius = lerp(prevRadius, targetRadius, progress);
        this.targetRadius = packet.radius();
        this.prevWidth = lerp(prevWidth, targetWidth, progress);
        this.targetWidth = packet.width();
    }

    @Override
    void emit(GizmoBatch batch, long nowNanos) {
        double progress = interpolationProgress(nowNanos);
        Vector3d center = interpolatedWorldPosition(progress);
        Quaterniond rotation = interpolatedRotation(progress);
        double radius = lerp(prevRadius, targetRadius, progress);
        double width = lerp(prevWidth, targetWidth, progress);
        GizmoGeometry.emitCircle(batch, center, rotation, axis, radius, width, argb());
    }
}
