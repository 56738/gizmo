package me.m56738.gizmo.paper.api;

import me.m56738.gizmo.api.GizmoFactory;
import me.m56738.gizmo.api.GizmoInterpolation;
import me.m56738.gizmo.paper.display.DisplayGizmos;
import me.m56738.gizmo.paper.protocol.ProtocolGizmos;
import org.bukkit.entity.Allay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.entity.Shulker;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface PaperGizmos extends AutoCloseable {
    static PaperGizmos create(Plugin plugin) {
        return ProtocolGizmos.create(plugin, DisplayGizmos.create(plugin));
    }

    /**
     * Returns the interpolation which matches the movement of an entity on the client.
     */
    static GizmoInterpolation getInterpolation(Entity entity) {
        return switch (entity) {
            case Display display -> GizmoInterpolation.linear(display.getTeleportDuration());
            case Allay _, Mannequin _ -> GizmoInterpolation.stepped(2);
            case Shulker _ -> GizmoInterpolation.LINEAR;
            case LivingEntity _ -> GizmoInterpolation.STEPPED;
            default -> GizmoInterpolation.LINEAR;
        };
    }

    GizmoFactory player(Player player);

    boolean isGizmo(Entity entity);

    @Override
    void close();
}
