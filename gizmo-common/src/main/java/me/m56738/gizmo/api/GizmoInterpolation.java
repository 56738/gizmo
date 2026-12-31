package me.m56738.gizmo.api;

import org.jetbrains.annotations.ApiStatus;

/**
 * How a gizmo moves when it is updated.
 * <p>
 * Stepped interpolation is only supported by clients which have the mod installed. Gizmos made out of display entities
 * always use linear interpolation with the same duration.
 */
@ApiStatus.NonExtendable
public interface GizmoInterpolation {
    int DEFAULT_DURATION = 3;

    /**
     * {@link #linear(int) Linear} interpolation with the default duration.
     */
    GizmoInterpolation LINEAR = linear(DEFAULT_DURATION);

    /**
     * {@link #stepped(int) Stepped} interpolation with the default duration.
     */
    GizmoInterpolation STEPPED = stepped(DEFAULT_DURATION);

    /**
     * Moves straight to the latest state, ignoring earlier updates which have not been reached yet.
     * <p>
     * Matches display entities, boats and minecarts.
     *
     * @param duration the duration in ticks, 0 to move immediately
     */
    static GizmoInterpolation linear(int duration) {
        return new GizmoInterpolationImpl(false, duration);
    }

    /**
     * Moves through the state of each update in order.
     * <p>
     * Similar to living entities and players. The gizmo should be updated every tick while it is moving, so that it
     * follows the same path.
     *
     * @param duration the duration in ticks, 0 to move immediately
     */
    static GizmoInterpolation stepped(int duration) {
        return new GizmoInterpolationImpl(true, duration);
    }

    boolean stepped();

    /**
     * Returns the time it takes to reach the latest state, in ticks.
     */
    int duration();
}
