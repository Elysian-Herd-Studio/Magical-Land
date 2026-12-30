# 小马动画

[Mare.bbmodel](../../BlockbenchProjects/Mare.bbmodel) 保存素体、全部发型和尾巴、骨骼与贴图。打开工程时动画列表为空，按需导入下表中的文件。

| 文件 | 内容 |
| --- | --- |
| [locomotion](locomotion.animation.json) | 走路、后退、横移、蹲伏、奔跑和刹车 |
| [jump](jump.animation.json) | 跳跃、蹲跳、连续跑跳、下坠和落地 |
| [idle](idle.animation.json) | 站立、眨眼、抖耳、摆尾和随机待机 |
| [sleep](sleep.animation.json) | 上床轻弹、侧卧呼吸、梦里奔跑、抽动和伸懒腰。起床时打哈欠，留在原地会抬蹄揉眼 |
| [sit](sit.animation.json) | 坐垫和椅子上的呼吸、低头晃后蹄、闭眼点头和惊醒，含配套表情及尾巴避让 |
| [boat](boat.animation.json) | 单人和双人乘船的坐姿、探水、对视和打盹。行船时根据起步、转向、倒船、减速和碰撞切换动作与表情 |
| [raft](raft.animation.json) | 普通竹筏上单人纵向趴卧，双人时小马按座位横卧，其他乘客保持原姿势。带箱竹筏使用前座横卧动作 |
| [minecart](minecart.animation.json) | 12 秒矿车待机循环和各款尾巴的避让姿势。客户端根据车速、轨道方向和头顶空间实时调整行驶姿势、俯身幅度和前蹄支撑位置 |
| [flight_wing](flight_wing.animation.json) | 有翼飞行、鞘翅和通用飞行姿势 |
| [flight_aether](flight_aether.animation.json) | 独角兽魔法托举 |
| [flight_hoist](flight_hoist.animation.json) | 陆马悬吊飞行 |
| [swim](swim.animation.json) | 踩水、水中转向和快速游泳。溺水掉血时叠加 [打嗝动作](reactions.animation.json) 的上身轨道，嘴边冒出一团水泡 |
| [weather](weather.animation.json) | 淋雨、擦脸、甩水和被溅到的反应 |
| [emotes](emotes.animation.json) | 招手、芭蕾、点头、摇头、疑惑、惊讶和 67。67 从 `six_seven` 进入 `six_seven_loop`，退出时按摆动方向选择左蹄先落地的 `six_seven_exit` 或右蹄先落地的 `six_seven_exit_right` |
| [reactions](reactions.animation.json) | 四向普通和强力击退、河豚或腐肉引起的晃头、河豚中毒掉血时的打嗝，以及食物效果结束时的甩头 |
| [storm](storm.animation.json) | 近处落雷时跳起、睁眼偷看。雷击命中时抽搐两次，落地后歪头吐烟，再甩头回神 |
| [common](common.animation.json) | 基础受击、骑乘和基础表情 |

## 在 Blockbench 里修改

1. 打开模型，进入 **动画 → 导入动画**，选择对应分类。例如调整蹲跳时，导入 `jump.animation.json`，一起查看 `sneak_jump` 和 `face.sneak_jump`。
2. 将工作副本和临时导出文件保存在仓库的 `tools/tmp/` 下。修改动画时保留同一动作中的发型和尾巴骨骼轨道。
3. 将改好的动作合回原分类。整份替换时确认导出包含该分类的全部动作。只改模型时，在未导入动画的基础工程中保存模型改动。

## 生成游戏资源

构建和启动开发客户端时，Gradle 自动读取本目录下的 `*.animation.json`。新分类沿用 Blockbench 的 `1.8.0` 格式，每个动作名只在一个分类中定义。新增动作按需在游戏中接入触发逻辑。

在仓库根目录运行 `gradlew.bat generateMareAnimations` 可单独生成资源。输出位于 `build/generated/mareAnimations/assets/magicaland/`。

- `animations/mare.animation.json` 包含主动作、通用挂点、时长和循环设置。
- `styles/<编号>/poses.json` 保存该款式的专属轨道，骨骼归属取自[款式模型](../../../src/main/resources/assets/magicaland/styles)。只有含专属轨道的款式才会生成此文件。

缺少内置分类、跨文件动作重名或引用未登记的款式骨骼时，构建会报告对应文件。修改源文件后重新生成即可。
