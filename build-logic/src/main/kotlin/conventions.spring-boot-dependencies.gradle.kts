plugins {
    id("io.spring.dependency-management")
}

dependencyManagement {
    imports {
        mavenBom(
            "org.springframework.boot:spring-boot-dependencies:${providers.gradleProperty("springBootVersion").get()}"
        )
    }
}