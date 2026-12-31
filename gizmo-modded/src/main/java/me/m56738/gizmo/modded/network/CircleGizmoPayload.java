package me.m56738.gizmo.modded.network;

import me.m56738.gizmo.protocol.CircleGizmoPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public record CircleGizmoPayload(CircleGizmoPacket packet) implements CustomPacketPayload {
    public static final Type<CircleGizmoPayload> TYPE = new Type<>(Identifier.parse(CircleGizmoPacket.CHANNEL));
    public static final StreamCodec<FriendlyByteBuf, CircleGizmoPayload> STREAM_CODEC = GizmoPayloads.codec(
            CircleGizmoPacket::read,
            CircleGizmoPayload::packet,
            CircleGizmoPayload::new
    );

    @Override
    public Type<CircleGizmoPayload> type() {
        return TYPE;
    }
}
