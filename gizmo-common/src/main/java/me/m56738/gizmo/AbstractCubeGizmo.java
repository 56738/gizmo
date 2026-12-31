package me.m56738.gizmo;

import me.m56738.gizmo.api.cursor.Cursor;
import me.m56738.gizmo.api.cursor.Intersection;
import me.m56738.gizmo.cube.CubeGizmo;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

@ApiStatus.Internal
public abstract class AbstractCubeGizmo extends AbstractGizmo implements CubeGizmo {
    private final Vector3d scale = new Vector3d(DEFAULT_SCALE);
    private boolean billboard = DEFAULT_BILLBOARD;

    @Override
    public Vector3dc getScale() {
        return scale;
    }

    @Override
    public void setScale(Vector3dc scale) {
        if (!Objects.equals(this.scale, scale)) {
            this.scale.set(scale);
            markDirty();
        }
    }

    @Override
    public boolean isBillboard() {
        return billboard;
    }

    @Override
    public void setBillboard(boolean billboard) {
        if (!Objects.equals(this.billboard, billboard)) {
            this.billboard = billboard;
            markDirty();
        }
    }

    @Override
    public @Nullable Intersection intersect(Cursor cursor, double threshold) {
        return null;
    }
}
