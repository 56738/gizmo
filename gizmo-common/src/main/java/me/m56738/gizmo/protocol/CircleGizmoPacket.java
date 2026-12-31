package me.m56738.gizmo.protocol;

import me.m56738.gizmo.api.GizmoAxis;
import me.m56738.gizmo.api.GizmoInterpolation;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.UUID;

@ApiStatus.Internal
public record CircleGizmoPacket(
        UUID id,
        Vector3dc position,
        Vector3dc offset,
        Quaterniondc rotation,
        int color,
        GizmoInterpolation interpolation,
        GizmoAxis axis,
        double radius,
        double width
) implements GizmoPacket {
    public static final String CHANNEL = GizmoChannels.CIRCLE_V1;

    public CircleGizmoPacket(
            UUID id,
            Vector3dc position,
            Vector3dc offset,
            Quaterniondc rotation,
            int color,
            GizmoInterpolation interpolation,
            GizmoAxis axis,
            double radius,
            double width) {
        this.id = id;
        this.position = new Vector3d(position);
        this.offset = new Vector3d(offset);
        this.rotation = new Quaterniond(rotation);
        this.color = color;
        this.interpolation = interpolation;
        this.axis = axis;
        this.radius = radius;
        this.width = width;
    }

    @Override
    public String channel() {
        return CHANNEL;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        ProtocolIO.writeUuid(out, id);
        ProtocolIO.writeVector3d(out, position);
        ProtocolIO.writeVector3d(out, offset);
        ProtocolIO.writeQuaterniond(out, rotation);
        out.writeInt(color);
        ProtocolIO.writeInterpolation(out, interpolation);
        ProtocolIO.writeAxis(out, axis);
        out.writeDouble(radius);
        out.writeDouble(width);
    }

    public static CircleGizmoPacket read(DataInput in) throws IOException {
        UUID id = ProtocolIO.readUuid(in);
        Vector3dc position = ProtocolIO.readVector3d(in);
        Vector3dc offset = ProtocolIO.readVector3d(in);
        Quaterniondc rotation = ProtocolIO.readQuaterniond(in);
        int color = in.readInt();
        GizmoInterpolation interpolation = ProtocolIO.readInterpolation(in);
        GizmoAxis axis = ProtocolIO.readAxis(in);
        double radius = in.readDouble();
        double width = in.readDouble();
        return new CircleGizmoPacket(id, position, offset, rotation, color, interpolation, axis, radius, width);
    }
}
