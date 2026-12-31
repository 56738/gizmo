import xyz.jpenilla.resourcefactory.fabric.ModMenuBadge

plugins {
    id("gizmo.base")
    id("net.fabricmc.fabric-loom")
    alias(libs.plugins.resource.factory.fabric.convention)
}

loom {
    splitEnvironmentSourceSets()
    accessWidenerPath = file("src/main/resources/gizmo.classtweaker")
    mods {
        register("gizmo") {
            sourceSet("main")
            sourceSet("client")
        }
    }
}

dependencies {
    minecraft(libs.minecraft)

    implementation(project(":gizmo-modded"))

    implementation(libs.fabric.loader)
    implementation(fabricApiLibs.data.attachment.api.v1)
    implementation(fabricApiLibs.networking.api.v1)
    compileOnly(fabricApiLibs.lifecycle.events.v1)
    "clientImplementation"(fabricApiLibs.lifecycle.events.v1)
    "clientImplementation"(fabricApiLibs.rendering.v1)

    include(project(":gizmo-modded"))
    include(project(":gizmo-common"))
}

fabricModJson {
    id = "gizmo"
    name = "Gizmo"
    description = "Gizmo utility library"
    accessWidener = "gizmo.classtweaker"
    author("56738")
    mainEntrypoint("me.m56738.gizmo.fabric.GizmoMod")
    clientEntrypoint("me.m56738.gizmo.fabric.client.GizmoClientMod")
    license("GPL-3.0-or-later")
    contact {
        sources = "https://github.com/56738/gizmo"
    }
    depends("fabricloader", ">=" + libs.versions.fabric.loader.get())
    depends("java", ">=" + java.toolchain.languageVersion.get().asInt())
    depends("minecraft", "~" + libs.versions.minecraft.get())
    depends("fabric-data-attachment-api-v1", "*")
    depends("fabric-lifecycle-events-v1", "*")
    depends("fabric-networking-api-v1", "*")
    modMenu {
        badge(ModMenuBadge.LIBRARY)
    }
}
