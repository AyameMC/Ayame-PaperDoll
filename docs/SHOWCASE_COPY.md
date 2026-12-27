# Ayame PaperDoll — 四端介绍页发布套件（全实机素材版）

## 配套素材（位于 `docs/assets/`）

| 文件 | 适用平台 | 说明 |
|---|---|---|
| `docs/assets/editor_demo.webp` | 全平台 | 6 秒可视化编辑器实机动图（拖拽移动 / 缩放 / 360° 旋转） |
| `docs/assets/features_demo.webp` | 全平台 | 7 秒特色功能实机动图（隐藏头盔露脸 / 丝滑淡入淡出 / 第三人称自动隐藏） |
| `docs/assets/hud_default.webp` | 全平台 | 樱花林白天默认左上角纸娃娃（含骑马同步渲染） |
| `docs/assets/config_en.webp` | Modrinth / CurseForge / `README.md` | 英文分栏实时预览配置界面 |
| `docs/assets/config_zh.webp` | MC百科 / `README_zh.md` | 中文分栏实时预览配置界面 |
| `docs/assets/vtuber_facecam.webp` | 全平台 | 左下角大号主播 / VTuber 半身像实机图 |
| `docs/assets/banner.png` / `banner_cn.png` | GitHub / CurseForge / MC百科 | 像素风头图（Modrinth 建议仅用上方纯实机素材以彻底规避 AI 规则灰色地带） |
| `docs/assets/editor_controls.png` / `_cn.png` | GitHub / CurseForge / MC百科 | 可视化编辑器快捷操作图卡 |

---

## 1. 搜索卡片摘要（Summary）

- **Modrinth / CurseForge (EN)**:
  > Standalone Bedrock-style Paper Doll HUD & in-game VTuber/streamer facecam — visual drag/resize editor, smooth rotation lock, armor hiding, 19 languages, zero extra deps.
- **MC百科 (CN)**:
  > 基岩版风格纸娃娃与游戏内主播/VTuber摄像头模组：内置拖拽缩放编辑器、平滑锁定、平滑显隐、盔甲隐藏与 19 种语言，零额外前置库，支持 Fabric 与 NeoForge。

---

## 2. Modrinth 正文（EN — 100% 纯实机素材，完全符合 Section 6.1 & 6.2）

```markdown
![Visual Editor Demo](https://raw.githubusercontent.com/AyameMC/Ayame-PaperDoll/stonecutter/docs/assets/editor_demo.webp)

A customizable, client-side **Bedrock-style Paper Doll HUD** — and an **in-game VTuber / streamer facecam** — for **Fabric** and **NeoForge**, with an in-game visual editor, smooth rotation lock, armor hiding, **19 built-in languages**, and **zero extra library dependencies**.

## Features

- **In-Game Visual Editor** — Drag to move, grab corners or scroll to resize, right-click to rotate, press `R` to reset.
- **Smooth Rotation Lock** — Tracks turns naturally and glides back to center (plus Lock & Unlock modes with independent pitch/yaw limits).
- **Live Preview & Streamer / VTuber Ready** — Searchable split-pane settings with corner & bottom facecam presets, **Armor Display** toggle (*Show All / Hide Helmet / Hide All* on the paper doll only so your face/skin stays visible), custom lighting angles, and smooth pairing with animation packs like *Fresh Moves* & *EMF*.
- **Smart Visibility & Smooth Transitions** — Optional smooth fade/slide show-hide animations, Bedrock-style action-only or idle auto-hide, spectator following, and auto-hide in third person or on F3/GUIs.
- **Lightweight, Multilingual & Open Source** — Client-side only, **no extra library mods** (NeoForge: none · Fabric: Fabric API only), **19 languages built in**, **LGPL-3.0-or-later**.

Press **`F8`** to toggle the HUD, or open settings via **Mod Menu / Mods list** (or bind a key in Controls).

## Screenshots & Demos

### Armor Hiding, Smooth Fade & Third-Person Auto-Hide
![Armor Display, Smooth Show/Hide & Third-Person Auto-Hide](https://raw.githubusercontent.com/AyameMC/Ayame-PaperDoll/stonecutter/docs/assets/features_demo.webp)

### Default In-Game HUD (with Mounts)
![Default PaperDoll HUD with Mount](https://raw.githubusercontent.com/AyameMC/Ayame-PaperDoll/stonecutter/docs/assets/hud_default.webp)

### Split-Pane Live Config Screen
![Split-Pane Config Screen](https://raw.githubusercontent.com/AyameMC/Ayame-PaperDoll/stonecutter/docs/assets/config_en.webp)

### Streamer / VTuber Corner Facecam
![Streamer / VTuber Facecam Preset](https://raw.githubusercontent.com/AyameMC/Ayame-PaperDoll/stonecutter/docs/assets/vtuber_facecam.webp)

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
- Licensed under **LGPL-3.0-or-later**.

## AI Disclosure

The original upstream project (**Extra Player Renderer** by LucunJi) does not contain AI-generated content. In **Ayame PaperDoll** (including UI/rendering improvements incorporated from **Kartoneks-PaperDoll**), generative AI has been used to assist with recent feature and UI implementations, additional non-English/non-Chinese translations (added in v5.2.0), and project documentation wording; all code changes are reviewed and tested by the maintainer. No AI-generated images or artwork are used.
```

---

## 3. CurseForge 正文（EN — 站内依赖链接 + 无折叠标签）

```markdown
![Ayame PaperDoll](https://raw.githubusercontent.com/AyameMC/Ayame-PaperDoll/stonecutter/docs/assets/banner.png)

A customizable, client-side **Bedrock-style Paper Doll HUD** — and an **in-game VTuber / streamer facecam** — for **Fabric** and **NeoForge**, with an in-game visual editor, smooth rotation lock, armor hiding, **19 built-in languages**, and **zero extra library dependencies**.

![Visual Editor Demo](https://raw.githubusercontent.com/AyameMC/Ayame-PaperDoll/stonecutter/docs/assets/editor_demo.webp)

## Features

- **In-Game Visual Editor** — Drag to move, grab corners or scroll to resize, right-click to rotate, press `R` to reset.
- **Smooth Rotation Lock** — Tracks turns naturally and glides back to center (plus Lock & Unlock modes with independent pitch/yaw limits).
- **Live Preview & Streamer / VTuber Ready** — Searchable split-pane settings with corner & bottom facecam presets, **Armor Display** toggle (*Show All / Hide Helmet / Hide All* on the paper doll only so your face/skin stays visible), custom lighting angles, and smooth pairing with animation packs like *Fresh Moves* & *EMF*.
- **Smart Visibility & Smooth Transitions** — Optional smooth fade/slide show-hide animations, Bedrock-style action-only or idle auto-hide, spectator following, and auto-hide in third person or on F3/GUIs.
- **Lightweight, Multilingual & Open Source** — Client-side only, **no extra library mods** (NeoForge: none · Fabric: Fabric API only), **19 languages built in**, **LGPL-3.0-or-later**.

![Visual Editor Controls](https://raw.githubusercontent.com/AyameMC/Ayame-PaperDoll/stonecutter/docs/assets/editor_controls.png)

Press **`F8`** to toggle the HUD, or open settings via **Mod Menu / Mods list** (or bind a key in Controls).

## Screenshots & Demos

### Armor Hiding, Smooth Fade & Third-Person Auto-Hide
![Armor Display, Smooth Show/Hide & Third-Person Auto-Hide](https://raw.githubusercontent.com/AyameMC/Ayame-PaperDoll/stonecutter/docs/assets/features_demo.webp)

### Default In-Game HUD (with Mounts)
![Default PaperDoll HUD with Mount](https://raw.githubusercontent.com/AyameMC/Ayame-PaperDoll/stonecutter/docs/assets/hud_default.webp)

### Split-Pane Live Config Screen
![Split-Pane Config Screen](https://raw.githubusercontent.com/AyameMC/Ayame-PaperDoll/stonecutter/docs/assets/config_en.webp)

### Streamer / VTuber Corner Facecam
![Streamer / VTuber Facecam Preset](https://raw.githubusercontent.com/AyameMC/Ayame-PaperDoll/stonecutter/docs/assets/vtuber_facecam.webp)

## Modpack Compatibility & Requirements

- **Environment:** Client-side only (no server installation needed).
- **Dependencies:** NeoForge: none · Fabric: [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) ([Mod Menu](https://www.curseforge.com/minecraft/mc-mods/modmenu) optional).
- **Create:** Contraptions & seats are excluded by default via the configurable wildcard Vehicle Blacklist.
- **ImmediatelyFast:** Works cleanly (including Mirrored mode).
- **Tweakeroo:** Hides your own nametag during Freecam.
- **Entity Model Features (EMF):** Use EMF `3.3.13+` (`1.21.1`) or `3.3.10+` (`1.21.2+`) with animation packs like *Fresh Moves* and *Fresh Animations*.

## Credits & License

- Forked from [Extra Player Renderer](https://www.curseforge.com/minecraft/mc-mods/extra-player-renderer) by **LucunJi** (LGPL-3.0).
- Incorporates UI, idle-hide, and rendering improvements from [Kartoneks-PaperDoll](https://github.com/Kart-Modding/Kartoneks-PaperDoll) by **Kartonek** (`Kartonekk`, LGPL-3.0).
- Multi-version ports and rendering fixes contributed by **LightgraycaAT**.
- Licensed under **LGPL-3.0-or-later**.

## AI Disclosure

The original upstream project (**Extra Player Renderer** by LucunJi) does not contain AI-generated content. In **Ayame PaperDoll** (including UI/rendering improvements incorporated from **Kartoneks-PaperDoll**), generative AI has been used to assist with recent feature and UI implementations, additional non-English/non-Chinese translations (added in v5.2.0), and project documentation wording; all code changes are reviewed and tested by the maintainer. No AI-generated images or artwork are used.
```

---

## 4. MC百科 正文（CN）

```markdown
![Ayame 纸娃娃](替换为上传后的 banner_cn.png)

**Ayame 纸娃娃（Ayame PaperDoll）** 是一款仅需客户端安装的**基岩版风格纸娃娃模组**（也可直接作为**游戏内 MC 虚拟主播 / 主播摄像头**），支持 **Fabric** 与 **NeoForge** —— 内置可视化编辑器、平滑锁定、盔甲隐藏与 **19 种语言**，**零额外前置库**。

![可视化编辑器实机演示](替换为上传后的 editor_demo.webp)

### 核心特点

- **游戏内可视化编辑器** — 左键拖动移动，拖四角括号或滚轮缩放，右键拖动旋转，按 `R` 重置位置。
- **平滑旋转锁定** — 随转身自然跟随并平滑回正（另含锁定、解锁模式，支持独立抬头/低头角度限位）。
- **实时预览 · 主播 / VTuber 友好** — 分栏实时 3D 预览与搜索设置，内置角落小人与左下/右下主播半身像预设、**盔甲显示控制**（仅在纸娃娃上选择「全部显示 / 隐藏头盔 / 隐藏全部」，不摘装备也能露出皮肤与表情）、精准数值输入及自定义打光，搭配 *Fresh Moves* / *EMF* 等表情动画包即可当成游戏内虚拟主播。
- **智能显隐与平滑动画** — 支持平滑淡入淡出过渡动画、基岩风动作触发/闲置自动隐藏、旁观目标跟随、自定义玩家名，以及第三人称或 F3/界面下自动隐藏。
- **轻量、多语言且真开源** — 仅客户端安装，**NeoForge 无任何前置 · Fabric 仅需 Fabric API**，内置 **19 种语言**，遵循 **LGPL-3.0-or-later** 开源协议。

![可视化编辑器快捷操作](替换为上传后的 editor_controls_cn.png)

按 **`F8`** 快速开关纸娃娃；可通过 **Mod Menu / 模组列表** 或在按键设置中绑定快捷键打开配置界面。

### 实机演示与截图

**盔甲隐藏 · 丝滑淡入淡出 · 第三人称自动隐藏**
![隐藏头盔、丝滑显隐动画与第三人称自动隐藏](替换为上传后的 features_demo.webp)

**默认游戏内 HUD（含坐骑同步渲染）**
![默认纸娃娃 HUD（含坐骑）](替换为上传后的 hud_default.webp)

**分栏实时配置界面**
![分栏实时配置界面](替换为上传后的 config_zh.webp)

**主播 / 虚拟主播左下角半身像预设**
![左下角主播与虚拟主播半身像预设](替换为上传后的 vtuber_facecam.webp)

### 兼容性参考

- **机械动力（Create）**：默认通过支持 `*` 通配符的载具屏蔽列表排除动态结构与座椅。
- **ImmediatelyFast / Tweakeroo**：顺畅共存（含镜像模式与自由视角自动隐藏名牌）。
- **EMF / Fresh Moves / Fresh Animations**：搭配使用时建议 EMF 为 `3.3.13+`（1.21.1）或 `3.3.10+`（1.21.2+）。

### 致谢与协议

- 分支自 **LucunJi** 的 **[EPR] 额外玩家渲染**（LGPL-3.0）；吸收了 **Kartonek**（[Kartoneks-PaperDoll](https://github.com/Kart-Modding/Kartoneks-PaperDoll)，LGPL-3.0）的界面与渲染改进；感谢 **`LightgraycaAT`** 长期贡献多版本移植与渲染修复。
- 遵循 **LGPL-3.0-or-later** 开源协议。

### AI 使用说明

原上游项目（**LucunJi** 的 **Extra Player Renderer**）不含 AI 生成内容。在 **Ayame PaperDoll** 中（包括合入自 **Kartoneks-PaperDoll** 的界面与渲染改进），生成式 AI 曾用于辅助近期部分功能与界面实现、新增的 16 种非中/英文语言翻译（`v5.2.0`）以及文档文案润色；所有代码改动均由维护者人工审核与实机测试，未使用任何 AI 生成图片或美术素材。
```
