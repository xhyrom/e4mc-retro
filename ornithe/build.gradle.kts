import org.gradle.kotlin.dsl.named
import xyz.wagyourtail.unimined.api.minecraft.task.RemapJarTask

plugins {
    idea
    id("xyz.wagyourtail.unimined")
    id("com.github.johnrengelman.shadow")
}

val minecraftVersion: String = property("minecraft_version") as String
val mcpVersion: String = property("mcp_version") as String
val loaderVersion: String = property("fabric_loader_version") as String
val oslCoreVersion: String = property("ornithe_osl_core_version") as String
val oslLifecycleEventsVersion: String = property("ornithe_osl_lifecycle_events_version") as String

val shadowBundle: Configuration by configurations.creating

unimined.minecraft {
    version(minecraftVersion)

    ornitheFabric {
        loader(loaderVersion)
    }

    mappings {
        searge()
        mcp("stable", mcpVersion)
    }

    defaultRemapJar = true
}

dependencies {
    // Declared explicitly instead of unimined.osl(...): Ornithe meta returns [] for
    // MC-version-independent core under the per-version gen1 endpoint, and
    // lifecycle-events' POM does not declare core as a dependency.
    implementation("net.ornithemc.osl:core:${oslCoreVersion}")
    "modImplementation"("net.ornithemc.osl:lifecycle-events:${oslLifecycleEventsVersion}")

    implementation(project(":common", configuration = "noRemap"))
    shadowBundle(project(":common", configuration = "noRemap"))
}

tasks.named<RemapJarTask>("remapJar") {
    dependsOn(tasks.shadowJar)
    asJar {
        inputFile.set(tasks.shadowJar.get().archiveFile)
        archiveFileName = "${base.archivesName.get()}.jar"
    }
}

tasks.build {
    dependsOn(tasks.named("remapJar"))
}