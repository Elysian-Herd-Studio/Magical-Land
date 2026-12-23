# 项目待办

## 功能与维护

- [ ] 为[嘴叼、蹄托与夹翼持物](docs/guides/nonmagical-held-items.md)补充弓弩动作及异形物品适配。
- [ ] 评估[独立外观同步服务](docs/appearance-sync-future.md)方案。
- [ ] 分开处理首次外观同步与“广播自身外观”开关，减少重复发送完整外观配置。
- [ ] 补齐[魔法音效](docs/magic-sounds.md)的原始来源链接、作者、授权与署名记录。
- [ ] 恢复款式缩略图的实时调色，完善按部件缓存失效、请求合并、旧图回退和帧预算，以及窗口缩放、缓存淘汰、页面关闭和资源重载时的渲染状态恢复。详见[缩略图维修说明](docs/style-thumbnail-repair.md)。

## 美术

- [ ] 调整 AJ 前发 `05`（`Style05FrontMane`），以现行的四处尖端轻微收拢版本为基础，保持与其他后发混搭的衔接，减少厚板感和过度分束。

在 [Mare.bbmodel](Resources/BlockbenchProjects/Mare.bbmodel) 编辑，保存完整[源几何](Resources/Models/Mare.geo.json)，将 05 前发更新到[款式模型](src/main/resources/assets/magicaland/styles/05/model.json)。贴图和分区见[资源对应](docs/mane-shared-texture-repair.md#资源对应)。

## 宣传片

- [ ] 完善并定稿 [v1 宣传片草案](docs/v1-trailer-draft.md)。
