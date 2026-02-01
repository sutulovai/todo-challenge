plugins {
    id("conventions.java-common")
    id("conventions.functional-tests")
    id("conventions.test-fixtures")
}

dependencies {
    implementation(project(":model"))
    implementation(platform("org.springframework.boot:spring-boot-dependencies:${providers.gradleProperty("springBootVersion").get()}"))

    testImplementation(testFixtures(project(":model")))
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.wiremock.integrations:wiremock-spring-boot:3.9.0")

    functionalTestImplementation("org.springframework.boot:spring-boot-starter-test")
    functionalTestImplementation(testFixtures(project(":model")))

}
