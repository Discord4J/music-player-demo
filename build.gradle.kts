plugins {
    java
    id("org.springframework.boot") version "3.5.6"
    id("io.spring.dependency-management") version "1.1.7"
    id("com.gradleup.shadow") version "9.2.2"
}

group = "com.discord4j.example"
version = "1.0.0-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenLocal()
    mavenCentral()
    maven("https://jitpack.io")
}

dependencies {
    implementation("com.discord4j:discord4j-core:3.3.1")
    implementation("com.discord4j:discord4j-voice:3.3.1")

    implementation("dev.arbjerg:lavaplayer:2.2.6")

    implementation("moe.kyokobot.libdave:natives-win-x86-64:0.1.3")

    implementation("org.springframework.boot:spring-boot-starter")
}
