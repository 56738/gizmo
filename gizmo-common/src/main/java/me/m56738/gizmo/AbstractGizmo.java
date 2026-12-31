package me.m56738.gizmo;

import me.m56738.gizmo.api.Gizmo;
import me.m56738.gizmo.api.GizmoInterpolation;
import me.m56738.gizmo.api.color.GizmoColor;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.Objects;

@ApiStatus.Internal
public abstract class AbstractGizmo implements Gizmo {
    private final Vector3d position = new Vector3d();
    private final Vector3d offset = new Vector3d();
    private final Quaterniond rotation = new Quaterniond();
    private GizmoColor color = DEFAULT_COLOR;
    private GizmoInterpolation interpolation = DEFAULT_INTERPOLATION;
    private boolean dirty = true;

    @Override
    public Vector3dc getPosition() {
        return position;
    }

    @Override
    public void setPosition(Vector3dc position) {
        if (!Objects.equals(this.position, position)) {
            this.position.set(position);
            markDirty();
        }
    }

    @Override
    public Vector3dc getOffset() {
        return offset;
    }

    @Override
    public void setOffset(Vector3dc offset) {
        if (!Objects.equals(this.offset, offset)) {
            this.offset.set(offset);
            markDirty();
        }
    }

    @Override
    public Quaterniondc getRotation() {
        return rotation;
    }

    @Override
    public void setRotation(Quaterniondc rotation) {
        if (!Objects.equals(this.rotation, rotation)) {
            this.rotation.set(rotation);
            markDirty();
        }
    }

    @Override
    public GizmoColor getColor() {
        return color;
    }

    @Override
    public void setColor(GizmoColor color) {
        if (!Objects.equals(this.color, color)) {
            this.color = color;
            markDirty();
        }
    }

    @Override
    public GizmoInterpolation getInterpolation() {
        return interpolation;
    }

    @Override
    public void setInterpolation(GizmoInterpolation interpolation) {
        if (!Objects.equals(this.interpolation, interpolation)) {
            this.interpolation = interpolation;
            markDirty();
        }
    }

    protected void markDirty() {
        dirty = true;
    }

    protected boolean checkAndClearDirty() {
        boolean dirty = this.dirty;
        this.dirty = false;
        return dirty;
    }
}
