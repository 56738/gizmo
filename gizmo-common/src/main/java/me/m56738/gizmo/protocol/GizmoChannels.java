package me.m56738.gizmo.protocol;

import org.jetbrains.annotations.ApiStatus;

import java.util.List;

@ApiStatus.Internal
public final class GizmoChannels {
    public static final String POINT_V1 = "gizmo:point/v1";
    public static final String LINE_V1 = "gizmo:line/v1";
    public static final String CIRCLE_V1 = "gizmo:circle/v1";
    public static final String BOX_V1 = "gizmo:box/v1";
    public static final String REMOVE_V1 = "gizmo:remove/v1";

    public static final List<String> ALL = List.of(POINT_V1, LINE_V1, CIRCLE_V1, BOX_V1, REMOVE_V1);

    private GizmoChannels() {
    }
}
