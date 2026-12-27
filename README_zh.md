<p align="center">
  <img src="docs/assets/banner_cn.png" alt="Ayame 纸娃娃" width="100%">
</p>

<p align="center">
  <a href="README.md">English</a> | <b>简体中文</b>
</p>

<p align="center">
  <a href="https://modrinth.com/mod/ayame-paperdoll"><img alt="Modrinth" src="https://img.shields.io/modrinth/dt/ayame-paperdoll?logo=modrinth&label=Modrinth&color=00AF5C"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/ayame-paperdoll"><img alt="CurseForge" src="https://img.shields.io/curseforge/dt/1133652?logo=curseforge&label=CurseForge&color=F16436"></a>
  <a href="https://www.mcmod.cn/class/17015.html"><img alt="MC百科" src="https://img.shields.io/badge/MC%E7%99%BE%E7%A7%91-17015-blue"></a>
  <a href="COPYING.LESSER"><img alt="License" src="https://img.shields.io/badge/License-LGPL--3.0--or--later-lightgrey"></a>
</p>

一款高度可自定义的**基岩版风格纸娃娃模组**（也可直接作为**游戏内 MC 虚拟主播 / 主播摄像头**），仅需客户端安装，支持 **Fabric** 与 **NeoForge** —— 内置可视化编辑器、平滑锁定、盔甲隐藏与 **19 种语言**，**零额外前置库**。

<p align="center">
  <img src="docs/assets/editor_demo.webp" alt="可视化编辑器实机演示" width="100%">
</p>

## 核心特点

- **游戏内可视化编辑器** — 左键拖动移动，拖四角括号或滚轮缩放，右键拖动旋转，按 `R` 重置位置。
- **平滑旋转锁定** — 随转身自然跟随并平滑回正（另含锁定、解锁模式，支持独立抬头/低头角度限位）。
- **实时预览 · 主播 / VTuber 友好** — 分栏实时 3D 预览与搜索设置，内置角落小人与左下/右下主播半身像预设、**盔甲显示控制**（仅在纸娃娃上选择「全部显示 / 隐藏头盔 / 隐藏全部」，不摘装备也能露出皮肤与表情）、精准数值输入及自定义打光，搭配 *Fresh Moves* / *EMF* 等表情动画包即可当成游戏内虚拟主播。
- **智能显隐与平滑动画** — 支持平滑淡入淡出过渡动画、基岩风动作触发/闲置自动隐藏、旁观目标跟随、自定义玩家名，以及第三人称或 F3/界面下自动隐藏。
- **轻量、多语言且真开源** — 仅客户端安装，**NeoForge 无任何前置 · Fabric 仅需 Fabric API**，内置 **19 种语言**，遵循 **LGPL-3.0-or-later** 开源协议。

<p align="center">
  <img src="docs/assets/editor_controls_cn.png" alt="可视化编辑器快捷操作" width="100%">
</p>

按 **`F8`** 快速开关纸娃娃；可通过 **Mod Menu / 模组列表** 或在按键设置中绑定快捷键打开配置界面。

## 实机演示与截图

### 盔甲隐藏 · 丝滑淡入淡出 · 第三人称自动隐藏

<p align="center">
  <img src="docs/assets/features_demo.webp" alt="隐藏头盔、丝滑显隐动画与第三人称自动隐藏演示" width="100%">
</p>

### 默认游戏内 HUD（含坐骑同步渲染）

<p align="center">
  <img src="docs/assets/hud_default.webp" alt="默认纸娃娃 HUD（含坐骑）" width="100%">
</p>

### 分栏实时预览配置界面

<p align="center">
  <img src="docs/assets/config_zh.webp" alt="分栏实时配置界面" width="100%">
</p>

### 主播 / 虚拟主播左下角半身像预设

<p align="center">
  <img src="docs/assets/vtuber_facecam.webp" alt="左下角主播与虚拟主播半身像预设" width="100%">
</p>

<details>
<summary><b>依赖说明与整合包兼容性</b></summary>

- **运行环境：** 仅客户端安装（无需安装在服务端）。
- **前置依赖：** NeoForge 无依赖 · Fabric 仅需 [Fabric API](https://modrinth.com/mod/fabric-api)（[Mod Menu](https://modrinth.com/mod/modmenu) 可选）。
- **机械动力（Create）：** 内置支持 `*` 通配符的载具屏蔽列表，默认排除动态结构与座椅。
- **ImmediatelyFast：** 顺畅共存（包含开启镜像模式）。
- **Tweakeroo：** 开启自由视角时自动隐藏自身名牌。
- **Entity Model Features (EMF)：** 搭配 *Fresh Moves*、*Fresh Animations* 等动画资源包使用时，建议 EMF 为 `3.3.13+`（1.21.1）或 `3.3.10+`（1.21.2+）。

</details>

## 致谢与开源协议

- 分支自 **LucunJi** 的 **[EPR] 额外玩家渲染**（[Extra Player Renderer](https://modrinth.com/mod/extraplayerrenderer)，LGPL-3.0）。
- 吸收了 **Kartonek（`Kartonekk`）** 的 [Kartoneks-PaperDoll](https://github.com/Kart-Modding/Kartoneks-PaperDoll)（LGPL-3.0）中的分栏界面、空闲隐藏与渲染改进。
- 感谢 **`LightgraycaAT`** 长期贡献多版本移植与渲染修复。
- 本模组遵循 **LGPL-3.0-or-later** 开源协议（[COPYING.LESSER](COPYING.LESSER)、[COPYING](COPYING)）。

## AI 使用说明

原上游项目（**LucunJi** 的 **Extra Player Renderer**）不含 AI 生成内容。在 **Ayame PaperDoll** 中（包括合入自 **Kartoneks-PaperDoll** 的界面与渲染改进），生成式 AI 曾用于辅助近期部分功能与界面实现、新增的 16 种非中/英文语言翻译（`v5.2.0`）以及文档文案润色；所有代码改动均由维护者人工审核与实机测试，且未使用任何 AI 生成美术素材或误导性展示图。
