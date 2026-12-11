plugins {
    kotlin("jvm") version "2.5.0"
    id("org.jetbrains.dokka") version "2.3.1"
    java
    application
}

group = "zip.sadan"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation(kotlin("reflect"))
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.1")
    implementation("tools.aqua:z3-turnkey:4.13.0")
}

tasks.test {
    useJUnitPlatform()
    maxHeapSize = "8g"
    testLogging {
        events("passed", "failed", "skipped")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}
kotlin {
    jvmToolchain(21)
    compilerOptions {
        freeCompilerArgs.add("-Xfull-value-classes")
        freeCompilerArgs.add("-Xcollection-literals")
    }
}

application {
    if (System.getProperty("DEBUG") != null) mainClass.set("zip.sadan.DebugKt") else mainClass.set("zip.sadan.MainKt")
}

tasks.withType<JavaExec> {
    if (name == "run") {
        systemProperty("YEAR", System.getProperty("YEAR"))
        systemProperty("DAY", System.getProperty("DAY"))
        jvmArgs("-Xmx16g", "-Xss8m", "-XX:+HeapDumpOnOutOfMemoryError", "-Dfile.encoding=UTF-8")
    }
}