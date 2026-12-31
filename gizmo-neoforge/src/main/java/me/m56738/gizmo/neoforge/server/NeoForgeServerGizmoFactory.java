package me.m56738.gizmo.neoforge.server;

import me.m56738.gizmo.cube.CubeGizmo;
import me.m56738.gizmo.modded.server.ServerGizmoFactory;
import net.minecraft.server.level.ServerPlayer;

public class NeoForgeServerGizmoFactory extends ServerGizmoFactory {
    public NeoForgeServerGizmoFactory(ServerPlayer player) {
        super(player);
    }

    @Override
    protected CubeGizmo createCube(ServerPlayer player) {
        return new NeoForgeServerDisplayCubeGizmo(player);
    }
}
