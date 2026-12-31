package me.m56738.gizmo.modded.client;

import net.minecraft.util.ARGB;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

abstract class ClientGizmo {
    private static final long INTERPOLATION_NANOS = 50_000_000L;

    private final Vector3d prevPosition = new Vector3d();
    private final Vector3d targetPosition = new Vector3d();
    private final Vector3d prevOffset = new Vector3d();
    private final Vector3d targetOffset = new Vector3d();
    private final Quaterniond prevRotation = new Quaterniond();
    private final Quaterniond targetRotation = new Quaterniond();
    private int color;
    private long updateTimeNanos;

    protected ClientGizmo(
            Vector3dc position,
            Vector3dc offset,
            Quaterniondc rotation,
            int color,
            long nowNanos) {
        this.prevPosition.set(position);
        this.targetPosition.set(position);
        this.prevOffset.set(offset);
        this.targetOffset.set(offset);
        this.prevRotation.set(rotation);
        normalizeSafe(this.prevRotation);
        this.targetRotation.set(this.prevRotation);
        this.color = color;
        this.updateTimeNanos = nowNanos - INTERPOLATION_NANOS;
    }

    protected final double updateBase(
            Vector3dc position,
            Vector3dc offset,
            Quaterniondc rotation,
            int color,
            long nowNanos) {
        double progress = interpolationProgress(nowNanos);
        prevPosition.lerp(targetPosition, progress);
        targetPosition.set(position);
        prevOffset.lerp(targetOffset, progress);
        targetOffset.set(offset);
        prevRotation.slerp(targetRotation, progress);
        normalizeSafe(prevRotation);
        targetRotation.set(rotation);
        normalizeSafe(targetRotation);
        this.color = color;
        this.updateTimeNanos = nowNanos;
        return progress;
    }

    protected final double interpolationProgress(long nowNanos) {
        long elapsed = nowNanos - updateTimeNanos;
        if (elapsed <= 0L) {
            return 0.0;
        }
        if (elapsed >= INTERPOLATION_NANOS) {
            return 1.0;
        }
        return (double) elapsed / (double) INTERPOLATION_NANOS;
    }

    protected final Vector3d interpolatedWorldPosition(double progress) {
        Vector3d pos = prevPosition.lerp(targetPosition, progress, new Vector3d());
        Vector3d off = prevOffset.lerp(targetOffset, progress, new Vector3d());
        return pos.add(off);
    }

    protected final Quaterniond interpolatedRotation(double progress) {
        Quaterniond result = prevRotation.slerp(targetRotation, progress, new Quaterniond());
        normalizeSafe(result);
        return result;
    }

    private static void normalizeSafe(Quaterniond q) {
        if (q.lengthSquared() > 1.0e-12) {
            q.normalize();
        } else {
            q.identity();
        }
    }

    protected final int argb() {
        return ARGB.opaque(color);
    }

    protected static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    abstract void emit(GizmoBatch batch, long nowNanos);
}
