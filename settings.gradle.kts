rootProject.name = "gizmo"

pluginManagement {
    includeBuild("build-logic")
    repositories {
        maven("https://maven.fabricmc.net")
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("net.fabricmc.fabric-loom-repositories") version "1.20.2"
    id("net.neoforged.moddev.repositories") version "2.0.152"
}

dependencyResolutionManagement {
    repositories {
        maven("https://repo.papermc.io/repository/maven-public")
    }
}

include("gizmo-common")
include("gizmo-fabric")
include("gizmo-modded")
include("gizmo-neoforge")
include("gizmo-paper")
