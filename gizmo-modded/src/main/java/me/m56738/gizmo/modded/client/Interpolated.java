package me.m56738.gizmo.modded.client;

import me.m56738.gizmo.api.GizmoInterpolation;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * A value which is interpolated in the same way as the position of an entity.
 * <p>
 * Contains a queue of steps. Each tick advances by the same amount, so that the last step is reached in time.
 *
 * @see net.minecraft.world.entity.LinearInterpolationHandler
 * @see net.minecraft.world.entity.SteppedInterpolationHandler
 */
final class Interpolated<T> {
    private static final double EPSILON = 1.0e-9;

    private final Interpolator<T> interpolator;
    private final Deque<T> steps = new ArrayDeque<>();
    private double firstStepWeight; // Remaining part of the first step, all other steps have a weight of 1
    private int remainingTicks;
    private T previous;
    private T current;

    Interpolated(T value, Interpolator<T> interpolator) {
        this.interpolator = interpolator;
        this.previous = value;
        this.current = value;
    }

    T current() {
        return current;
    }

    void setTarget(T value, GizmoInterpolation interpolation) {
        if (interpolation.duration() == 0) {
            snapTo(value);
            return;
        }
        if (!interpolation.stepped()) {
            if (value.equals(steps.isEmpty() ? current : steps.getLast())) {
                return;
            }
            steps.clear();
        }
        // Unchanged values also need a step in stepped mode, to stay in sync with the other values of the gizmo
        if (steps.isEmpty()) {
            firstStepWeight = 1.0;
        }
        steps.add(value);
        remainingTicks = interpolation.duration();
    }

    void snapTo(T value) {
        steps.clear();
        previous = value;
        current = value;
    }

    void tick() {
        previous = current;
        if (steps.isEmpty()) {
            return;
        }
        double advance = (firstStepWeight + steps.size() - 1) / remainingTicks--;
        while (!steps.isEmpty() && advance >= firstStepWeight - EPSILON) {
            advance -= firstStepWeight;
            current = steps.remove();
            firstStepWeight = 1.0;
        }
        if (!steps.isEmpty() && advance > 0.0) {
            current = interpolator.interpolate(current, steps.element(), advance / firstStepWeight);
            firstStepWeight -= advance;
        }
    }

    T get(double partialTick) {
        return interpolator.interpolate(previous, current, partialTick);
    }

    @FunctionalInterface
    interface Interpolator<T> {
        T interpolate(T from, T to, double progress);
    }
}
