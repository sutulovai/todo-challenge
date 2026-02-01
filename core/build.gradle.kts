plugins {
    id("conventions.spring-boot")
    id("conventions.functional-tests")
    id("conventions.test-fixtures")

    id("nu.studer.jooq") version "9.0"
}

dependencies {
    implementation(project(":model"))

    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-jooq")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    implementation("org.zalando:logbook-spring-boot-starter:3.9.0")

    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.5.0")

    implementation("io.micrometer:micrometer-registry-prometheus")

    implementation("net.javacrumbs.shedlock:shedlock-spring:5.13.0")
    implementation("net.javacrumbs.shedlock:shedlock-provider-jdbc-template:5.13.0")

    runtimeOnly("com.h2database:h2")
    implementation("org.flywaydb:flyway-core")

    jooqGenerator("org.jooq:jooq-meta")
    jooqGenerator("org.jooq:jooq-codegen")
    jooqGenerator("org.jooq:jooq-meta-extensions:3.19.14")

    testImplementation(testFixtures(project(":model")))

    functionalTestImplementation(testFixtures(project(":model")))
}

jooq {
    version.set("3.19.14")

    configurations {
        create("main") {
            jooqConfiguration.apply {

                logging = org.jooq.meta.jaxb.Logging.WARN

                generator.apply {
                    name = "org.jooq.codegen.DefaultGenerator"

                    database.apply {
                        name = "org.jooq.meta.extensions.ddl.DDLDatabase"

                        inputSchema = "PUBLIC"

                        properties.addAll(
                            listOf(
                                org.jooq.meta.jaxb.Property().apply {
                                    key = "scripts"
                                    value = "src/main/resources/db/migration/*.sql"
                                },
                                org.jooq.meta.jaxb.Property().apply {
                                    key = "sort"
                                    value = "semantic"
                                }
                            )
                        )
                    }

                    target.apply {
                        packageName = "com.sutulovai.challenges.todo.jooq"
                        directory = "${buildDir}/generated-src/jooq/main"
                    }

                    generate.apply {
                        isRecords = true
                        isFluentSetters = true
                        isImmutablePojos = true
                    }
                }
            }
        }
    }
}

sourceSets {
    main {
        java {
            srcDir("${buildDir}/generated-src/jooq/main")
        }
    }
    test {
        compileClasspath += sourceSets.main.get().output
        runtimeClasspath += sourceSets.main.get().output
    }
}

tasks.named("compileJava") {
    dependsOn("generateJooq")
}