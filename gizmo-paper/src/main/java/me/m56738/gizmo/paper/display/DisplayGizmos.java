package me.m56738.gizmo.paper.display;

import me.m56738.gizmo.api.GizmoFactory;
import me.m56738.gizmo.paper.api.PaperGizmos;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class DisplayGizmos implements PaperGizmos {
    private final Plugin plugin;
    private final JOMLMapper mapper;
    private final Listener listener;

    private DisplayGizmos(Plugin plugin, JOMLMapper mapper) {
        this.plugin = plugin;
        this.mapper = mapper;
        this.listener = new DisplayListener(this);
        plugin.getServer().getPluginManager().registerEvents(this.listener, plugin);
    }

    public static DisplayGizmos create(Plugin plugin) {
        try {
            return new DisplayGizmos(plugin, new JOMLMapper());
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public GizmoFactory player(Player player) {
        return new DisplayCubeGizmoFactory(player, plugin, mapper);
    }

    @Override
    public boolean isGizmo(Entity entity) {
        return entity.getPersistentDataContainer().getOrDefault(DisplayCubeGizmo.KEY, PersistentDataType.BOOLEAN, false);
    }

    @Override
    public void close() {
        HandlerList.unregisterAll(listener);
    }
}
