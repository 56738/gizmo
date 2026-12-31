package me.m56738.gizmo.modded.client;

import me.m56738.gizmo.api.GizmoAxis;
import me.m56738.gizmo.protocol.LineGizmoPacket;
import org.joml.Quaterniond;
import org.joml.Vector3d;

final class ClientLineGizmo extends ClientGizmo {
    private GizmoAxis axis;
    private double prevLength;
    private double targetLength;
    private double prevWidth;
    private double targetWidth;

    ClientLineGizmo(LineGizmoPacket packet, long nowNanos) {
        super(packet.position(), packet.offset(), packet.rotation(), packet.color(), nowNanos);
        this.axis = packet.axis();
        this.prevLength = packet.length();
        this.targetLength = packet.length();
        this.prevWidth = packet.width();
        this.targetWidth = packet.width();
    }

    void update(LineGizmoPacket packet, long nowNanos) {
        double progress = updateBase(packet.position(), packet.offset(), packet.rotation(), packet.color(), nowNanos);
        this.axis = packet.axis();
        this.prevLength = lerp(prevLength, targetLength, progress);
        this.targetLength = packet.length();
        this.prevWidth = lerp(prevWidth, targetWidth, progress);
        this.targetWidth = packet.width();
    }

    @Override
    void emit(GizmoBatch batch, long nowNanos) {
        double progress = interpolationProgress(nowNanos);
        Vector3d start = interpolatedWorldPosition(progress);
        Quaterniond rotation = interpolatedRotation(progress);
        double length = lerp(prevLength, targetLength, progress);
        double width = lerp(prevWidth, targetWidth, progress);
        GizmoGeometry.emitLine(batch, start, rotation, axis, length, width, argb());
    }
}
