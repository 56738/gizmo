package me.m56738.gizmo.paper.api;

import me.m56738.gizmo.api.GizmoFactory;
import me.m56738.gizmo.paper.display.DisplayGizmos;
import me.m56738.gizmo.paper.protocol.ProtocolGizmos;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface PaperGizmos extends AutoCloseable {
    static PaperGizmos create(Plugin plugin) {
        return ProtocolGizmos.create(plugin, DisplayGizmos.create(plugin));
    }

    GizmoFactory player(Player player);

    boolean isGizmo(Entity entity);

    @Override
    void close();
}
