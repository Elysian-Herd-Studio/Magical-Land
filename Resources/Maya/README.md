# Mare 动画绑定

在 Maya 2024 的 **File → Set Project** 选择本目录，再打开 [scenes/Mare_Rig.ma](scenes/Mare_Rig.ma)。场景使用厘米、Y 轴向上和 20 fps，取材自 [Mare.bbmodel](../BlockbenchProjects/Mare.bbmodel) 的素体、角、翅膀和三种表情。按 **6** 显示贴图。制作新动作时将场景另存为自己的 .ma 文件。

| 控制器 | 用途 |
| --- | --- |
| `Root_CTRL`、`Body_CTRL` | 地面大环控制整只小马，躯干环控制身体重心。 |
| `Neck_CTRL`、`Head_CTRL`、角、耳与眼的曲线 | 转动脖子、头、角和耳朵，平移眼部曲线调整视线。 |
| 各腿的上腿、小腿和蹄部曲线 | 默认使用 FK，逐节旋转。左侧为蓝色，右侧为红色。 |
| `LFrontIK_CTRL`、`RFrontIK_CTRL`、`LHindIK_CTRL`、`RHindIK_CTRL` | 在对应蹄环上把 `ikBlend` 设为 1，再移动或旋转蹄环。调低 `Body_CTRL` 时蹄子可留在原地。菱形极向控制器控制关节弯曲方向。中途切换 FK/IK 时，先在切换帧对齐两套姿势。 |
| `Body_CTRL.wingPose`、左右翼根与翼尖曲线 | `Open` 显示展翅，`Folded` 显示收翅。给选择器打帧可切换翼型，用各节曲线制作拍翼。 |
| `Shoulders_CTRL`、`Hips_CTRL` | 分别调整前腿和后腿的支点。适合做耸肩、蹬地和落地缓冲。 |
| 四个蹄环的 `hoofFit` | 默认值 1，根据蹄底角度自动补偿小腿穿出蹄底的部分。FK 和 IK 都可用。大幅弯折时检查侧面接缝，可降低权重并手动调整蹄子。 |
| `Head_CTRL.stabilize` | 从 0 到 1 逐渐抵消身体和颈部带来的转动。头部曲线仍可控制视线方向。 |
| `Head_CTRL.facePose` | `Normal`、`Closed`、`Smile` 对应普通、闭眼和笑脸。切换表情时使用阶跃关键帧。 |
| `Body_CTRL.showHair` | 显示 09 套装和 `FrontMane_CTRL`、`BackMane_CTRL`、`Tail_CTRL`。动作写到通用前发、后发和尾巴骨骼。 |
| `Body_CTRL.showHorn`、`Body_CTRL.showWings` | 显示或隐藏角与翅膀。与 `showHair` 一样，这些开关只影响 Maya 预览。 |

### 烘焙回 Blockbench

1. 在 Maya 播放范围内制作动作。在 **Script Editor → Python** 运行以下命令，打开项目自带的[烘焙工具](bake_blockbench.py)。也可以把命令拖到自己的工具架上。

   ```python
   import runpy
   from pathlib import Path
   from maya import cmds

   tool = Path(cmds.workspace(q=True, rootDirectory=True)) / "bake_blockbench.py"
   runpy.run_path(str(tool), run_name="__main__")
   ```

2. 输入动作名、首帧、末帧，选择采样率和循环选项，将结果保存为新的 `动作名.animation.json`。首帧对应 0 秒，两端都参与采样。例如在 20 fps 下，第 1 至 21 帧对应 1 秒。默认每秒采样 40 次。快速动作可选 80 fps，选择 `Scene rate` 则逐帧采样。工具支持两版绑定，记录 IK 求解后的位移、旋转和缩放，并保留翼型和表情切换的时刻。
3. 在 Blockbench 打开 `Resources/BlockbenchProjects/Mare.bbmodel`，进入 **Animate / 动画**，从动画面板的 **Import Animations / 导入动画** 选择刚保存的 JSON。选中动作即可播放和调整关键帧。预览表情切换时，在大纲中打开 `CommonFace`、`close` 和 `Smeile` 三组及其下方方块的可见性，暂停其他眨眼动画。普通眼单独使用时保持后两组隐藏。

4. 将调整好的动作合入对应的[动画分类](../Animations/Mare/README.md)，保留同一文件里的其他动作和配套表情。

绑定以 `Root_CTRL` 记录根运动。场景最外层 `Mare_Rig` 用于摆放角色。命名空间可用于同场景多只小马，导出前选中目标角色的控制器。运行时外观系统单独控制角和翅膀的种族可见性。
