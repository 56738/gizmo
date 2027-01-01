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

    api(project(":gizmo-modded"))

    implementation(libs.fabric.api)
    implementation(libs.fabric.loader)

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
    depends("fabric-api", "*")
    modMenu {
        badge(ModMenuBadge.LIBRARY)
    }
}
