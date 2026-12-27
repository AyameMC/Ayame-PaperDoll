<p align="center">
  <img src="docs/assets/banner.png" alt="Ayame PaperDoll" width="100%">
</p>

<p align="center">
  <b>English</b> | <a href="README_zh.md">简体中文</a>
</p>

<p align="center">
  <a href="https://modrinth.com/mod/ayame-paperdoll"><img alt="Modrinth" src="https://img.shields.io/modrinth/dt/ayame-paperdoll?logo=modrinth&label=Modrinth&color=00AF5C"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/ayame-paperdoll"><img alt="CurseForge" src="https://img.shields.io/curseforge/dt/1133652?logo=curseforge&label=CurseForge&color=F16436"></a>
  <a href="https://www.mcmod.cn/class/17015.html"><img alt="MCMod" src="https://img.shields.io/badge/MCMod-17015-blue"></a>
  <a href="COPYING.LESSER"><img alt="License" src="https://img.shields.io/badge/License-LGPL--3.0--or--later-lightgrey"></a>
</p>

A customizable, client-side **Bedrock-style Paper Doll HUD** — and an **in-game VTuber / streamer facecam** — for **Fabric** and **NeoForge**, with an in-game visual editor, smooth rotation lock, armor hiding, **19 built-in languages**, and **zero extra library dependencies**.

<p align="center">
  <img src="docs/assets/editor_demo.webp" alt="Visual Editor Demo" width="100%">
</p>

## Features

- **In-Game Visual Editor** — Drag to move, grab corners or scroll to resize, right-click to rotate, press `R` to reset.
- **Smooth Rotation Lock** — Tracks turns naturally and glides back to center (plus Lock & Unlock modes with independent pitch/yaw limits).
- **Live Preview & Streamer / VTuber Ready** — Searchable split-pane settings with corner & bottom facecam presets, **Armor Display** toggle (*Show All / Hide Helmet / Hide All* on the paper doll only so your face/skin stays visible), custom lighting angles, and smooth pairing with animation packs like *Fresh Moves* & *EMF*.
- **Smart Visibility & Smooth Transitions** — Optional smooth fade/slide show-hide animations, Bedrock-style action-only or idle auto-hide, spectator following, and auto-hide in third person or on F3/GUIs.
- **Lightweight, Multilingual & Open Source** — Client-side only, **no extra library mods** (NeoForge: none · Fabric: Fabric API only), **19 languages built in**, **LGPL-3.0-or-later**.

<p align="center">
  <img src="docs/assets/editor_controls.png" alt="Visual Editor Controls" width="100%">
</p>

Press **`F8`** to toggle the HUD, or open settings via **Mod Menu / Mods list** (or bind a key in Controls).

## Screenshots & Demos

### Armor Hiding, Smooth Fade & Third-Person Auto-Hide

<p align="center">
  <img src="docs/assets/features_demo.webp" alt="Armor Display, Smooth Show/Hide Animation & Third-Person Auto-Hide" width="100%">
</p>

### Default In-Game HUD (with Mounts)

<p align="center">
  <img src="docs/assets/hud_default.webp" alt="Default PaperDoll HUD with Mount" width="100%">
</p>

### Split-Pane Live Config Screen

<p align="center">
  <img src="docs/assets/config_en.webp" alt="Split-Pane Config Screen" width="100%">
</p>

### Streamer / VTuber Corner Facecam

<p align="center">
  <img src="docs/assets/vtuber_facecam.webp" alt="Streamer / VTuber Facecam Preset" width="100%">
</p>

<details>
<summary><b>Modpack Compatibility & Requirements</b></summary>

- **Environment:** Client-side only (no server installation needed).
- **Dependencies:** NeoForge: none · Fabric: [Fabric API](https://modrinth.com/mod/fabric-api) ([Mod Menu](https://modrinth.com/mod/modmenu) optional).
- **Create:** Contraptions & seats are excluded by default via the configurable wildcard Vehicle Blacklist.
- **ImmediatelyFast:** Works cleanly (including Mirrored mode).
- **Tweakeroo:** Hides your own nametag during Freecam.
- **Entity Model Features (EMF):** Use EMF `3.3.13+` (`1.21.1`) or `3.3.10+` (`1.21.2+`) with animation packs like *Fresh Moves* and *Fresh Animations*.

</details>

## Credits & License

- Forked from [Extra Player Renderer](https://modrinth.com/mod/extraplayerrenderer) by **LucunJi** (LGPL-3.0).
- Incorporates UI, idle-hide, and rendering improvements from [Kartoneks-PaperDoll](https://github.com/Kart-Modding/Kartoneks-PaperDoll) by **Kartonek** (`Kartonekk`, LGPL-3.0).
- Multi-version ports and rendering fixes contributed by **LightgraycaAT**.
- Licensed under **LGPL-3.0-or-later** ([COPYING.LESSER](COPYING.LESSER), [COPYING](COPYING)).

## AI Disclosure

The original upstream project (**Extra Player Renderer** by LucunJi) does not contain AI-generated content. In **Ayame PaperDoll** (including UI/rendering improvements incorporated from **Kartoneks-PaperDoll**), generative AI has been used to assist with recent feature and UI implementations, additional non-English/non-Chinese translations (added in v5.2.0), and project documentation wording; all code changes are reviewed and tested by the maintainer. No AI-generated artwork or deceptive showcase images are used.
