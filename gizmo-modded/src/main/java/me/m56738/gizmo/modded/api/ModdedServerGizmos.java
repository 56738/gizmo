package me.m56738.gizmo.modded.api;

import me.m56738.gizmo.api.GizmoFactory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.io.Closeable;

public interface ModdedServerGizmos extends Closeable {
    GizmoFactory player(ServerPlayer player);

    boolean isGizmo(Entity entity);

    @Override
    void close();
}
