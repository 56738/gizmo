package me.m56738.gizmo.intersection;

import me.m56738.gizmo.api.cursor.Intersection;
import org.joml.Vector3dc;

public record SimpleIntersection(Vector3dc positionOnCursor, Vector3dc positionOnTarget) implements Intersection {
    public SimpleIntersection(Vector3dc position) {
        this(position, position);
    }
}
