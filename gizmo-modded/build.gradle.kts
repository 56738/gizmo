plugins {
    id("gizmo.base")
    id("java-test-fixtures")
    id("net.neoforged.moddev")
}

neoForge {
    validateAccessTransformers = true
    enable {
        neoFormVersion = libs.versions.neoform.get()
    }
    accessTransformers {
        publish(file("src/main/resources/META-INF/accesstransformer.cfg"))
    }
    addModdingDependenciesTo(sourceSets["test"])
    addModdingDependenciesTo(sourceSets["testFixtures"])
}

dependencies {
    api(project(":gizmo-common"))

    testFixturesApi(platform(libs.junit.bom))
    testFixturesApi(libs.junit.jupiter)
    testFixturesApi(libs.mockito.core)
    testRuntimeOnly(libs.junit.platform.launcher)
}

// Don't publish the test fixtures
(components["java"] as AdhocComponentWithVariants).apply {
    withVariantsFromConfiguration(configurations["testFixturesApiElements"]) { skip() }
    withVariantsFromConfiguration(configurations["testFixturesRuntimeElements"]) { skip() }
}

tasks {
    jar {
        manifest {
            attributes["Automatic-Module-Name"] = "me.m56738.gizmo.modded"
            attributes["FMLModType"] = "GAMELIBRARY"
        }
    }
}
