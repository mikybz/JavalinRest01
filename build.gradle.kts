import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version "2.0.21"
    kotlin("plugin.serialization") version "2.0.21"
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
    implementation("io.javalin:javalin:6.7.0")
    
    // JSON serialization
    implementation("com.fasterxml.jackson.core:jackson-databind:2.17.2")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.17.2")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.17.2")
    
    // Logging
    implementation("org.slf4j:slf4j-simple:2.0.16")
    
    // Testing
    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.2")
    testImplementation("io.javalin:javalin-testtools:6.7.0")
    testImplementation("io.rest-assured:rest-assured:5.5.0")
    testImplementation("io.rest-assured:kotlin-extensions:5.5.0")
    testImplementation("org.assertj:assertj-core:3.26.3")
}

tasks.withType<KotlinCompile> {
    kotlinOptions {
        jvmTarget = "21"
    }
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

// Jib configuration for Docker image (builds without shadow JAR)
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

tasks.create<Zip>("distribution") {
    dependsOn("build")
    archiveFileName.set("javalinrest-dist.zip")
    destinationDirectory.set(file("$buildDir/dist"))

    from("build/libs") {
        include("*.jar")
    }
    from(configurations.runtimeClasspath) {
        into("lib")
    }
    from("src/main/resources") {
        into("resources")
    }
}

distributions {
    main {
        contents {
            from("build/classes/kotlin/main")
            from("build/resources/main")
            from(configurations.runtimeClasspath)
        }
    }
}