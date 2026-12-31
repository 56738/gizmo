package me.m56738.gizmo.api;

import me.m56738.gizmo.api.color.GizmoColor;
import me.m56738.gizmo.api.cursor.Cursor;
import me.m56738.gizmo.api.cursor.Intersection;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Quaterniondc;
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

@ApiStatus.NonExtendable
public interface Gizmo {
    GizmoColor DEFAULT_COLOR = GizmoColor.WHITE;
    GizmoInterpolation DEFAULT_INTERPOLATION = GizmoInterpolation.LINEAR;

    Vector3dc getPosition();

    void setPosition(Vector3dc position);

    Vector3dc getOffset();

    void setOffset(Vector3dc offset);

    Quaterniondc getRotation();

    void setRotation(Quaterniondc rotation);

    GizmoColor getColor();

    void setColor(GizmoColor color);

    GizmoInterpolation getInterpolation();

    void setInterpolation(GizmoInterpolation interpolation);

    @Nullable Intersection intersect(Cursor cursor, double threshold);

    void show();

    void update();

    void hide();
}
