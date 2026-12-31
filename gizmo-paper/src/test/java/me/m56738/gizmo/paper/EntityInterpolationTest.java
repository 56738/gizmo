package me.m56738.gizmo.paper;

import me.m56738.gizmo.modded.VanillaEntities;
import me.m56738.gizmo.paper.api.PaperGizmos;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.mockito.MockMakers;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

/**
 * Compares the interpolation returned by the API with the interpolation used by the vanilla client.
 */
class EntityInterpolationTest {
    @TestFactory
    Stream<DynamicTest> matchesClient() {
        return Arrays.stream(EntityType.values())
                .filter(type -> type != EntityType.UNKNOWN)
                .map(type -> DynamicTest.dynamicTest(type.getKey().toString(), () -> assertEquals(
                        VanillaEntities.getClientInterpolation(VanillaEntities.type(type.getKey().toString())),
                        PaperGizmos.getInterpolation(createEntity(type)))));
    }

    private static Entity createEntity(EntityType type) {
        Entity entity = mock(type.getEntityClass(), withSettings()
                .mockMaker(MockMakers.PROXY)
                .defaultAnswer(invocation -> {
                    throw new AssertionError("Unexpected call: " + invocation);
                }));
        if (entity instanceof Display display) {
            doReturn(VanillaEntities.TELEPORT_DURATION).when(display).getTeleportDuration();
        }
        return entity;
    }
}
