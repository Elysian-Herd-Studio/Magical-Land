# 双仓开发

## 职责与安装

Magical Land 提供小马模型、自定义、动画和外观同步；谐律扩展三族能力与成就系统。两者分别维护仓库和版本。

| 仓库 | 模组 ID | 内容 |
| --- | --- | --- |
| [Magical-Land](https://github.com/Elysian-Herd-Studio/Magical-Land/tree/1.21.1-NeoForge) | `magicaland` | 模型、捏脸、动画、预设、挑染、可爱标志、眼神、耳动、手持物视觉、光效音效、外观同步、公共 API |
| [Magical-Land-Gameplay](https://github.com/Elysian-Herd-Studio/Magical-Land-Gameplay) | `magicaland_gameplay` | 三族能力、能力轮盘、成就系统及后续玩法 |

谐律通过[公共 API](appearance-api.md)调用主模组的显示功能。配置、网络缓存和渲染内部实现由主模组管理；能力权限、库存、伤害和交互由谐律服务端判定。角和翅膀的显示状态不代表能力权限。

- 客户端安装 Magical Land 和 GeckoLib 后即可使用本地造型与编辑器。
- 独立服务器增加同版本的 Magical Land 即可同步玩家造型、动画与注视。主包的服务端代码独立于 GeckoLib。
- 启用谐律时，客户端与服务器都安装 Minecraft 1.21.1 NeoForge 版的主包和谐律。客户端另需 GeckoLib。
- 玩家安装普通 JAR；`api` 产物仅供开发编译。由旧一体包升级时先移除旧包。

## 版本与源码

两个仓库各自维护 `src/main`、`src/client` 和 Gradle 配置。美术与 Blockbench 源文件位于主仓库 `Resources/`。

谐律的 `appearance_version` 指定编译和开发运行所需的主模组版本，`appearance_compatibility` 指定安装兼容范围。API 破坏性变更需同步调整依赖与测试，具体接口版本见 [API 文档](appearance-api.md#依赖与兼容性)。

角色预设与可爱标志沿用已有格式。组织的[玩法仓库](https://github.com/Elysian-Herd-Studio/Magical-Land-Gameplay)当前提供 Minecraft 1.20.1 Fabric 分支。联调本分支时请使用与主包匹配的 NeoForge 1.21.1 版谐律。

## NeoForge 主包构建

主包使用 Gradle 9.4.1、ModDevGradle 和 Java 21。Gradle 可以自动获取 Java 21 工具链。两个源码目录共同打包，客户端入口通过 `Dist.CLIENT` 限定加载范围。打包时将 `mare_geo.json` 改名为 `mare.geo.json`，并从[分类动画](../Resources/Animations/Mare/README.md)生成 `mare.animation.json` 和各款式的专属轨道。

在主包仓库运行以下命令生成安装包、公共 API 和源码包。安装使用 `build/libs` 中的普通 JAR。

```powershell
.\gradlew.bat build
```

本分支的 `runClient` 使用 `run/client-neoforge-1.21.1`，`runServer` 使用 `run/server-neoforge-1.21.1`。存档、配置和模组按加载器和 Minecraft 版本分开保存。

扩展开发可用 `publishMavenJavaPublicationToLocalDevelopmentRepository` 发布到本地 `build/repo`，再通过[依赖坐标](appearance-api.md#依赖与兼容性)引入。

## 联合开发

联调时，两个项目需使用相同的 Minecraft 和 NeoForge 版本。先在主包运行 `publishMavenJavaPublicationToLocalDevelopmentRepository`，再在谐律运行 `build`。可在谐律构建时用 `-PappearanceMavenRepo=C:/absolute/path/to/appearance/build/repo` 指向主包本地仓库。两个项目各自使用独立的运行目录和存档。

## 验证与后续

[NeoForge 1.21.1 迁移测试](reports/2026-12-21-neoforge-1.21.1.md)记录了成品包、预设兼容性、双客户端同步和独立服务端的验证结果。

Gradle 负责构建，独立 Java 回归测试另行运行。协作测试与个人维护工具的存放规则见[文档维护](development/documentation.md)。

历史过程见[迁移记录](repository-migration.md)与[双仓构建记录](reports/2026-09-10-split-build.md)。

[独立同步服务](appearance-sync-future.md)仍是备选方案。现有同步问题与后续工作见[项目待办](../TODO.md)。
