package me.m56738.gizmo.api;

import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@ApiStatus.NonExtendable
public interface CircleGizmo extends Gizmo {
    GizmoAxis DEFAULT_AXIS = GizmoAxis.Y;
    double DEFAULT_RADIUS = 1.0;
    double DEFAULT_WIDTH = LineGizmo.DEFAULT_WIDTH;

    static CircleGizmo of(List<LineGizmo> lines) {
        return new LineCircleGizmo(new ArrayList<>(lines));
    }

    static CircleGizmo of(int count, Supplier<LineGizmo> supplier) {
        ArrayList<LineGizmo> lines = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            lines.add(supplier.get());
        }
        return new LineCircleGizmo(lines);
    }

    GizmoAxis getAxis();

    void setAxis(GizmoAxis axis);

    double getRadius();

    void setRadius(double radius);

    double getWidth();

    void setWidth(double width);
}
