plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

dependencies {
    implementation("io.spring.gradle:dependency-management-plugin:${providers.gradleProperty("dependencyManagementPluginVersion").get()}")
    implementation("org.springframework.boot:spring-boot-gradle-plugin:${providers.gradleProperty("springBootVersion").get()}")
}