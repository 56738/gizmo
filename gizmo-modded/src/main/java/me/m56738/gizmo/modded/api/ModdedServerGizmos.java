package me.m56738.gizmo.modded.api;

import me.m56738.gizmo.api.GizmoFactory;
import me.m56738.gizmo.api.GizmoInterpolation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SteppedInterpolationTracker;
import net.minecraft.world.entity.player.Player;

import java.io.Closeable;

public interface ModdedServerGizmos extends Closeable {
    /**
     * Returns the interpolation which matches the movement of a server-side entity on the client.
     */
    static GizmoInterpolation getInterpolation(Entity entity) {
        return switch (entity) {
            case Display display -> GizmoInterpolation.linear(display.getPosRotInterpolationDuration());
            case Player _ -> GizmoInterpolation.STEPPED;
            case Entity e when e.getInterpolation() instanceof SteppedInterpolationTracker ->
                    GizmoInterpolation.stepped(e.getType().updateInterval());
            default -> GizmoInterpolation.LINEAR;
        };
    }

    GizmoFactory player(ServerPlayer player);

    boolean isGizmo(Entity entity);

    @Override
    void close();
}
