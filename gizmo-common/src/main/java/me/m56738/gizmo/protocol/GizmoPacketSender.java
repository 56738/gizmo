package me.m56738.gizmo.protocol;

import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public interface GizmoPacketSender {
    boolean supports(String channel);

    void send(GizmoPacket packet);
}
