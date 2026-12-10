plugins {
    id("com.android.library")
    id("maven-publish")
}

group = "io.github.eyoblabs"
version = "0.1.0"

android {
    namespace = "com.vexor.player"
    compileSdk = 36

    defaultConfig {
        minSdk = 23
        consumerProguardFiles("consumer-rules.pro")
    }

    sourceSets.named("main") {
        kotlin.directories += "src/main/kotlin"
    }

    sourceSets.named("test") {
        kotlin.directories += "src/test/kotlin"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    api("androidx.media3:media3-exoplayer:1.11.1")
    api("androidx.media3:media3-exoplayer-hls:1.11.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    testImplementation("junit:junit:4.13.2")
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                artifactId = "vexor-player"

                pom {
                    name.set("VexorPlayer")
                    description.set(
                        "VEXOR HLS playback for Android with short-lived token renewal, " +
                            "server-backed refresh, and playhead recovery.",
                    )
                    url.set("https://github.com/eyoblabs/vexor-android")
                    licenses {
                        license {
                            name.set("MIT License")
                            url.set("https://github.com/eyoblabs/vexor-android/blob/main/LICENSE")
                        }
                    }
                    developers {
                        developer {
                            id.set("eyoblabs")
                            name.set("Vexor")
                            url.set("https://github.com/eyoblabs")
                        }
                    }
                    scm {
                        url.set("https://github.com/eyoblabs/vexor-android")
                        connection.set("scm:git:https://github.com/eyoblabs/vexor-android.git")
                        developerConnection.set("scm:git:ssh://git@github.com/eyoblabs/vexor-android.git")
                    }
                }
            }
        }

        repositories {
            // Credentials come from the release workflow; local builds never publish.
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/eyoblabs/vexor-android")
                credentials {
                    username = System.getenv("GITHUB_ACTOR") ?: providers.gradleProperty("gpr.user").orNull
                    password = System.getenv("GITHUB_TOKEN") ?: providers.gradleProperty("gpr.key").orNull
                }
            }
        }
    }
}
