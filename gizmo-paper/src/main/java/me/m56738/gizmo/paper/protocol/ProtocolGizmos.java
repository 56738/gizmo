package me.m56738.gizmo.paper.protocol;

import me.m56738.gizmo.api.GizmoFactory;
import me.m56738.gizmo.paper.api.PaperGizmos;
import me.m56738.gizmo.protocol.GizmoChannels;
import me.m56738.gizmo.protocol.GizmoPacket;
import me.m56738.gizmo.protocol.GizmoPacketSender;
import me.m56738.gizmo.protocol.ProtocolGizmoFactory;
import me.m56738.gizmo.protocol.ProtocolGizmoTracker;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.messaging.Messenger;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@ApiStatus.Internal
public final class ProtocolGizmos implements PaperGizmos {
    private final Plugin plugin;
    private final PaperGizmos fallback;
    private final Map<UUID, ProtocolGizmoTracker> trackers = new HashMap<>();
    private final Listener listener;

    private ProtocolGizmos(Plugin plugin, PaperGizmos fallback) {
        this.plugin = plugin;
        this.fallback = fallback;

        Messenger messenger = plugin.getServer().getMessenger();
        List<String> registered = new ArrayList<>(GizmoChannels.ALL.size());
        try {
            for (String channel : GizmoChannels.ALL) {
                messenger.registerOutgoingPluginChannel(plugin, channel);
                registered.add(channel);
            }
        } catch (Throwable e) {
            for (String channel : registered) {
                messenger.unregisterOutgoingPluginChannel(plugin, channel);
            }
            throw e;
        }

        this.listener = new QuitListener();
        plugin.getServer().getPluginManager().registerEvents(this.listener, plugin);
    }

    public static PaperGizmos create(Plugin plugin, PaperGizmos fallback) {
        return new ProtocolGizmos(plugin, fallback);
    }

    @Override
    public GizmoFactory player(Player player) {
        ProtocolGizmoTracker tracker = trackers.computeIfAbsent(player.getUniqueId(), id -> new ProtocolGizmoTracker());
        return new ProtocolGizmoFactory(new PaperPacketSender(plugin, player), tracker, () -> fallback.player(player));
    }

    @Override
    public boolean isGizmo(Entity entity) {
        return fallback.isGizmo(entity);
    }

    @Override
    public void close() {
        List<ProtocolGizmoTracker> snapshot = new ArrayList<>(trackers.values());
        trackers.clear();
        for (ProtocolGizmoTracker tracker : snapshot) {
            tracker.hideAll();
        }
        HandlerList.unregisterAll(listener);
        Messenger messenger = plugin.getServer().getMessenger();
        for (String channel : GizmoChannels.ALL) {
            messenger.unregisterOutgoingPluginChannel(plugin, channel);
        }
        fallback.close();
    }

    private final class QuitListener implements Listener {
        @EventHandler
        public void onQuit(PlayerQuitEvent event) {
            ProtocolGizmoTracker tracker = trackers.remove(event.getPlayer().getUniqueId());
            if (tracker != null) {
                tracker.clear();
            }
        }
    }

    private record PaperPacketSender(Plugin plugin, Player player) implements GizmoPacketSender {
        @Override
        public boolean supports(String channel) {
            return player.isOnline() && player.getListeningPluginChannels().contains(channel);
        }

        @Override
        public void send(GizmoPacket packet) {
            if (player.isOnline()) {
                player.sendPluginMessage(plugin, packet.channel(), packet.toByteArray());
            }
        }
    }
}
