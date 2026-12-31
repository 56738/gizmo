package me.m56738.gizmo.protocol;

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
public record PointGizmoPacket(
        UUID id,
        Vector3dc position,
        Vector3dc offset,
        Quaterniondc rotation,
        int color,
        GizmoInterpolation interpolation,
        double size,
        boolean billboard
) implements GizmoPacket {
    public static final String CHANNEL = GizmoChannels.POINT_V1;

    public PointGizmoPacket(
            UUID id,
            Vector3dc position,
            Vector3dc offset,
            Quaterniondc rotation,
            int color,
            GizmoInterpolation interpolation,
            double size,
            boolean billboard) {
        this.id = id;
        this.position = new Vector3d(position);
        this.offset = new Vector3d(offset);
        this.rotation = new Quaterniond(rotation);
        this.color = color;
        this.interpolation = interpolation;
        this.size = size;
        this.billboard = billboard;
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
        out.writeDouble(size);
        out.writeBoolean(billboard);
    }

    public static PointGizmoPacket read(DataInput in) throws IOException {
        UUID id = ProtocolIO.readUuid(in);
        Vector3dc position = ProtocolIO.readVector3d(in);
        Vector3dc offset = ProtocolIO.readVector3d(in);
        Quaterniondc rotation = ProtocolIO.readQuaterniond(in);
        int color = in.readInt();
        GizmoInterpolation interpolation = ProtocolIO.readInterpolation(in);
        double size = in.readDouble();
        boolean billboard = in.readBoolean();
        return new PointGizmoPacket(id, position, offset, rotation, color, interpolation, size, billboard);
    }
}
