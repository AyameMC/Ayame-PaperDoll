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

plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "26.4-fabric"

stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)
    properties {
        tags(version, loader)
    }
    constants {
        match(loader, "fabric", "neoforge")
    }
    replacements.string(current.parsed < "1.21.11") {
        replace("net.minecraft.resources.Identifier", "net.minecraft.resources.ResourceLocation")
        replace("Lnet/minecraft/resources/Identifier;", "Lnet/minecraft/resources/ResourceLocation;")
        replace("Identifier", "ResourceLocation")
    }
}

stonecutter tasks {
    order("publishMods")
}

tasks.register("chiseledBuild") {
    group = "stonecutter"
    dependsOn(subprojects.map { "${it.path}:build" })
}
