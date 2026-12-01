plugins {
    kotlin("jvm") version "2.1.20"
    java
    application
    id("io.kotest").version("6.2.7")
}

group = "zip.sadan"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation("io.kotest:kotest-runner-junit5:6.2.7")
    implementation(kotlin("reflect"))
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.1")
}

tasks.withType<Test> {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
}

application {
    if (System.getProperty("DEBUG") != null) mainClass.set("zip.sadan.DebugKt") else mainClass.set("zip.sadan.MainKt")
}

tasks.withType<JavaExec> {
    if(name == "run") {
        systemProperty("YEAR", System.getProperty("YEAR"))
        systemProperty("DAY", System.getProperty("DAY"))
    }
}