package me.m56738.gizmo.api;

record GizmoInterpolationImpl(boolean stepped, int duration) implements GizmoInterpolation {
    GizmoInterpolationImpl {
        if (duration < 0) {
            throw new IllegalArgumentException("Duration must not be negative: " + duration);
        }
    }
}
