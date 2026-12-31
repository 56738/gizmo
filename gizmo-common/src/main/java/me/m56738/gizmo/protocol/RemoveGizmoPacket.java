package me.m56738.gizmo.protocol;

import org.jetbrains.annotations.ApiStatus;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.UUID;

@ApiStatus.Internal
public record RemoveGizmoPacket(UUID id) implements GizmoPacket {
    public static final String CHANNEL = GizmoChannels.REMOVE_V1;

    @Override
    public String channel() {
        return CHANNEL;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        ProtocolIO.writeUuid(out, id);
    }

    public static RemoveGizmoPacket read(DataInput in) throws IOException {
        return new RemoveGizmoPacket(ProtocolIO.readUuid(in));
    }
}
