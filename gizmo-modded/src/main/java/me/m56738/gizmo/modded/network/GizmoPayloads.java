package me.m56738.gizmo.modded.network;

import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import me.m56738.gizmo.protocol.BoxGizmoPacket;
import me.m56738.gizmo.protocol.CircleGizmoPacket;
import me.m56738.gizmo.protocol.GizmoChannels;
import me.m56738.gizmo.protocol.GizmoPacket;
import me.m56738.gizmo.protocol.LineGizmoPacket;
import me.m56738.gizmo.protocol.PointGizmoPacket;
import me.m56738.gizmo.protocol.RemoveGizmoPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.function.Function;

@ApiStatus.Internal
public final class GizmoPayloads {
    private GizmoPayloads() {
    }

    public static CustomPacketPayload toPayload(GizmoPacket packet) {
        return switch (packet) {
            case PointGizmoPacket p -> new PointGizmoPayload(p);
            case LineGizmoPacket p -> new LineGizmoPayload(p);
            case CircleGizmoPacket p -> new CircleGizmoPayload(p);
            case BoxGizmoPacket p -> new BoxGizmoPayload(p);
            case RemoveGizmoPacket p -> new RemoveGizmoPayload(p);
            default -> throw new IllegalArgumentException("Unsupported gizmo packet: " + packet.getClass().getName());
        };
    }

    public static CustomPacketPayload.@Nullable Type<?> typeForChannel(String channel) {
        return switch (channel) {
            case GizmoChannels.POINT_V1 -> PointGizmoPayload.TYPE;
            case GizmoChannels.LINE_V1 -> LineGizmoPayload.TYPE;
            case GizmoChannels.CIRCLE_V1 -> CircleGizmoPayload.TYPE;
            case GizmoChannels.BOX_V1 -> BoxGizmoPayload.TYPE;
            case GizmoChannels.REMOVE_V1 -> RemoveGizmoPayload.TYPE;
            default -> null;
        };
    }

    static <T extends CustomPacketPayload, P extends GizmoPacket> StreamCodec<FriendlyByteBuf, T> codec(
            PacketReader<P> reader,
            Function<T, P> unwrap,
            Function<P, T> wrap) {
        return new StreamCodec<>() {
            @Override
            public T decode(FriendlyByteBuf buf) {
                try {
                    return wrap.apply(reader.read(new ByteBufInputStream(buf)));
                } catch (IOException e) {
                    throw new DecoderException("Failed to decode gizmo payload", e);
                }
            }

            @Override
            public void encode(FriendlyByteBuf buf, T value) {
                try {
                    unwrap.apply(value).write((DataOutput) new ByteBufOutputStream(buf));
                } catch (IOException e) {
                    throw new EncoderException("Failed to encode gizmo payload", e);
                }
            }
        };
    }

    @FunctionalInterface
    interface PacketReader<P extends GizmoPacket> {
        P read(DataInput in) throws IOException;
    }
}
