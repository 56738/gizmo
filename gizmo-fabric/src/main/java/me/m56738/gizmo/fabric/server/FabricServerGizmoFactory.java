package me.m56738.gizmo.fabric.server;

import me.m56738.gizmo.cube.CubeGizmo;
import me.m56738.gizmo.modded.server.ServerGizmoFactory;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class FabricServerGizmoFactory extends ServerGizmoFactory {
    public FabricServerGizmoFactory(ServerPlayer player) {
        super(player);
    }

    @Override
    protected CubeGizmo createCube(ServerPlayer player) {
        return new FabricServerDisplayCubeGizmo(player);
    }
}
