package me.m56738.gizmo.modded.client;

import me.m56738.gizmo.api.GizmoInterpolation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.ArrayList;
import java.util.List;

abstract class ClientGizmo {
    // Entities don't interpolate larger movements either
    private static final double MAX_INTERPOLATION_DISTANCE = 64.0;

    private final List<Interpolated<?>> values = new ArrayList<>();
    private final Interpolated<Vector3dc> position;
    private final Interpolated<Vector3dc> offset;
    private final Interpolated<Quaterniondc> rotation;
    private int color;
    private GizmoInterpolation interpolation;

    protected ClientGizmo(
            Vector3dc position,
            Vector3dc offset,
            Quaterniondc rotation,
            int color,
            GizmoInterpolation interpolation) {
        this.position = interpolated(position);
        this.offset = interpolated(offset);
        this.rotation = register(new Interpolated<>(normalize(rotation), (a, b, t) -> a.slerp(b, t, new Quaterniond())));
        this.color = color;
        this.interpolation = interpolation;
    }

    protected final Interpolated<Vector3dc> interpolated(Vector3dc value) {
        return register(new Interpolated<>(value, (a, b, t) -> a.lerp(b, t, new Vector3d())));
    }

    protected final Interpolated<Double> interpolated(double value) {
        return register(new Interpolated<>(value, (a, b, t) -> Mth.lerp(t, a, b)));
    }

    private <T> Interpolated<T> register(Interpolated<T> value) {
        values.add(value);
        return value;
    }

    protected final void updateBase(
            Vector3dc position,
            Vector3dc offset,
            Quaterniondc rotation,
            int color,
            GizmoInterpolation interpolation) {
        this.color = color;
        this.interpolation = interpolation;
        if (this.position.current().distance(position) > MAX_INTERPOLATION_DISTANCE) {
            this.position.snapTo(position);
        } else {
            setTarget(this.position, position);
        }
        setTarget(this.offset, offset);
        setTarget(this.rotation, normalize(rotation));
    }

    /**
     * Updates the target of a value. Has to be called after {@link #updateBase}.
     */
    protected final <T> void setTarget(Interpolated<T> value, T target) {
        value.setTarget(target, interpolation);
    }

    final void tick() {
        values.forEach(Interpolated::tick);
    }

    protected final Vector3d worldPosition(double partialTick) {
        return position.get(partialTick).add(offset.get(partialTick), new Vector3d());
    }

    protected final Quaterniondc rotation(double partialTick) {
        return rotation.get(partialTick);
    }

    private static Quaterniondc normalize(Quaterniondc q) {
        return q.lengthSquared() > 1.0e-12 ? q.normalize(new Quaterniond()) : new Quaterniond();
    }

    protected final int argb() {
        return ARGB.opaque(color);
    }

    abstract void emit(GizmoBatch batch, double partialTick);
}
