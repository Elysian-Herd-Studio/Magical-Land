# 发型、尾巴与眼型编号

## 1. 用途

前发、后发和尾巴可以独立混搭。每匹小马只挂载选中的三个部件。款式编号用于骨骼名、动画绑定和玩家存档，界面按实际编号显示“发型08”等通用名称。

## 2. 命名规则

每个部位从 `"01"` 独立计数，唯一键为 `(part, id)`。前发、后发和尾巴现有 `01–09`，眼型现有 `01–03`。单独新增前发 `10` 时，后发和尾巴的下一个编号仍是 `10`。

骨骼名以 `Style`、两位编号和部位名开头。子骨骼沿用根骨骼的前缀，例如 `Style03Tail02` 表示款式 `03` 的尾巴第 2 节。

### 旧缩写对照

| 旧缩写 | 前鬃毛 id | 后鬃毛 id | 尾巴 id | 眼睛 id |
|---|---|---|---|---|
| TS | 01 | 01 | 01 | 01 |
| RD | 02 | 02 | 02 | — |
| RR | 03 | 03 | 03 | 02 |
| PP | 04 | 04 | 04 | — |
| AJ | 05（独立轻变体） | 05 | 05 | — |
| FS | 06 | 06 | 06 | 03 |

## 3. 注册表

内置发型位于 [`src/main/resources/assets/magicaland/styles/`](../src/main/resources/assets/magicaland/styles/)。`index.json` 的 `version` 为 `1`，`styles` 按顺序列出套装目录名，如 `"01"`、`"02"`。新增内置款式时，在索引中登记目录名，并在该目录的 `style.json` 中只列出实际提供的部件。

例如 `09/style.json` 定义了三个部件，其中[后发的六个通道合并为三条宽带，尾巴按镜像后的左右位置编号](mane-mask-dye.md#09-卷发与卷尾)。

```json
{
  "parts": {
    "front": {},
    "back": { "slots": [1, 1, 3, 4, 4, 3] },
    "tail": { "order": [1, 2, 4, 5, 3, 6], "reverseOnMirror": true }
  }
}
```

`style.json` 的可选顶层字段 `legacy` 用于读取旧缩写，如 `"TS"`。[`PonyStyleRegistry`](../src/client/java/top/elysianherd/magicaland/client/config/style/PonyStyleRegistry.java) 按部位提供款式和旧缩写映射。眼型单独注册。索引和定义随模组发布，资源包可替换已有款式的美术资源，暂不支持注册新编号。

## 4. 模型和动作

源码中的素体 `geo/mare_geo.json` 保留挂点、帽子和眼型。每套 `model.json` 的 `bones` 数组只放该套的发型和尾巴骨骼，父骨骼排在子骨骼前。根骨骼的 `parent` 指向素体挂点。每套最多 128 根骨骼，每个已登记部件含 1 至 2048 个方块，`model.json` 和 `poses.json` 各限 2 MiB。

| 部件 | 挂点 | 09 根骨骼 |
|---|---|---|
| `front` | `FrontMane` | `Style09FrontMane` |
| `back` | `BackMane` | `Style09BackMane` |
| `tail` | `Tail` | `Style09Tail` |

构建时按款式生成 `poses.json`，按动作名、骨骼名、轨道三层保存本套数据。时长和循环方式沿用 `animations/mare.animation.json` 中的主动作。例如 [09 尾巴的坐姿](../Resources/Animations/Mare/common.animation.json)使用 `sit` 下的 `Style09Tail.rotation`。芭蕾动作播放时跳过 `Style05BackMane01` 轨道。

Blockbench 工程保留素体和全部款式，模型按部位导出。编辑动作时按需导入[分类动画](../Resources/Animations/Mare/README.md)，连同款式骨骼一起调整。NeoForge 打包后，素体和主动作分别为 `geo/mare.geo.json` 和 `animations/mare.animation.json`。贴图与遮罩的导出方式见[资源对应](mane-shared-texture-repair.md#资源对应)。

## 5. 存档兼容策略

本地加载、周期规范化和远端同步都经过 `ModelConfig.sanitize()`。它按部位翻译旧缩写、校验数字编号，找不到的款式回退到该部位的 `01`。保存时写入数字编号。`maneColorLinkVersion` 仅用于调色联动。

**2026-09-07 开发期调整**涉及没有版本号的旧数字配置。原丸子头后发由 `07` 改为 `08`，当前 `07` 会显示侧分短卷。使用早期丸子头的存档需手动选择 `08`。原前发依次改为 `05→06`、`06→07`、`07→08`，`02` 仍是 RD，AJ 改选新 `05`。新旧编号含义有重叠，`sanitize()` 保留有效数字编号。

早期全局数字编号也没有版本字段。使用过该开发版本的存档，需手动重选受影响的前发和眼型。

## 6. 迁移与检查记录

2026-08-15 完成角色缩写到数字编号的迁移。已完成 Java 引用与方法签名检查、几何/动画/语言 JSON 语法校验、骨骼完整名称替换及数量核对。睡觉和蹲下的旧眼型骨骼引用也已替换。当时环境缺少 Gradle wrapper 脚本、JAR 和全局 Gradle，未运行 Fabric Loom 编译。

当时仅等价重命名 `AJHat`/`FSSmile` 为 `Style05Hat`/`Style03Smile`，未确认其行为或接入额外渲染。角色原稿 `Resources/Textures/{TS,RD,RR,PP,AJ,FS}.png` 作为 Blockbench 参考保留原名。

2026-09-07 加入 AJ 独立前发 `Style05FrontMane`，沿用原共用造型并轻微回收四处发束末端。丸子头后发移至 08，移除 13 段动作中的旧隐藏轨道。工程保留 UUID、元素、贴图和其余关键帧。该次记录未包含游戏构建或启动验证。

## 7. 07 / 08 后发和尾巴

早期 07 分层短后发草案因块面过厚撤出。现款 07 为侧分短卷，挂在 `BackMane` 下。后发 08 沿用原丸子头的形状、UV、pivot 与 UUID，调整编号并解除隐藏轨道。

尾巴 08 挂在 `Tail` 下，三束尾毛从尾根伸出，向下折回成团。坐姿动画 `sit` 单独旋转 `Style08Tail`，让短尾略高于地面。07、08 各部件的[灰度贴图](mane-shared-texture-repair.md)可独立编辑。

前发/后发/尾巴的自动色阶、手动色阶锁及部位颜色联动见 [鬃毛与尾巴调色](mane-palette.md)。
