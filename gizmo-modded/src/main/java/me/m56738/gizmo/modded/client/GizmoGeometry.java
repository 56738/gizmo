package me.m56738.gizmo.modded.client;

import me.m56738.gizmo.api.GizmoAxis;
import net.minecraft.util.ARGB;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

/**
 * Builds the geometry of gizmos. Quads are counterclockwise when looking at them from the outside.
 */
final class GizmoGeometry {
    private static final int TUBE_SIDES = 16;
    private static final int CAP_SECTIONS = 4;
    private static final int CIRCLE_SECTIONS = 96;
    // Make round tubes as wide as the diagonal of a square bar, otherwise they look too thin
    private static final double TUBE_RADIUS_SCALE = Math.sqrt(2.0) / 2.0;

    private GizmoGeometry() {
    }

    static void emitPoint(
            GizmoBatch batch,
            Vector3dc center,
            Quaterniondc rotation,
            double size,
            boolean billboard,
            int argb) {
        double halfSize = Math.abs(size) * 0.5;
        // Billboards are shaded relative to the camera, so their color doesn't change while it is turning
        Quaterniond view = billboard ? new Quaterniond(batch.cameraOrientation()) : new Quaterniond();
        for (GizmoAxis axis : GizmoAxis.values()) {
            Vector3d axisU = direction(axis.next(), rotation);
            Vector3d axisV = direction(axis.next().next(), rotation);
            for (int side = -1; side <= 1; side += 2) {
                Vector3d normal = direction(axis, rotation).mul(side);
                int color = shade(normal, argb);
                GizmoBatch.Vertex[] corners = new GizmoBatch.Vertex[4];
                for (int i = 0; i < 4; i++) {
                    double u = i == 0 || i == 3 ? -side : side;
                    double v = i < 2 ? -1.0 : 1.0;
                    Vector3d corner = new Vector3d(normal).fma(u, axisU).fma(v, axisV).mul(halfSize).rotate(view);
                    corners[i] = batch.vertex(corner.add(center), color);
                }
                batch.addQuad(corners[0], corners[1], corners[2], corners[3]);
            }
        }
    }

    static void emitLine(
            GizmoBatch batch,
            Vector3dc start,
            Quaterniondc rotation,
            GizmoAxis axis,
            double length,
            double width,
            int argb) {
        double absLength = Math.abs(length);
        double absWidth = Math.abs(width);
        Vector3d dir = direction(axis, rotation).mul(Math.signum(length));
        Vector3d axisU = direction(axis.next(), rotation);
        Vector3d axisV = dir.cross(axisU, new Vector3d());

        // Both ends are rounded. Their center is inside the line, so that lines which form a corner share a sphere.
        double inset = Math.min(absWidth, absLength) * 0.5;
        Vector3d bodyStart = new Vector3d(start).fma(inset, dir);
        Vector3d bodyEnd = new Vector3d(start).fma(absLength - inset, dir);

        Tube tube = new Tube(batch, absWidth * TUBE_RADIUS_SCALE, argb);
        for (int i = -CAP_SECTIONS; i <= 0; i++) {
            tube.addSection(bodyStart, axisU, axisV, Math.PI * 0.5 * i / CAP_SECTIONS);
        }
        for (int i = 0; i <= CAP_SECTIONS; i++) {
            tube.addSection(bodyEnd, axisU, axisV, Math.PI * 0.5 * i / CAP_SECTIONS);
        }
    }

    static void emitCircle(
            GizmoBatch batch,
            Vector3dc center,
            Quaterniondc rotation,
            GizmoAxis axis,
            double radius,
            double width,
            int argb) {
        double absRadius = Math.abs(radius);
        Vector3d normal = direction(axis, rotation);
        Vector3d axisU = direction(axis.next(), rotation);
        Vector3d axisV = direction(axis.next().next(), rotation);

        Tube tube = new Tube(batch, Math.min(Math.abs(width) * TUBE_RADIUS_SCALE, absRadius), argb);
        for (int i = 0; i <= CIRCLE_SECTIONS; i++) {
            double angle = 2.0 * Math.PI * (i % CIRCLE_SECTIONS) / CIRCLE_SECTIONS;
            Vector3d radial = new Vector3d(axisU).mul(Math.cos(angle)).fma(Math.sin(angle), axisV);
            tube.addSection(new Vector3d(center).fma(absRadius, radial), normal, radial, 0.0);
        }
    }

    static void emitWireframeBox(
            GizmoBatch batch,
            Vector3dc center,
            Quaterniondc rotation,
            Vector3dc size,
            double width,
            int argb) {
        for (GizmoAxis axis : GizmoAxis.values()) {
            GizmoAxis axisA = axis.next();
            GizmoAxis axisB = axisA.next();
            // The rounded ends of the lines meet at the corners
            double length = Math.abs(axis.getValue(size)) + Math.abs(width);
            for (int sa = -1; sa <= 1; sa += 2) {
                for (int sb = -1; sb <= 1; sb += 2) {
                    Vector3d start = new Vector3d();
                    axis.setValue(start, -0.5 * length);
                    axisA.setValue(start, 0.5 * sa * axisA.getValue(size));
                    axisB.setValue(start, 0.5 * sb * axisB.getValue(size));
                    emitLine(batch, start.rotate(rotation).add(center), rotation, axis, length, width, argb);
                }
            }
        }
    }

    private static Vector3d direction(GizmoAxis axis, Quaterniondc rotation) {
        return axis.direction().rotate(rotation, new Vector3d());
    }

    /**
     * Applies the shading of a surface with the given unit normal, similar to the shading of blocks.
     */
    private static int shade(Vector3dc normal, int argb) {
        double brightness = normal.x() * normal.x() * 0.76
                + normal.y() * normal.y() * (0.82 + 0.18 * normal.y())
                + normal.z() * normal.z() * 0.88;
        return ARGB.scaleRGB(argb, (float) Math.clamp(brightness, 0.0, 1.0));
    }

    /**
     * Connects round sections to a tube.
     */
    private static final class Tube {
        private final GizmoBatch batch;
        private final double radius;
        private final int argb;
        private GizmoBatch.Vertex[] lastCorners;

        private Tube(GizmoBatch batch, double radius, int argb) {
            this.batch = batch;
            this.radius = radius;
            this.argb = argb;
        }

        /**
         * Adds a section. The tube continues in the direction of the cross product of both axes.
         *
         * @param angle the angle between the surface normals and the side of the tube, used by rounded ends
         */
        private void addSection(Vector3dc center, Vector3dc axisU, Vector3dc axisV, double angle) {
            Vector3d dir = axisU.cross(axisV, new Vector3d());
            double sin = Math.sin(angle);
            double cos = Math.cos(angle);
            GizmoBatch.Vertex[] corners = new GizmoBatch.Vertex[TUBE_SIDES];
            for (int i = 0; i < TUBE_SIDES; i++) {
                double side = 2.0 * Math.PI * i / TUBE_SIDES;
                Vector3d normal = new Vector3d()
                        .fma(sin, dir)
                        .fma(cos * Math.cos(side), axisU)
                        .fma(cos * Math.sin(side), axisV);
                corners[i] = batch.vertex(new Vector3d(center).fma(radius, normal), shade(normal, argb));
            }
            if (lastCorners != null) {
                for (int i = 0; i < TUBE_SIDES; i++) {
                    int next = (i + 1) % TUBE_SIDES;
                    batch.addQuad(lastCorners[i], lastCorners[next], corners[next], corners[i]);
                }
            }
            lastCorners = corners;
        }
    }
}
