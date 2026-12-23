package top.elysianherd.magicaland.client.model;

import java.util.ArrayList;
import java.util.List;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.style.PonyStylePart;
import top.elysianherd.magicaland.client.config.style.PonyStyleRegistry;

/** 一棵独立的姿势树，换装只替换变化的分支。 */
public final class ManeRig {
    static final List<PonyStylePart> PARTS = List.of(PonyStylePart.FRONT_MANE, PonyStylePart.BACK_MANE, PonyStylePart.TAIL);
    private final BakedGeoModel model;
    private final Mount front, back, tail;

    public ManeRig(BakedGeoModel source) {
        var roots = new ArrayList<GeoBone>();
        for (var root : source.topLevelBones()) roots.add(copy(root, null));
        model = new BakedGeoModel(roots, source.properties());
        front = new Mount(PonyStylePart.FRONT_MANE);
        back = new Mount(PonyStylePart.BACK_MANE);
        tail = new Mount(PonyStylePart.TAIL);
    }

    public BakedGeoModel model() { return model; }

    public boolean select(ModelConfig config) {
        ManeAssets assets = ManeAssets.current();
        boolean changed = front.select(assets, config == null ? PonyStyleRegistry.DEFAULT_ID : config.frontManeStyle);
        changed |= back.select(assets, config == null ? PonyStyleRegistry.DEFAULT_ID : config.backManeStyle);
        changed |= tail.select(assets, config == null ? PonyStyleRegistry.DEFAULT_ID : config.tailStyle);
        return changed;
    }

    private final class Mount {
        final PonyStylePart part;
        final GeoBone parent;
        GeoBone template, attached;

        Mount(PonyStylePart part) {
            this.part = part;
            parent = model.getBone(part.boneSuffix).orElse(null);
            // 完整旧模型可能已带有款式骨骼，挂载前先移除这些旧分支。
            if (parent != null) parent.getChildBones().removeIf(child ->
                    child.getName().startsWith("Style") && child.getName().contains(part.boneSuffix));
        }

        boolean select(ManeAssets assets, String id) {
            if (parent == null) return false;
            GeoBone next = assets.shape(part, id);
            if (next == template) return false;
            if (attached != null) parent.getChildBones().remove(attached);
            attached = copy(next, parent);
            parent.getChildBones().add(attached);
            template = next;
            return true;
        }
    }

    private static GeoBone copy(GeoBone source, GeoBone parent) {
        GeoBone bone = new GeoBone(parent, source.getName(), source.getMirror(), source.getInflate(),
                source.shouldNeverRender(), source.getReset());
        bone.updateRotation(source.getRotX(), source.getRotY(), source.getRotZ());
        bone.updatePivot(source.getPivotX(), source.getPivotY(), source.getPivotZ());
        bone.getCubes().addAll(source.getCubes());
        for (var child : source.getChildBones()) bone.getChildBones().add(copy(child, bone));
        return bone;
    }
}
