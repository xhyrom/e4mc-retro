import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.gradle.api.plugins.ExtraPropertiesExtension
import org.gradle.kotlin.dsl.named
import xyz.wagyourtail.unimined.api.UniminedExtension
import xyz.wagyourtail.unimined.api.minecraft.task.RemapJarTask
import xyz.wagyourtail.unimined.internal.minecraft.MinecraftProvider
import xyz.wagyourtail.unimined.internal.minecraft.patch.fabric.LegacyFabricMinecraftTransformer
import xyz.wagyourtail.unimined.mapping.Namespace
import xyz.wagyourtail.unimined.mapping.jvms.ext.FieldOrMethodDescriptor
import xyz.wagyourtail.unimined.mapping.jvms.four.three.three.MethodDescriptor
import xyz.wagyourtail.unimined.mapping.jvms.four.three.two.FieldDescriptor
import xyz.wagyourtail.unimined.mapping.jvms.four.two.one.InternalName
import xyz.wagyourtail.unimined.mapping.tree.AbstractMappingTree
import xyz.wagyourtail.unimined.mapping.tree.MemoryMappingTree
import xyz.wagyourtail.unimined.mapping.tree.node._class.member.WildcardNode
import xyz.wagyourtail.unimined.mapping.visitor.ClassVisitor
import xyz.wagyourtail.unimined.mapping.visitor.FieldVisitor
import xyz.wagyourtail.unimined.mapping.visitor.MappingVisitor
import xyz.wagyourtail.unimined.mapping.visitor.MethodVisitor
import xyz.wagyourtail.unimined.mapping.visitor.WildcardVisitor
import xyz.wagyourtail.unimined.mapping.visitor.delegate.Delegator
import xyz.wagyourtail.unimined.mapping.visitor.delegate.delegator
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

plugins {
    id("java")
    id("idea")
    id("me.modmuss50.mod-publish-plugin") version "0.8.4"
    id("xyz.wagyourtail.unimined") version "1.4.2-SNAPSHOT" apply false
    id("com.github.johnrengelman.shadow") version "8.1.1" apply false
}

val baseName: String = property("archives_base_name") as String
val modId: String = property("mod_id") as String
val modVersion: String = property("mod_version") as String

@Suppress("UNCHECKED_CAST")
val e4mcTargets: List<Map<String, Any?>> =
    gradle.extensions.getByType(ExtraPropertiesExtension::class.java)
        .get("e4mcTargets") as List<Map<String, Any?>>

version = modVersion
group = "link.e4mc"

gradle.beforeProject(org.gradle.api.Action<Project> {
    if (this != rootProject) {
        val target = e4mcTargets.firstOrNull {
            ":targets:${it["minecraft"]}-${it["loader"]}" == path
        }
        val isModProject = target != null

        apply(plugin = "java")

        project.version = rootProject.version
        project.group = rootProject.group

        repositories {
            maven("https://libraries.minecraft.net/")
            mavenCentral()
            maven("https://repo.spongepowered.org/maven/")
            maven("https://repo.sleeping.town/")
            maven("https://raw.githubusercontent.com/BleachDev/cursed-mappings/main/")

            if (isModProject && target!!["unimixins"] != null) {
                maven("https://jitpack.io")
            }
        }

        if (isModProject) {
            val minecraft = target!!["minecraft"] as String
            val loader = target["loader"] as String

            apply(plugin = "com.github.johnrengelman.shadow")
            apply(plugin = "xyz.wagyourtail.unimined")

            base {
                archivesName.set("${baseName}_${loader}-${modVersion}+${minecraft}")
            }

            configurations.create("shadowBundle")

            sourceSets.main {
                output.setResourcesDir(sourceSets.main.flatMap { it.java.classesDirectory })
                java.srcDir(rootProject.file("versions/$minecraft/shared/src/main/java"))
                resources.srcDir(rootProject.file("versions/$minecraft/shared/src/main/resources"))

                if ((minecraft == "1.4.7" || minecraft == "1.5.2") && loader == "forge") {
                    // Legacy Forge (1.4.7/1.5.2) cannot bootstrap Mixin; its hooks live in the coremod transformers.
                    java.exclude("link/e4mc/mixin/**")
                }
            }

            tasks.processResources {
                inputs.property("version", modVersion)
                inputs.property("mod_id", modId)

                filesMatching(
                    listOf(
                        "mcmod.info",
                        "quilt.mod.json",
                        "riftmod.json",
                        "fabric.mod.json",
                        "META-INF/mods.toml",
                        "${modId}.*.mixins.json",
                        "${modId}.mixins.json"
                    )
                ) {
                    expand(inputs.properties)
                }
            }

            val unimined = extensions.getByType(UniminedExtension::class.java)
            val mixin = target["mixin"] as Boolean

            unimined.minecraft {
                version(minecraft)

                when (loader) {
                    "forge" -> minecraftForge {
                        loader(target["forge"] as String)
                        if (target["mapping"] == "forgeBuiltinMCP") {
                            // Legacy Forge runs mods with Forge's packaged class names and searge member names.
                            prodNamespace("forgeSearge")
                        }
                        if (mixin) {
                            mixinConfig("${modId}.mixins.json")
                        }
                    }
                    "fabric" -> {
                        val loaderVersion = target["fabricLoader"] as String
                        if (target["legacyFabric"] as Boolean) {
                            legacyFabric {
                                loader(loaderVersion)
                            }
                        } else {
                            fabric {
                                loader(loaderVersion)
                            }
                        }
                    }
                    "ornithe" -> {
                        val loaderVersion = target["fabricLoader"] as String
                        if (target["oslCalamus"] as Boolean) {
                            customPatcher(Ornithe164MinecraftTransformer(project, this as MinecraftProvider)) {
                                loader(loaderVersion)
                            }
                        } else {
                            ornitheFabric {
                                loader(loaderVersion)
                            }
                        }
                    }
                    "quilt" -> quilt {
                        loader(target["quiltLoader"] as String)
                    }
                    "rift" -> rift {}
                    else -> error("Unknown loader $loader for $path")
                }

                mappings {
                    when (target["mapping"] as String) {
                        "forgeBuiltinMCP" -> {
                            forgeBuiltinMCP(target["forge"] as String)
                            if (loader == "forge") {
                                // Unimined exposes Forge's packaged class names in forgeMCP and SRG members in
                                // searge. Legacy Forge needs both, so add a combined namespace for the prod jar.
                                postProcessDependency(
                                    "forgeSearge",
                                    {
                                        forgeBuiltinMCP(target["forge"] as String)
                                        // Unique cache key so the post-process still runs when another target cached
                                        // the shared Forge builtin mapping without the forgeSearge namespace.
                                        val cacheKeyFile = File.createTempFile("e4mc-forgeSeargeBase-", ".mapping")
                                        mapping(cacheKeyFile, "forgeSeargeBase") { skip = true }
                                    },
                                    { addForgeSeargeNamespace(this) },
                                    { provides("forgeSearge", false) }
                                )
                            }
                        }
                        "mcpStable" -> {
                            searge()
                            mcp("stable", target["mcp"] as String)
                        }
                        "mcpSnapshot" -> {
                            searge()
                            mcp("snapshot", target["mcp"] as String)
                        }
                        "mojmap" -> {
                            intermediary()
                            mojmap()
                            devNamespace("mojmap")
                        }
                        else -> error("Unknown mapping ${target["mapping"]} for $path")
                    }
                }

                defaultRemapJar = true
            }

            dependencies {
                "compileOnly"("org.spongepowered:mixin:0.7.11-SNAPSHOT")

                "implementation"("folk.sisby:kaleido-config:0.3.1+1.3.1")
                "shadowBundle"("folk.sisby:kaleido-config:0.3.1+1.3.1")

                "implementation"("org.tinylog:tinylog-api:2.7.0")
                "implementation"("org.tinylog:tinylog-impl:2.7.0")
                "shadowBundle"("org.tinylog:tinylog-api:2.7.0")
                "shadowBundle"("org.tinylog:tinylog-impl:2.7.0")

                "implementation"(project(":libs:neth", configuration = "archives"))
                "shadowBundle"(project(":libs:neth", configuration = "archives"))

                if (target["gson"] as Boolean) {
                    "implementation"("com.google.code.gson:gson:2.2.4")
                    "shadowBundle"("com.google.code.gson:gson:2.2.4")
                }

                if (target["cloudflared"] as Boolean) {
                    "implementation"(project(":libs:cloudflared"))
                    "shadowBundle"(project(":libs:cloudflared"))
                }

                when (loader) {
                    "forge" -> {
                        if (target["legacyForgeDeps"] as Boolean) {
                            val mixinDependency = "org.spongepowered:mixin:0.7.11-SNAPSHOT"
                            val exclusions = listOf("launchwrapper", "guava", "gson", "commons-io")
                            "implementation"("$mixinDependency") {
                                exclusions.forEach { exclude(module = it) }
                            }
                            "shadowBundle"("$mixinDependency") {
                                exclusions.forEach { exclude(module = it) }
                            }
                            "implementation"("org.apache.logging.log4j:log4j-core:2.3.2")
                            "implementation"("org.apache.logging.log4j:log4j-api:2.3.2")
                            "shadowBundle"("org.apache.logging.log4j:log4j-core:2.3.2")
                            "shadowBundle"("org.apache.logging.log4j:log4j-api:2.3.2")
                        }

                        if (target["bundleMixin"] as Boolean) {
                            "implementation"("org.spongepowered:mixin:0.7.11-SNAPSHOT") {
                                isTransitive = false
                            }
                            "shadowBundle"("org.spongepowered:mixin:0.7.11-SNAPSHOT") {
                                isTransitive = false
                            }
                        }

                        val unimixins = target["unimixins"] as String?
                        if (unimixins != null) {
                            "implementation"(unimixins) { isTransitive = false }
                        }
                    }
                    "fabric" -> {
                        val legacyFabricApi = target["legacyFabricApi"] as String?
                        if (target["legacyFabric"] as Boolean && legacyFabricApi != null) {
                            "modImplementation"("net.legacyfabric.legacy-fabric-api:legacy-fabric-api:$legacyFabricApi")
                        }
                        val fabricModuleVersion = target["fabricModuleVersion"] as String?
                        if (fabricModuleVersion != null) {
                            "modImplementation"(
                                unimined.fabricModule("fabric-resource-loader-v0", fabricModuleVersion)
                            )
                        }
                    }
                    "ornithe" -> {
                        val oslVersion = target["oslVersion"] as String?
                        val oslCore = target["oslCore"] as String?
                        val oslLifecycleEvents = target["oslLifecycleEvents"] as String?
                        val oslCoreMod = target["oslCoreMod"] as Boolean

                        if (target["oslCalamus"] as Boolean) {
                            "modImplementation"("net.fabricmc:fabric-loader:${target["fabricLoader"]}")
                        }

                        if (oslVersion != null) {
                            for (module in unimined.osl(minecraft, oslVersion)) {
                                "modImplementation"(module)
                            }
                            if (oslCore != null) {
                                "modImplementation"("net.ornithemc.osl:core:$oslCore")
                            }
                        } else if (oslCore != null || oslLifecycleEvents != null) {
                            if (oslCore != null) {
                                if (oslCoreMod) {
                                    "modImplementation"("net.ornithemc.osl:core:$oslCore")
                                } else {
                                    "implementation"("net.ornithemc.osl:core:$oslCore")
                                }
                            }
                            if (oslLifecycleEvents != null) {
                                "modImplementation"("net.ornithemc.osl:lifecycle-events:$oslLifecycleEvents")
                            }
                        }
                    }
                    "quilt" -> {
                        val fabricModuleVersion = target["fabricModuleVersion"] as String
                        "modImplementation"(
                            unimined.fabricModule("fabric-resource-loader-v0", fabricModuleVersion)
                        )
                    }
                    "rift" -> {}
                    else -> error("Unknown loader $loader for $path")
                }
            }

            tasks.named<ShadowJar>("shadowJar") {
                configurations = listOf(project.configurations.getByName("shadowBundle"))
                archiveFileName = "${base.archivesName.get()}-all.jar"
                doLast {
                    configurations.forEach {
                        println("Copying dependencies into mod: ${it.files}")
                    }
                }

                exclude("META-INF/maven/**")
                exclude("META-INF/versions/**")
                exclude("META-INF/native-image/**")
                exclude("META-INF/io.netty.versions*")
                exclude("META-INF/services/reactor*")

                relocate("org.tinylog", "link.e4mc.shadow.tinylog")
                relocate("com.electronwill.nightconfig", "link.e4mc.shadow.nightconfig")
                relocate("folk.sisby.kaleido", "link.e4mc.shadow.kaleido")

                mergeServiceFiles()

                if (minecraft == "1.6.4" || minecraft == "1.5.2") {
                    doLast {
                        val jarFile = archiveFile.get().asFile
                        if (!jarFile.exists()) return@doLast

                        // Forge 1.6.4 reads mod classes with its ASM 4.1-based transformers before Mixin.
                        // Emit mod classes as Java 7 class files so ASM 4.1 can parse them.
                        val tempFile = File(jarFile.parentFile, "${jarFile.name}.tmp")
                        ZipFile(jarFile).use { input ->
                            ZipOutputStream(FileOutputStream(tempFile)).use { output ->
                                val entries = input.entries()
                                while (entries.hasMoreElements()) {
                                    val entry = entries.nextElement()
                                    var bytes = input.getInputStream(entry).use { it.readBytes() }
                                    if (entry.name.startsWith("link/e4mc/") &&
                                        !entry.name.startsWith("link/e4mc/shadow/") &&
                                        entry.name.endsWith(".class") && bytes.size >= 8
                                    ) {
                                        val major = ((bytes[6].toInt() and 0xFF) shl 8) or
                                            (bytes[7].toInt() and 0xFF)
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
            }

            if (loader == "forge") {
                val forgeCorePlugin = target["forgeCorePlugin"] as String?
                val forgeManifestMixin = target["forgeManifestMixin"] as Boolean

                tasks.withType<Jar>().configureEach {
                    manifest.attributes.run {
                        if (minecraft == "1.4.7" || minecraft == "1.5.2") {
                            this["FMLCorePlugin"] = forgeCorePlugin
                            this["Implementation-Version"] = modVersion
                        } else {
                            this["FMLCorePluginContainsFMLMod"] = "true"
                            if (forgeCorePlugin != null) {
                                this["FMLCorePlugin"] = forgeCorePlugin
                            }
                            if (minecraft == "1.6.4") {
                                this["TweakOrder"] = "-100000"
                            }
                            this["ForceLoadAsMod"] = "true"
                            if (forgeManifestMixin) {
                                this["TweakClass"] = "org.spongepowered.asm.launch.MixinTweaker"
                                this["MixinConfigs"] = "${modId}.mixins.json"
                            }
                        }
                    }
                }
            }

            tasks.named<RemapJarTask>("remapJar") {
                dependsOn(tasks.named("shadowJar"))
                asJar {
                    inputFile.set(tasks.named<ShadowJar>("shadowJar").get().archiveFile)
                    archiveFileName = "${base.archivesName.get()}.jar"
                }
            }

            tasks.build {
                dependsOn(tasks.named("remapJar"))
            }
        }

        tasks.withType<JavaCompile>().configureEach {
            options.encoding = "UTF-8"
        }

        java {
            sourceCompatibility = JavaVersion.VERSION_1_8
            targetCompatibility = JavaVersion.VERSION_1_8

            toolchain.languageVersion.set(JavaLanguageVersion.of(8))
        }
    }
})

publishMods {
    type = STABLE
    changelog = getLatestChangelog()
    version = modVersion

    val curseforgeToken = providers.gradleProperty("curseforge.token")
        .orElse(providers.environmentVariable("CURSEFORGE_TOKEN"))

    val modrinthToken = providers.gradleProperty("modrinth.token")
        .orElse(providers.environmentVariable("MODRINTH_TOKEN"))

    val cfOptions = curseforgeOptions {
        accessToken.set(curseforgeToken)
        projectId.set("1302894")
        clientRequired.set(true)
    }

    val mrOptions = modrinthOptions {
        accessToken.set(modrinthToken)
        projectId.set("L6TtRc14")
    }

    for (target in e4mcTargets) {
        val minecraft = target["minecraft"] as String
        val loader = target["loader"] as String
        val supportedVersions = (target["supportedVersions"] as List<*>).map { it as String }
        val safeMinecraft = minecraft.replace('.', '_')
        val targetPath = ":targets:$minecraft-$loader"
        val legacyFabric = target["legacyFabric"] as Boolean

        val loaderLabel = when (loader) {
            "forge" -> "Forge"
            "fabric" -> "Fabric"
            "ornithe" -> "Ornithe"
            "quilt" -> "Quilt"
            "rift" -> "Rift"
            else -> error("Unknown loader $loader for $targetPath")
        }

        val remapJarProvider = rootProject.provider {
            val proj = rootProject.project(targetPath)
            proj.tasks.named<RemapJarTask>("remapJar").get().asJar.archiveFile.get()
        }

        val displaySuffix = if ((minecraft == "1.4.7" || minecraft == "1.5.2") && loader == "forge") " (coremods folder)" else ""

        modrinth("modrinth${loaderLabel}_${safeMinecraft}") {
            from(mrOptions)

            file.set(remapJarProvider)
            version.set("${modVersion}+${minecraft}")
            displayName = "e4mc Retro $loaderLabel ${modVersion}+${minecraft}$displaySuffix"
            minecraftVersions.set(supportedVersions)

            when (loader) {
                "forge" -> {
                    modLoaders.add("forge")
                    when (minecraft) {
                        "1.7.10", "1.8.9" -> requires("unimixins")
                        "1.13.2" -> requires("modernmixins")
                        "1.14.4", "1.15.2", "1.16.5" -> requires("mixinbootstrap")
                    }
                }
                "fabric" -> {
                    if (legacyFabric) {
                        if (minecraft == "1.5.2" || minecraft == "1.6.4") {
                            modLoaders.add("legacy-fabric")
                        } else {
                            modLoaders.add("fabric")
                            modLoaders.add("legacy-fabric")
                        }
                        if (target["legacyFabricApi"] != null) {
                            requires {
                                slug = "legacy-fabric-api"
                            }
                        }
                    } else {
                        modLoaders.add("fabric")
                        requires {
                            slug = "fabric-api"
                        }
                    }
                }
                "ornithe" -> {
                    modLoaders.add("ornithe")
                    if (target["oslVersion"] != null ||
                        target["oslCore"] != null ||
                        target["oslLifecycleEvents"] != null
                    ) {
                        requires {
                            slug = "osl"
                        }
                    }
                }
                "quilt" -> {
                    modLoaders.add("quilt")
                    requires {
                        slug = "fabric-api"
                    }
                }
                "rift" -> modLoaders.add("rift")
            }
        }

        val publishCurseForge = when (loader) {
            "forge" -> true
            "fabric", "quilt" -> minecraft == "1.14.4" || minecraft == "1.15.2" || minecraft == "1.16.5"
            "rift" -> minecraft == "1.13.2"
            else -> false
        }

        if (publishCurseForge) {
            curseforge("curseforge${loaderLabel}_${safeMinecraft}") {
                from(cfOptions)

                file.set(remapJarProvider)
                version.set("${modVersion}+${minecraft}")
                displayName = "e4mc Retro $loaderLabel ${modVersion}+${minecraft}$displaySuffix"
                val curseforgeVersions = if (minecraft == "1.7.10") {
                    supportedVersions.filter { it != "1.7.1" }
                } else {
                    supportedVersions
                }
                minecraftVersions.addAll(curseforgeVersions)

                when (loader) {
                    "forge" -> {
                        modLoaders.add("forge")
                        when (minecraft) {
                            "1.7.10", "1.8.9" -> requires("unimixins")
                            "1.14.4", "1.15.2", "1.16.5" -> requires("mixinbootstrap")
                        }
                    }
                    "fabric" -> {
                        modLoaders.add("fabric")
                        requires("fabric-api")
                    }
                    "quilt" -> {
                        modLoaders.add("quilt")
                        requires("fabric-api")
                    }
                    "rift" -> modLoaders.add("rift")
                }
            }
        }
    }
}

fun getLatestChangelog(): String {
    val lines = rootProject.rootDir.resolve("CHANGELOG.md").readLines()
    val changelogLines = mutableListOf<String>()
    var inSegment = false

    for (line in lines) {
        if (line.startsWith("## ")) {
            if (inSegment) break  // next segment started, stop reading
            inSegment = true
        }
        if (inSegment) {
            changelogLines += line
        }
    }

    return changelogLines.joinToString("\n").trim()
}

tasks.register("viewLatestChangelog") {
    group = "documentation"
    description = "Print the topmost single version section from the full CHANGELOG.md file."

    doLast {
        println(getLatestChangelog())
    }
}

open class Ornithe164MinecraftTransformer(
    project: Project,
    provider: MinecraftProvider
) : LegacyFabricMinecraftTransformer(project, provider) {
    override fun addIntermediaryMappings() {
        provider.mappings {
            calamus()
        }
    }

    override val defaultProdNamespace: String
        get() = "calamus"
}

private fun addForgeSeargeNamespace(tree: MemoryMappingTree) {
    val searge = Namespace("searge")
    val forgeMcp = Namespace("forgeMCP")
    val forgeSearge = Namespace("forgeSearge")
    tree.visitHeader(forgeSearge.name)

    val delegator = object : Delegator() {
        override fun visitClass(
            delegate: MappingVisitor,
            names: Map<Namespace, InternalName>
        ): ClassVisitor? {
            val mapped = HashMap(names)
            names[forgeMcp]?.let { mapped[forgeSearge] = it }
            return super.visitClass(delegate, mapped)
        }

        override fun visitField(
            delegate: ClassVisitor,
            names: Map<Namespace, Pair<String, FieldDescriptor?>>
        ): FieldVisitor? {
            val mapped = HashMap(names)
            val name = names[searge]?.first
            if (name != null) {
                mapped[forgeSearge] = Pair(name, names[forgeMcp]?.second)
            }
            return super.visitField(delegate, mapped)
        }

        override fun visitMethod(
            delegate: ClassVisitor,
            names: Map<Namespace, Pair<String, MethodDescriptor?>>
        ): MethodVisitor? {
            val mapped = HashMap(names)
            val name = names[searge]?.first
            if (name != null) {
                mapped[forgeSearge] = Pair(name, names[forgeMcp]?.second)
            }
            return super.visitMethod(delegate, mapped)
        }

        override fun visitWildcard(
            delegate: ClassVisitor,
            type: WildcardNode.WildcardType,
            descs: Map<Namespace, FieldOrMethodDescriptor>
        ): WildcardVisitor? {
            val mapped = HashMap(descs)
            descs[forgeMcp]?.let { mapped[forgeSearge] = it }
            return super.visitWildcard(delegate, type, mapped)
        }
    }

    tree.accept(tree.delegator(delegator), sort = false)
}
