package me.m56738.gizmo.cube;

import me.m56738.gizmo.api.Gizmo;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Vector3d;
import org.joml.Vector3dc;

@ApiStatus.Internal
public interface CubeGizmo extends Gizmo {
    Vector3dc DEFAULT_SCALE = new Vector3d(1);
    boolean DEFAULT_BILLBOARD = false;

    Vector3dc getScale();

    void setScale(Vector3dc scale);

    boolean isBillboard();

    void setBillboard(boolean billboard);
}
