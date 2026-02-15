plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.shadow)
}

dependencies {
    testImplementation(kotlin("test"))
    compileOnly(libs.powernukkitx)
    compileOnly(libs.kotlinx.coroutines.core)
    implementation(project(":nukkit-coroutines-core"))
    implementation(project(":nukkit-coroutines-api"))
}
