import org.springframework.boot.gradle.tasks.bundling.BootJar

plugins {
    id("org.springframework.boot")
    id("conventions.spring-boot-dependencies")
    id("io.spring.dependency-management")
    id("conventions.java-common")
}

tasks.named<BootJar>("bootJar") {
    archiveClassifier.set("boot")
}

tasks.named<Jar>("jar") {
    enabled = false
}