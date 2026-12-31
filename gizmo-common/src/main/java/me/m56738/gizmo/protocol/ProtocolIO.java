package me.m56738.gizmo.protocol;

import me.m56738.gizmo.api.GizmoAxis;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.UUID;

final class ProtocolIO {
    private ProtocolIO() {
    }

    static void writeUuid(DataOutput out, UUID uuid) throws IOException {
        out.writeLong(uuid.getMostSignificantBits());
        out.writeLong(uuid.getLeastSignificantBits());
    }

    static UUID readUuid(DataInput in) throws IOException {
        return new UUID(in.readLong(), in.readLong());
    }

    static void writeVector3d(DataOutput out, Vector3dc vec) throws IOException {
        out.writeDouble(vec.x());
        out.writeDouble(vec.y());
        out.writeDouble(vec.z());
    }

    static Vector3dc readVector3d(DataInput in) throws IOException {
        return new Vector3d(in.readDouble(), in.readDouble(), in.readDouble());
    }

    static void writeQuaterniond(DataOutput out, Quaterniondc rot) throws IOException {
        out.writeDouble(rot.x());
        out.writeDouble(rot.y());
        out.writeDouble(rot.z());
        out.writeDouble(rot.w());
    }

    static Quaterniondc readQuaterniond(DataInput in) throws IOException {
        return new Quaterniond(in.readDouble(), in.readDouble(), in.readDouble(), in.readDouble());
    }

    static void writeAxis(DataOutput out, GizmoAxis axis) throws IOException {
        switch (axis) {
            case X -> out.writeByte(0);
            case Y -> out.writeByte(1);
            case Z -> out.writeByte(2);
            default -> throw new IOException("Unsupported axis: " + axis);
        }
    }

    static GizmoAxis readAxis(DataInput in) throws IOException {
        byte value = in.readByte();
        return switch (value) {
            case 0 -> GizmoAxis.X;
            case 1 -> GizmoAxis.Y;
            case 2 -> GizmoAxis.Z;
            default -> throw new IOException("Unknown axis id: " + value);
        };
    }
}
