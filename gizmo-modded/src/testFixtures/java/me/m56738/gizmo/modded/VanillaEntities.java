package me.m56738.gizmo.modded;

import com.mojang.authlib.GameProfile;
import me.m56738.gizmo.api.GizmoInterpolation;
import net.minecraft.SharedConstants;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.entity.AbstractInterpolationHandler;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.SteppedInterpolationHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.Scoreboard;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Creates vanilla entities without a running game.
 */
public final class VanillaEntities {
    /**
     * The teleport duration of all display entities.
     */
    public static final int TELEPORT_DURATION = 7;

    private static final Level CLIENT_LEVEL;
    private static final Level SERVER_LEVEL;

    static {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        RegistryAccess registries = loadRegistries();
        CLIENT_LEVEL = createLevel(ClientLevel.class, registries, true);
        SERVER_LEVEL = createLevel(Level.class, registries, false);
    }

    private VanillaEntities() {
    }

    public static Stream<EntityType<?>> types() {
        return BuiltInRegistries.ENTITY_TYPE.stream();
    }

    public static EntityType<?> type(String key) {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(key)).orElseThrow();
    }

    public static Entity createServerEntity(EntityType<?> type) {
        return createEntity(type, SERVER_LEVEL);
    }

    /**
     * Returns the interpolation which is used by the vanilla client.
     */
    public static GizmoInterpolation getClientInterpolation(EntityType<?> type) throws ReflectiveOperationException {
        InterpolationHandler handler = createEntity(type, CLIENT_LEVEL).getInterpolation();
        if (handler == InterpolationHandler.NO_OP) {
            return GizmoInterpolation.LINEAR;
        }
        Field stepsField = AbstractInterpolationHandler.class.getDeclaredField("interpolationSteps");
        stepsField.setAccessible(true);
        int steps = stepsField.getInt(handler);
        return switch (handler) {
            case LinearInterpolationHandler _ -> GizmoInterpolation.linear(steps);
            case SteppedInterpolationHandler _ -> GizmoInterpolation.stepped(steps);
            default -> throw new AssertionError("Unknown interpolation handler: " + handler.getClass());
        };
    }

    private static Entity createEntity(EntityType<?> type, Level level) {
        if (type == EntityTypes.PLAYER) {
            GameProfile profile = new GameProfile(UUID.randomUUID(), "test");
            if (level instanceof ClientLevel l) {
                return new RemotePlayer(l, profile);
            }
            return new Player(level, profile) {
                @Override
                public GameType gameMode() {
                    return GameType.SURVIVAL;
                }
            };
        }
        Entity entity = Objects.requireNonNull(type.create(level, EntitySpawnReason.LOAD));
        if (entity instanceof Display display) {
            display.setPosRotInterpolationDuration(TELEPORT_DURATION);
        }
        return entity;
    }

    private static Level createLevel(Class<? extends Level> type, RegistryAccess registries, boolean clientSide) {
        Level level = mock(type);
        when(level.isClientSide()).thenReturn(clientSide);
        when(level.registryAccess()).thenReturn(registries);
        when(level.enabledFeatures()).thenReturn(FeatureFlags.VANILLA_SET);
        when(level.getScoreboard()).thenReturn(new Scoreboard());
        when(level.environmentAttributes()).thenReturn(EnvironmentAttributeSystem.builder().build());
        return level;
    }

    /**
     * Loads the vanilla data pack and item components, which are needed to create some entities.
     *
     * @see net.minecraft.server.WorldLoader
     */
    private static RegistryAccess loadRegistries() {
        try (CloseableResourceManager resources = new MultiPackResourceManager(
                PackType.SERVER_DATA,
                List.of(ServerPacksSource.createVanillaPackSource().fullResources()))) {
            LayeredRegistryAccess<RegistryLayer> layers = RegistryLayer.createRegistryAccess();
            List<Registry.PendingTags<?>> tags = TagLoader.loadTagsForExistingRegistries(
                    resources, layers.getLayer(RegistryLayer.STATIC));
            List<HolderLookup.RegistryLookup<?>> context = TagLoader.buildUpdatedLookups(
                    layers.getAccessForLoading(RegistryLayer.WORLD), tags);
            RegistryAccess.Frozen world = RegistryDataLoader.load(
                    resources, context, RegistryDataLoader.WORLD_REGISTRIES, Runnable::run).join();

            HolderLookup.Provider lookup = HolderLookup.Provider.create(
                    Stream.concat(context.stream(), world.listRegistries()));
            tags.forEach(Registry.PendingTags::apply);
            BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(lookup)
                    .forEach(DataComponentInitializers.PendingComponents::apply);
            return layers.replaceFrom(RegistryLayer.WORLD, world).compositeAccess();
        }
    }
}
