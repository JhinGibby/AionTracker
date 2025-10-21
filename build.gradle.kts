plugins {
    java
    id("org.springframework.boot") version "3.5.5"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.openjfx.javafxplugin") version "0.1.0"
    application // Use the standard application plugin
}

group = "sv"
version = "0.0.1-SNAPSHOT"
description = "aiontracker"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

// Define the main class for the application and add all necessary JVM arguments
application {
    mainClass = "sv.aiontracker.AiontrackerApplication"
    applicationDefaultJvmArgs = listOf(
        "--add-opens=java.base/java.lang=ALL-UNNAMED",
        "--add-opens=java.base/java.lang.reflect=ALL-UNNAMED",
        "--add-opens=java.base/java.io=ALL-UNNAMED",
        "--add-opens=java.base/java.util=ALL-UNNAMED",
        "--add-reads=sv.aiontracker=ALL-UNNAMED"
    )
}

javafx {
    version = "21"
    modules = listOf("javafx.controls", "javafx.fxml")
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.controlsfx:controlsfx:11.2.0")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    // Removed thymeleaf and web starters as they are not needed for a desktop app
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.kafka:spring-kafka")
    // Flyway for database migrations (SQLite is supported in Flyway 10+)
    implementation("org.flywaydb:flyway-core")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-web")

    compileOnly("org.projectlombok:lombok")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    annotationProcessor("org.projectlombok:lombok")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("org.xerial:sqlite-jdbc")
    implementation("org.hibernate.orm:hibernate-community-dialects")
    implementation("commons-io:commons-io:2.16.1")
}

tasks.withType<Test> {
    useJUnitPlatform()
}


// Convenience alias: runUi -> run
tasks.register("runUi") {
    dependsOn("run")
}
