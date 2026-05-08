plugins {
    kotlin("jvm") version "2.0.0"
    application
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "com.gf"
version = "1.0-SNAPSHOT"

// Ép cả Java và Kotlin dùng chung Toolchain 21
kotlin {
    jvmToolchain(21)
    sourceSets {
        main {
            kotlin.srcDirs("src/main/kotlin")
        }
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.joml:joml:1.10.5")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("org.java-websocket:Java-WebSocket:1.5.4")
    implementation(platform("org.lwjgl:lwjgl-bom:3.3.3"))
    implementation("org.lwjgl", "lwjgl")
    implementation("org.lwjgl", "lwjgl-opengl")
    implementation("org.lwjgl", "lwjgl-glfw")
    implementation("org.lwjgl", "lwjgl-stb")
    
    val platforms = listOf("windows") 
    platforms.forEach {
        runtimeOnly("org.lwjgl", "lwjgl", classifier = "natives-$it")
        runtimeOnly("org.lwjgl", "lwjgl-opengl", classifier = "natives-$it")
        runtimeOnly("org.lwjgl", "lwjgl-glfw", classifier = "natives-$it")
        runtimeOnly("org.lwjgl", "lwjgl-stb", classifier = "natives-$it")
    }
}

application {
    mainClass.set("com.gf.engine.MainKt")
    // JVM flags tối ưu cho game (từ system requirements analysis)
    applicationDefaultJvmArgs = listOf(
        "-Xms512m",                    // Initial heap 512MB
        "-Xmx2g",                      // Max heap 2GB
        "-XX:+UseG1GC",                // G1 GC tốt cho game loop
        "-XX:MaxGCPauseMillis=20",     // GC pause < 20ms (1 frame @ 50fps)
        "-Djava.awt.headless=true"
    )
}

tasks.withType<ProcessResources> {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.withType<Jar> {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    isZip64 = true
}

tasks.withType<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar> {
    archiveFileName.set("GrassFeeling.jar")
    manifest {
        attributes["Main-Class"] = "com.gf.engine.MainKt"
    }
}

// Custom task to package as EXE using jpackage
tasks.register("packageExe") {
    dependsOn("shadowJar")
    doLast {
        val jarFile = tasks.named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar").get().archiveFile.get().asFile
        val outputDir = layout.buildDirectory.dir("jpackage").get().asFile
        outputDir.mkdirs()

        exec {
            commandLine(
                "jpackage",
                "--input", jarFile.parent,
                "--main-jar", jarFile.name,
                "--main-class", "com.gf.engine.MainKt",
                "--type", "app-image",
                "--name", "GrassFeeling",
                "--dest", outputDir.absolutePath,
                "--vendor", "GFEngine"
            )
        }
        println("EXE da duoc tao tai: ${outputDir.absolutePath}")
    }
}
