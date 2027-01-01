plugins {
    id("gizmo.base")
    id("net.neoforged.moddev")
    alias(libs.plugins.resource.factory.neoforge.convention)
}

neoForge {
    enable {
        version = libs.versions.neoforge.get()
    }
    mods {
        register("gizmo") {
            sourceSet(sourceSets["main"])
        }
    }
}

dependencies {
    api(project(":gizmo-modded"))
    accessTransformers(project(":gizmo-modded"))
    jarJar(project(":gizmo-modded"))
    jarJar(project(":gizmo-common"))
}

tasks {
    jar {
        manifest {
            attributes["Automatic-Module-Name"] = "me.m56738.gizmo.neoforge"
        }
        from(configurations.accessTransformers) {
            rename { "META-INF/accesstransformer.cfg" }
        }
    }
}

neoForgeModsToml {
    license = "GNU GPLv3"
    issueTrackerUrl = "https://github.com/56738/gizmo/issues"
    mod("gizmo") {
        version = project.version.toString()
        displayName = "Gizmo"
        displayUrl = "https://github.com/56738/gizmo"
        authors = "56738"
        description = "Gizmo utility library"
        dependencies {
            required("neoforge", "[${libs.versions.neoforge.get()},)")
            required("minecraft", versionRange = minecraftVersionRange(libs.versions.minecraft.get()))
        }
    }
}

fun minecraftVersionRange(version: String): String {
    val (major, minor) = version.split(".").map { it.toInt() }
    return "[$version,$major.${minor + 1})"
}
