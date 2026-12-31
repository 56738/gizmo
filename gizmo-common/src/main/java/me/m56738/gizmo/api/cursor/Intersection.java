package me.m56738.gizmo.api.cursor;

import org.jetbrains.annotations.ApiStatus;
import org.joml.Vector3dc;

@ApiStatus.NonExtendable
public interface Intersection {
    Vector3dc positionOnCursor();

    Vector3dc positionOnTarget();
}
