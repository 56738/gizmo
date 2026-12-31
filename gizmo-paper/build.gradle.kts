plugins {
    id("gizmo.base")
}

dependencies {
    api(project(":gizmo-common"))
    compileOnly(libs.paper.api)
}
