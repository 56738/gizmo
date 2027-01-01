package me.m56738.gizmo.api.cursor;

import me.m56738.gizmo.intersection.SimpleIntersection;
import org.joml.Intersectiond;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector2d;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

class RayCursor implements Cursor {
    private final Vector3dc origin;
    private final Vector3dc direction;
    private final Vector3dc end;
    private final double length;

    RayCursor(Vector3dc origin, Vector3dc direction, double length) {
        this.origin = new Vector3d(origin);
        this.direction = new Vector3d(direction).normalize();
        this.end = new Vector3d(this.origin).fma(length, this.direction);
        this.length = length;
    }

    RayCursor(Vector3dc origin, Vector3dc end) {
        this.origin = new Vector3d(origin);
        this.end = new Vector3d(end);
        this.direction = new Vector3d(this.end).sub(this.origin).normalize();
        this.length = this.origin.distance(this.end);
    }

    @Override
    public @Nullable Intersection intersectPoint(Vector3dc position, double threshold) {
        Vector3d cursorPoint = new Vector3d();
        Intersectiond.findClosestPointOnLineSegment(
                origin.x(),
                origin.y(),
                origin.z(),
                end.x(),
                end.y(),
                end.z(),
                position.x(),
                position.y(),
                position.z(),
                cursorPoint);

        double distanceSquared = cursorPoint.distanceSquared(position);
        if (distanceSquared <= threshold * threshold) {
            return new SimpleIntersection(cursorPoint, new Vector3d(position));
        } else {
            return null;
        }
    }

    @Override
    public @Nullable Intersection intersectLine(Vector3dc start, Vector3dc end, double threshold) {
        Vector3d cursorPoint = new Vector3d();
        Vector3d linePoint = new Vector3d();
        double distanceSquared = Intersectiond.findClosestPointsLineSegments(
                origin.x(),
                origin.y(),
                origin.z(),
                this.end.x(),
                this.end.y(),
                this.end.z(),
                start.x(),
                start.y(),
                start.z(),
                end.x(),
                end.y(),
                end.z(),
                cursorPoint,
                linePoint);

        if (distanceSquared <= threshold * threshold) {
            return new SimpleIntersection(cursorPoint, linePoint);
        } else {
            return null;
        }
    }

    @Override
    public @Nullable Intersection intersectPlane(Vector3dc point, Vector3dc normal) {
        return intersectPlane(point, normal, length);
    }

    @Override
    public @Nullable Intersection intersectPlane(Vector3dc point, Vector3dc normal, double range) {
        double t = Intersectiond.intersectRayPlane(
                origin,
                direction,
                point,
                normal,
                0.1);
        if (t < 0) {
            // didn't hit the front, try the back
            t = Intersectiond.intersectRayPlane(
                    origin,
                    direction,
                    point,
                    normal.negate(new Vector3d()),
                    0.1);
        }

        if (t >= 0 && t <= range) {
            return new SimpleIntersection(origin.fma(t, direction, new Vector3d()));
        } else {
            return null;
        }
    }

    @Override
    public @Nullable Intersection intersectBox(Vector3dc min, Vector3dc max) {
        Vector2d result = new Vector2d();
        int status = Intersectiond.intersectLineSegmentAab(origin, end, min, max, result);
        if (status != Intersectiond.OUTSIDE) {
            return new SimpleIntersection(getSegmentPoint(result.x));
        } else {
            return null;
        }
    }

    @Override
    public @Nullable Intersection intersectBox(Vector3dc min, Vector3dc max, Vector3dc center, Quaterniondc rotation) {
        if (rotation.equals(0.0, 0.0, 0.0, 1.0)) {
            return intersectBox(min, max);
        }

        Quaterniondc inverseRotation = rotation.conjugate(new Quaterniond());
        Vector3dc relativeOrigin = origin.sub(center, new Vector3d()).rotate(inverseRotation).add(center);
        Vector3dc relativeEnd = end.sub(center, new Vector3d()).rotate(inverseRotation).add(center);

        Vector2d result = new Vector2d();
        int status = Intersectiond.intersectLineSegmentAab(relativeOrigin, relativeEnd, min, max, result);
        if (status != Intersectiond.OUTSIDE) {
            return new SimpleIntersection(getSegmentPoint(result.x));
        } else {
            return null;
        }
    }

    private Vector3d getSegmentPoint(double fraction) {
        return origin.fma(Math.max(fraction, 0) * length, direction, new Vector3d());
    }

    @Override
    public @Nullable Intersection intersectCircle(Vector3dc center, Vector3dc axis, double radius, double threshold) {
        Intersection intersection = intersectPlane(center, axis);
        if (intersection == null) {
            return null;
        }

        Vector3dc planePosition = intersection.positionOnTarget();
        double distance = planePosition.distance(center);
        double circleDistance = Math.abs(distance - radius);

        if (circleDistance <= threshold) {
            Vector3d circlePosition = center.lerp(planePosition, radius / distance, new Vector3d());
            return new SimpleIntersection(planePosition, circlePosition);
        } else {
            return null;
        }
    }
}
