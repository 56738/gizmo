package me.m56738.gizmo.modded.network;

import me.m56738.gizmo.protocol.PointGizmoPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public record PointGizmoPayload(PointGizmoPacket packet) implements CustomPacketPayload {
    public static final Type<PointGizmoPayload> TYPE = new Type<>(Identifier.parse(PointGizmoPacket.CHANNEL));
    public static final StreamCodec<FriendlyByteBuf, PointGizmoPayload> STREAM_CODEC = GizmoPayloads.codec(
            PointGizmoPacket::read,
            PointGizmoPayload::packet,
            PointGizmoPayload::new
    );

    @Override
    public Type<PointGizmoPayload> type() {
        return TYPE;
    }
}
