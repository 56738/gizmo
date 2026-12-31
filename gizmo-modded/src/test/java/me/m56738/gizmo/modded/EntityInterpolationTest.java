package me.m56738.gizmo.modded;

import me.m56738.gizmo.modded.api.ModdedServerGizmos;
import net.minecraft.world.entity.EntityType;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Compares the interpolation returned by the API with the interpolation used by the vanilla client.
 */
class EntityInterpolationTest {
    @TestFactory
    Stream<DynamicTest> matchesClient() {
        return VanillaEntities.types()
                .map(type -> DynamicTest.dynamicTest(EntityType.getKey(type).toString(), () -> assertEquals(
                        VanillaEntities.getClientInterpolation(type),
                        ModdedServerGizmos.getInterpolation(VanillaEntities.createServerEntity(type)))));
    }
}
