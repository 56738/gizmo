package me.m56738.gizmo;

import me.m56738.gizmo.api.GizmoAxis;
import me.m56738.gizmo.api.LineGizmo;
import me.m56738.gizmo.api.cursor.Cursor;
import me.m56738.gizmo.api.cursor.Intersection;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Vector3d;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

@ApiStatus.Internal
public abstract class AbstractLineGizmo extends AbstractGizmo implements LineGizmo {
    private GizmoAxis axis = DEFAULT_AXIS;
    private double length = DEFAULT_LENGTH;
    private double width = DEFAULT_WIDTH;

    @Override
    public GizmoAxis getAxis() {
        return axis;
    }

    @Override
    public void setAxis(GizmoAxis axis) {
        if (!Objects.equals(this.axis, axis)) {
            this.axis = axis;
            markDirty();
        }
    }

    @Override
    public double getLength() {
        return length;
    }

    @Override
    public void setLength(double length) {
        if (!Objects.equals(this.length, length)) {
            this.length = length;
            markDirty();
        }
    }

    @Override
    public double getWidth() {
        return width;
    }

    @Override
    public void setWidth(double width) {
        if (!Objects.equals(this.width, width)) {
            this.width = width;
            markDirty();
        }
    }

    @Override
    public @Nullable Intersection intersect(Cursor cursor, double threshold) {
        Vector3d start = getPosition().add(getOffset(), new Vector3d());
        Vector3d end = getAxis().direction().mul(getLength(), new Vector3d()).rotate(getRotation()).add(start);
        return cursor.intersectLine(start, end, threshold);
    }
}
