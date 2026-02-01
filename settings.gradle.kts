pluginManagement {
    includeBuild("build-logic")

    plugins {
        id("org.springframework.boot") version providers.gradleProperty("springBootVersion").get()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}

rootProject.name = "todo-challenge"

include("model")
include("core")
include("core-client")