package me.m56738.gizmo.modded.network;

import me.m56738.gizmo.protocol.BoxGizmoPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public record BoxGizmoPayload(BoxGizmoPacket packet) implements CustomPacketPayload {
    public static final Type<BoxGizmoPayload> TYPE = new Type<>(Identifier.parse(BoxGizmoPacket.CHANNEL));
    public static final StreamCodec<FriendlyByteBuf, BoxGizmoPayload> STREAM_CODEC = GizmoPayloads.codec(
            BoxGizmoPacket::read,
            BoxGizmoPayload::packet,
            BoxGizmoPayload::new
    );

    @Override
    public Type<BoxGizmoPayload> type() {
        return TYPE;
    }
}
