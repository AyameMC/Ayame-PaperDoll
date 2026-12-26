/*
 *     Highly configurable PaperDoll mod. Forked from Extra Player Renderer.
 *     Copyright (C) 2024-2025  LucunJi(Original author), HappyRespawnanchor
 *
 *     This file is part of Ayame PaperDoll.
 *
 *     Ayame PaperDoll is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU Lesser General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     Ayame PaperDoll is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU Lesser General Public License for more details.
 *
 *     You should have received a copy of the GNU Lesser General Public License
 *     along with Ayame PaperDoll.  If not, see <https://www.gnu.org/licenses/>.
 */

import java.net.URI

plugins {
    id("dev.kikugie.loom-back-compat")
    id("maven-publish")
}

val mcVersion = stonecutter.current.version
val is26Plus = stonecutter.eval(mcVersion, ">=26.1")
val requiredJava = if (is26Plus) JavaVersion.VERSION_25 else JavaVersion.VERSION_21
val accessFile = rootProject.file("access/${stonecutter.properties["access_file"]}.accesswidener")
val devMcpRequested = providers.gradleProperty("devMcp").map(String::toBoolean).getOrElse(false)
val devMcpEnabled = devMcpRequested && (
    providers.gradleProperty("devMcpTarget").orNull == project.name ||
    gradle.startParameter.taskNames.any {
        it.contains("runClient") && (it == "runClient" || it.contains(":${project.name}:") || it.startsWith("${project.name}:"))
    }
)
val devMcpVersion = providers.gradleProperty("devMcpVersion").getOrElse("v0.4.40")

fun resolveDevMcpJar(loader: String): File? {
    if (!devMcpEnabled) return null
    val fileName = "minecraft-mcp-$mcVersion-$loader-$devMcpVersion.jar"
    val cacheDir = rootProject.file(".gradle/dev-mcp/$devMcpVersion")
    val jarFile = File(cacheDir, fileName)
    if (jarFile.exists() && jarFile.length() > 0L) return jarFile
    val url = "https://github.com/langyo/minecraft-mod-mcp/releases/download/$devMcpVersion/$fileName"
    return try {
        cacheDir.mkdirs()
        URI(url).toURL().openStream().use { input ->
            jarFile.outputStream().use { output -> input.copyTo(output) }
        }
        logger.lifecycle("[devMcp] Cached $fileName")
        jarFile
    } catch (e: Exception) {
        jarFile.delete()
        logger.warn("[devMcp] No JAR available for $mcVersion-$loader at $url (${e.message})")
        null
    }
}

group = rootProject.property("mod_maven_group").toString()
version = "${rootProject.property("mod_version")}+$mcVersion"

base {
    archivesName.set("${rootProject.property("mod_archives_name")}-fabric")
}

repositories {
    maven("https://maven.terraformersmc.com/") { name = "Terraformers" }
    mavenCentral()
}

loom {
    accessWidenerPath.set(accessFile)
    if (devMcpEnabled) {
        runs {
            named("client") {
                vmArg("-Dmcp.remote_control=true")
            }
        }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    loomx.applyMojangMappings()

    modImplementation("net.fabricmc:fabric-loader:${stonecutter.properties["fabric_loader_version"]}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${stonecutter.properties["fabric_api_version"]}")
    modImplementation("com.terraformersmc:modmenu:${stonecutter.properties["modmenu_version"]}")

    resolveDevMcpJar("fabric")?.let { mcpJar ->
        val configName = if (is26Plus) "localRuntime" else "modLocalRuntime"
        add(configName, files(mcpJar))
    }
}

java {
    sourceCompatibility = requiredJava
    targetCompatibility = requiredJava
    withSourcesJar()
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(requiredJava.majorVersion))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(requiredJava.majorVersion.toInt())
}

val clientMixins = buildList {
    when {
        stonecutter.eval(mcVersion, ">=1.21.8") -> {
        }
        stonecutter.eval(mcVersion, ">=1.21.4") -> {
            add("patch.AbstractBoatRendererMixin")
            add("patch.LivingEntityRendererMixin")
        }
        else -> {
            add("patch.LivingEntityRendererMixin")
        }
    }
    add("retexture.AbstractButtonMixin")
    if (stonecutter.eval(mcVersion, ">=1.21.4")) {
        add("retexture.AbstractScrollAreaMixin")
    } else {
        add("retexture.AbstractSelectionListMixin")
    }
    add("retexture.AbstractSliderButtonMixin")
    add("retexture.EditBoxMixin")
}

tasks.named<ProcessResources>("processResources") {
    exclude("META-INF/neoforge.mods.toml")
    exclude("icon.png")

    from(accessFile) {
        rename { "ayame-paperdoll.accesswidener" }
    }

    val modDescriptionJson = rootProject.property("mod_description").toString().replace("\n", "\\n")
    val clientMixinsJson = clientMixins.joinToString(",\n    ") { "\"$it\"" }
    val placeholders = mapOf(
        "mod_license" to rootProject.property("mod_license").toString(),
        "mod_version" to project.version.toString(),
        "mod_id" to rootProject.property("mod_id").toString(),
        "mod_name" to rootProject.property("mod_name").toString(),
        "mod_homepage_url" to rootProject.property("mod_homepage_url").toString(),
        "mod_description" to modDescriptionJson,
        "mod_mixin_config" to rootProject.property("mod_mixin_config").toString(),
        "mod_issues_url" to rootProject.property("mod_issues_url").toString(),
        "mod_fabric_sources_url" to rootProject.property("mod_fabric_sources_url").toString(),
        "fabric_loader_version" to stonecutter.properties["fabric_loader_version"],
        "fabric_api_version" to stonecutter.properties["fabric_api_version"],
        "fabric_minecraft_version_range" to stonecutter.properties["fabric_minecraft_version_range"],
        "modmenu_version" to stonecutter.properties["modmenu_version"],
        "java_compatibility_level" to "JAVA_${requiredJava.majorVersion}",
        "client_mixins" to clientMixinsJson,
    )

    inputs.properties(placeholders)
    inputs.file(accessFile)

    filesMatching(listOf("fabric.mod.json", "ayame-paperdoll.mixins.json")) {
        expand(placeholders)
    }
}

tasks.withType<Jar>().configureEach {
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
    from(rootProject.file("COPYING"))
    from(rootProject.file("COPYING.LESSER"))
    from(rootProject.file("licenses")) {
        into("licenses")
    }
}

val collectJars = tasks.register<Copy>("collectJars") {
    from(loomx.modJar, loomx.modSourcesJar)
    into(rootProject.layout.buildDirectory.dir("libs"))
}

tasks.named("assemble") {
    dependsOn(collectJars)
}
