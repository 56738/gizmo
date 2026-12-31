package me.m56738.gizmo.paper.display;

import me.m56738.gizmo.paper.api.PaperGizmos;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.entity.EntityTeleportEvent;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class DisplayListener implements Listener {
    private final PaperGizmos gizmos;

    public DisplayListener(PaperGizmos gizmos) {
        this.gizmos = gizmos;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onSpawn(EntitySpawnEvent event) {
        if (gizmos.isGizmo(event.getEntity())) {
            event.setCancelled(false);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onTeleport(EntityTeleportEvent event) {
        if (gizmos.isGizmo(event.getEntity())) {
            event.setCancelled(false);
        }
    }
}
