package me.m56738.gizmo.modded.network;

import me.m56738.gizmo.protocol.RemoveGizmoPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public record RemoveGizmoPayload(RemoveGizmoPacket packet) implements CustomPacketPayload {
    public static final Type<RemoveGizmoPayload> TYPE = new Type<>(Identifier.parse(RemoveGizmoPacket.CHANNEL));
    public static final StreamCodec<FriendlyByteBuf, RemoveGizmoPayload> STREAM_CODEC = GizmoPayloads.codec(
            RemoveGizmoPacket::read,
            RemoveGizmoPayload::packet,
            RemoveGizmoPayload::new
    );

    @Override
    public Type<RemoveGizmoPayload> type() {
        return TYPE;
    }
}
