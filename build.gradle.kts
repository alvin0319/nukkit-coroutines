plugins {
    alias(libs.plugins.kotlin)
}

allprojects {
    group = "dev.minjae.nukkit"
    version = "1.0-SNAPSHOT"
}

subprojects {
    if (!project.name.endsWith("example")) {
        plugins.apply("java-library")
        plugins.apply("maven-publish")

        configure<JavaPluginExtension> {
            withSourcesJar()
            withJavadocJar()
        }

        configure<PublishingExtension> {
            publications {
                create<MavenPublication>("maven") {
                    from(components["java"])
                    groupId = project.group.toString()
                    version = project.version.toString()
                    artifactId = project.name
                }
            }
            repositories {
                maven {
                    name = "minjae-repo-snapshots"
                    url = uri("https://repo.minjae.dev/snapshots")
                    credentials {
                        username = System.getenv("MAVEN_USERNAME")
                        password = System.getenv("MAVEN_PASSWORD")
                    }
                }
            }
        }
    }
}
