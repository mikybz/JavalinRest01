import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version "2.0.21"
    kotlin("plugin.serialization") version "2.0.21"
    id("com.github.johnrengelman.shadow") version "8.1.1"
    id("com.google.cloud.tools.jib") version "3.4.3"
    application
}

group = "com.example"
version = "1.0.0"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

dependencies {
    // Javalin - lightweight web framework
    implementation("io.javalin:javalin:6.3.0")
    
    // JSON serialization
    implementation("com.fasterxml.jackson.core:jackson-databind:2.17.2")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.17.2")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.17.2")
    
    // Logging
    implementation("org.slf4j:slf4j-simple:2.0.16")
    
    // Testing
    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.2")
    testImplementation("io.rest-assured:rest-assured:5.5.0")
    testImplementation("io.rest-assured:kotlin-extensions:5.5.0")
    testImplementation("org.assertj:assertj-core:3.26.3")
}

tasks.withType<KotlinCompile> {
    kotlinOptions {
        jvmTarget = "21"
    }
}

tasks.withType<JavaCompile> {
    sourceCompatibility = "21"
    targetCompatibility = "21"
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("com.example.javalinrest.ApplicationKt")
}

tasks.withType<ShadowJar> {
    archiveBaseName.set("javalinrest")
    archiveClassifier.set("")
    archiveVersion.set("")
    manifest {
        attributes["Main-Class"] = "com.example.javalinrest.ApplicationKt"
    }
    minimize {
        exclude(dependency("org.slf4j:.*"))
        exclude(dependency("com.fasterxml.jackson.*:.*"))
    }
}

// Jib configuration for Docker image
jib {
    from {
        image = "eclipse-temurin:21-jre-alpine"
    }
    to {
        image = "javalinrest"
        tags = setOf("latest", version.toString())
    }
    container {
        jvmFlags = listOf(
            "-XX:+UseContainerSupport",
            "-XX:MaxRAMPercentage=75.0",
            "-XX:InitialRAMPercentage=50.0",
            "-XX:+UseG1GC",
            "-XX:+ExitOnOutOfMemoryError"
        )
        ports = listOf("8080")
        mainClass = "com.example.javalinrest.ApplicationKt"
        creationTime.set("USE_CURRENT_TIMESTAMP")
    }
}

tasks.register("buildDockerImage") {
    dependsOn("jibDockerBuild")
    doLast {
        println("Docker image built: javalinrest:latest")
        println("Run with: docker run -p 8080:8080 javalinrest:latest")
    }
}

// Task to print Java version for debugging
tasks.register("javaVersion") {
    doLast {
        println("Gradle is using Java: ${System.getProperty("java.version")}")
        println("Java home: ${System.getProperty("java.home")}")
    }
}