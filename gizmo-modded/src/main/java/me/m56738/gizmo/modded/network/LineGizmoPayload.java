package me.m56738.gizmo.modded.network;

import me.m56738.gizmo.protocol.LineGizmoPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public record LineGizmoPayload(LineGizmoPacket packet) implements CustomPacketPayload {
    public static final Type<LineGizmoPayload> TYPE = new Type<>(Identifier.parse(LineGizmoPacket.CHANNEL));
    public static final StreamCodec<FriendlyByteBuf, LineGizmoPayload> STREAM_CODEC = GizmoPayloads.codec(
            LineGizmoPacket::read,
            LineGizmoPayload::packet,
            LineGizmoPayload::new
    );

    @Override
    public Type<LineGizmoPayload> type() {
        return TYPE;
    }
}
