plugins {
    id("conventions.java-common")
}

val functionalTest by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}

val functionalTestImplementation by configurations.getting {
    extendsFrom(
        configurations.implementation.get(),
        configurations.testImplementation.get()
    )
}

val functionalTestTask = tasks.register<Test>("functionalTest") {
    useJUnitPlatform()
    description = "Runs the functional tests."
    group = "verification"
    testClassesDirs = functionalTest.output.classesDirs
    classpath = functionalTest.runtimeClasspath
    shouldRunAfter("test")
}

tasks.check {
    dependsOn(functionalTestTask)
}

dependencies {
    functionalTestImplementation("org.springframework.boot:spring-boot-starter-test")
}