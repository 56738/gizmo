package me.m56738.gizmo.api.color;

import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface GizmoColor {
    GizmoColor WHITE = new GizmoColorImpl(0xFFFFFF);
    GizmoColor RED = new GizmoColorImpl(0xFF5555);
    GizmoColor GREEN = new GizmoColorImpl(0x55FF55);
    GizmoColor BLUE = new GizmoColorImpl(0x5555FF);
    GizmoColor YELLOW = new GizmoColorImpl(0xFFFF55);
    GizmoColor GRAY = new GizmoColorImpl(0xAAAAAA);
    GizmoColor AQUA = new GizmoColorImpl(0x55FFFF);

    int asRGB();
}
