package me.m56738.gizmo.neoforge;

import me.m56738.gizmo.modded.network.BoxGizmoPayload;
import me.m56738.gizmo.modded.network.CircleGizmoPayload;
import me.m56738.gizmo.modded.network.LineGizmoPayload;
import me.m56738.gizmo.modded.network.PointGizmoPayload;
import me.m56738.gizmo.modded.network.RemoveGizmoPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

@Mod(GizmoMod.MOD_ID)
public class GizmoMod {
    public static final String MOD_ID = "gizmo";

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MOD_ID);

    public static final Supplier<AttachmentType<Boolean>> GIZMO_MARKER = ATTACHMENT_TYPES.register("gizmo",
            () -> AttachmentType.builder(() -> false).build());

    public GizmoMod(IEventBus modBus) {
        ATTACHMENT_TYPES.register(modBus);
        modBus.addListener(this::onRegisterPayloads);
    }

    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1").optional();
        registrar.playToClient(PointGizmoPayload.TYPE, PointGizmoPayload.STREAM_CODEC);
        registrar.playToClient(LineGizmoPayload.TYPE, LineGizmoPayload.STREAM_CODEC);
        registrar.playToClient(CircleGizmoPayload.TYPE, CircleGizmoPayload.STREAM_CODEC);
        registrar.playToClient(BoxGizmoPayload.TYPE, BoxGizmoPayload.STREAM_CODEC);
        registrar.playToClient(RemoveGizmoPayload.TYPE, RemoveGizmoPayload.STREAM_CODEC);
    }
}
