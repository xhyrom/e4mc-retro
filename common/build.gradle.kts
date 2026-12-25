import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

plugins {
    idea
    java
    id("java-library")
    id("xyz.wagyourtail.unimined")
    id("com.github.johnrengelman.shadow")
}

val minecraftVersion: String = property("minecraft_version") as String
val forgeVersion: String = property("forge_version") as String

val shadowBundle: Configuration by configurations.creating
val noRemap: Configuration by configurations.creating

unimined.minecraft {
    version(minecraftVersion)

    mappings {
        forgeBuiltinMCP(forgeVersion)
    }

    defaultRemapJar = false
}

dependencies {
    api("folk.sisby:kaleido-config:0.3.1+1.3.1")
    shadowBundle("folk.sisby:kaleido-config:0.3.1+1.3.1")

    api("org.tinylog:tinylog-api:2.7.0")
    api("org.tinylog:tinylog-impl:2.7.0")
    shadowBundle("org.tinylog:tinylog-api:2.7.0")
    shadowBundle("org.tinylog:tinylog-impl:2.7.0")

    api("com.google.code.gson:gson:2.2.4")
    shadowBundle("com.google.code.gson:gson:2.2.4")

    implementation(project(":neth", configuration = "archives"))
    shadowBundle(project(":neth", configuration = "archives"))

    implementation(project(":cloudflared"))
    shadowBundle(project(":cloudflared"))

    compileOnly("org.spongepowered:mixin:0.7.11-SNAPSHOT")
}

tasks.shadowJar {
    configurations = listOf(shadowBundle)
    archiveClassifier = "no-remap"
    archiveFileName = "${base.archivesName.get()}-${archiveClassifier.get()}.jar"

    doLast {
        val jarFile = archiveFile.get().asFile
        if (!jarFile.exists()) return@doLast

        // Forge 1.6.4 reads mixin classes with its ASM 4.1-based transformers before Mixin.
        // Emit mixin classes as Java 7 class files (no Java 8 bytecode features are used there).
        val tempFile = File(jarFile.parentFile, "${jarFile.name}.tmp")
        ZipFile(jarFile).use { input ->
            ZipOutputStream(FileOutputStream(tempFile)).use { output ->
                val entries = input.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    var bytes = input.getInputStream(entry).use { it.readBytes() }
                    if (entry.name.startsWith("link/e4mc/mixin/") && entry.name.endsWith(".class") && bytes.size >= 8) {
                        val major = ((bytes[6].toInt() and 0xFF) shl 8) or (bytes[7].toInt() and 0xFF)
                        if (major > 51) {
                            bytes[6] = 0
                            bytes[7] = 51
                        }
                    }
                    val newEntry = ZipEntry(entry.name)
                    newEntry.time = entry.time
                    output.putNextEntry(newEntry)
                    output.write(bytes)
                    output.closeEntry()
                }
            }
        }
        Files.move(
            tempFile.toPath(),
            jarFile.toPath(),
            StandardCopyOption.REPLACE_EXISTING
        )
    }
}

artifacts {
    add(noRemap.name, tasks.shadowJar)
}