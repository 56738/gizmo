package me.m56738.gizmo.api.cursor;

import org.jetbrains.annotations.ApiStatus;
import org.joml.Quaterniondc;
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

@ApiStatus.NonExtendable
public interface Cursor {
    static Cursor of(Vector3dc origin, Vector3dc direction, double length) {
        return new RayCursor(origin, direction, length);
    }

    static Cursor of(Vector3dc origin, Vector3dc end) {
        return new RayCursor(origin, end);
    }

    @Nullable Intersection intersectPoint(Vector3dc position, double threshold);

    @Nullable Intersection intersectLine(Vector3dc start, Vector3dc end, double threshold);

    @Nullable Intersection intersectPlane(Vector3dc point, Vector3dc normal);

    @Nullable Intersection intersectPlane(Vector3dc point, Vector3dc normal, double range);

    @Nullable Intersection intersectBox(Vector3dc min, Vector3dc max);

    @Nullable Intersection intersectBox(Vector3dc min, Vector3dc max, Vector3dc center, Quaterniondc rotation);

    @Nullable Intersection intersectCircle(Vector3dc center, Vector3dc axis, double radius, double threshold);
}
