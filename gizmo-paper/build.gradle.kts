plugins {
    id("gizmo.base")
    id("net.neoforged.moddev")
}

// Vanilla is only available in tests
neoForge {
    enable {
        neoFormVersion = libs.versions.neoform.get()
        enabledSourceSets = setOf(sourceSets["test"])
    }
}

dependencies {
    api(project(":gizmo-common"))
    compileOnly(libs.paper.api)

    testImplementation(testFixtures(project(":gizmo-modded")))
    testImplementation(libs.paper.api)
    testRuntimeOnly(libs.junit.platform.launcher)
    accessTransformers(project(":gizmo-modded"))
}
