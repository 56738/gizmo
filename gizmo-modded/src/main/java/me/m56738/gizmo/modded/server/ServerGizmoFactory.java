package me.m56738.gizmo.modded.server;

import me.m56738.gizmo.cube.CubeGizmo;
import me.m56738.gizmo.cube.CubeGizmoFactory;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public abstract class ServerGizmoFactory implements CubeGizmoFactory {
    private final ServerPlayer player;

    public ServerGizmoFactory(ServerPlayer player) {
        this.player = player;
    }

    protected abstract CubeGizmo createCube(ServerPlayer player);

    @Override
    public CubeGizmo createCube() {
        return createCube(player);
    }

    @Override
    public boolean isVisibleThroughWalls() {
        return true;
    }
}
