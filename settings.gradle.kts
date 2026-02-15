rootProject.name = "nukkit-coroutines"

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
        maven("https://repo.powernukkitx.org/releases")
        maven("https://repo.opencollab.dev/maven-releases")
        maven("https://repo.opencollab.dev/maven-snapshots")
    }
}

include(":nukkit-coroutines-api")
include(":nukkit-coroutines-core")
include(":nukkit-coroutines-example")