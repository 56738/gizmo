package me.m56738.gizmo.api;

import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface GizmoFactory {
    PointGizmo createPoint();

    LineGizmo createLine();

    CircleGizmo createCircle();

    BoxGizmo createBox();

    boolean isVisibleThroughWalls();
}
