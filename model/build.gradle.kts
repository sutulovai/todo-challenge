plugins {
    id("conventions.java-common")
    id("conventions.test-fixtures")
    kotlin("jvm") version "2.2.21"
}

dependencies {
    compileOnly("com.fasterxml.jackson.core:jackson-annotations")
    compileOnly("io.swagger.core.v3:swagger-core-jakarta:2.2.28")
    compileOnly("jakarta.validation:jakarta.validation-api")

    testImplementation(testFixtures(project(":model")))
    implementation(kotlin("stdlib-jdk8"))
}
repositories {
    mavenCentral()
}
kotlin {
    jvmToolchain(21)
}