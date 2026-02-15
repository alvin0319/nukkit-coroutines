plugins {
    alias(libs.plugins.kotlin)
}

dependencies {
    api(project(":nukkit-coroutines-api"))
    compileOnly(libs.powernukkitx)
    compileOnly(libs.kotlinx.coroutines.core)
}
