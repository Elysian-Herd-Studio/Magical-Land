<div align="center">

<img src="Resources/Icon/full-缩放.png" alt="Magical Land 标志" width="45%">

# 魔法大陆

把自己的小马带进《我的世界》。

[English](README.md) | 简体中文

</div>

**魔法大陆（Magical Land）** 是一款受《小马宝莉：友谊是魔法》启发的粉丝模组。你可以搭配小马造型、调整颜色、绘制可爱标志，并保存自己的角色预设。

[版本下载](https://github.com/Elysian-Herd-Studio/Magical-Land/releases) · [使用与开发文档](docs/README.md) · [问题反馈](https://github.com/Elysian-Herd-Studio/Magical-Land/issues)

## 角色自定义

- **造型搭配**：分别选择前发、后发、尾巴和眼型，鬃毛与尾巴可独立镜像。
- **自由配色**：调整身体、鬃毛和眼睛的颜色。身体与鬃毛的高光、阴影可自动搭配或手动设置。
- **分区挑染**支持单独调整前发、后发和尾巴，每个部位最多六个色区。
- **自绘可爱标志**：在 12×12 像素画布上绘制图案，左右两侧可共用或分别设计。
- **角色预设**：保存喜欢的造型，也可以复制预设尝试新搭配。

小马会眨眼、抖动耳朵并注视周围的生物，部分动作带有对应表情。独角兽持物时，物品会随动作轻晃，伴随魔法光晕、星点和音效。

飞行时，有翼角色拍翼，无翼角色悬浮。可选扩展[谐律](docs/module-split.md)提供三族能力和成就。联机使用谐律时，客户端与服务器都需安装 NeoForge 1.21.1 版的主包和谐律。

<p align="center">
  <img src="https://github.com/user-attachments/assets/9d5d3c8d-fb6e-4066-bb05-3bfdbf14ad2d" alt="暮光闪闪的小马模型展示" width="45%">
  <img src="https://github.com/user-attachments/assets/be96510c-c7bc-45e5-a75e-e2c09c7155fb" alt="暮光闪闪的另一视角展示" width="45%">
</p>

*早期游戏截图，展示模型与美术风格。*

## 安装与使用

本分支适用于 **Minecraft Java 1.21.1**。使用 **Java 21** 和 **NeoForge 21.1.268**。客户端还需要 **GeckoLib 4.9.6 的 NeoForge 1.21.1 版**。

将主模组的普通 JAR 和 GeckoLib 放进客户端实例的 `mods` 文件夹。Fabric 和 NeoForge 请使用独立游戏目录。沿用旧预设时，关闭游戏后将 `config/magicaland/ponies` 复制到新实例对应位置。

从游戏主菜单右下角打开 **“预设库”**，选中本地预设，点击 **“编辑外观”**，改好后点击 **“保存并应用”**。按 **F9** 或从 NeoForge 模组列表打开设置。更多操作见[捏马指南](docs/customization-ui.md)。

## 多人同步

| 安装方式 | 使用范围 |
| --- | --- |
| 客户端安装主包和 GeckoLib | 本地小马造型与捏马。 |
| 客户端安装主包和 GeckoLib，独立服务器安装主包 | 同步玩家造型、动画与注视。 |

独立服务器使用同一个 Magical Land JAR。主包只在客户端需要 GeckoLib。服务器装有 GeckoLib 4.9.6 时，缺少它的 NeoForge 客户端可能因注册表不匹配而无法加入。

## 开发进度与反馈

项目仍在开发中，欢迎试用和反馈。已知问题与后续计划见[项目清单](TODO.md)。

反馈问题时，请附上游戏和模组版本、单人或多人环境、复现步骤，以及必要的截图或日志。公开日志前请检查其中的个人信息。

## 一起参与

我们希望继续打磨模型、手绘纹理、动画和捏脸体验。欢迎参与 Java 开发、模型与动画制作、美术、测试和翻译，也欢迎在 [Issues](https://github.com/Elysian-Herd-Studio/Magical-Land/issues) 分享想法。

开发资料：[双仓开发说明](docs/module-split.md) · [公共 API](docs/appearance-api.md)

- QQ：2026010008
- Discord：mayhooves
- 电子邮件：w2026010008@outlook.com

本项目为非官方粉丝创作。仓库许可见 [LICENSE.txt](LICENSE.txt)，素材信息见相应文档；[魔法音效来源记录](docs/magic-sounds.md)仍在补充。
