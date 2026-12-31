package me.m56738.gizmo.cube;

import me.m56738.gizmo.api.BoxGizmo;
import me.m56738.gizmo.api.CircleGizmo;
import me.m56738.gizmo.api.GizmoFactory;
import me.m56738.gizmo.api.LineGizmo;
import me.m56738.gizmo.api.PointGizmo;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public interface CubeGizmoFactory extends GizmoFactory {
    CubeGizmo createCube();

    @Override
    default PointGizmo createPoint() {
        return new CubePointGizmo(createCube());
    }

    @Override
    default LineGizmo createLine() {
        return new CubeLineGizmo(createCube());
    }

    @Override
    default CircleGizmo createCircle() {
        return CircleGizmo.of(16, this::createLine);
    }

    default BoxGizmo createBox() {
        return BoxGizmo.of(this::createLine);
    }
}
