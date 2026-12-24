package top.elysianherd.magicaland.client.model;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resource.ResourceFactory;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SinglePreparationResourceReloader;
import net.minecraft.util.Identifier;
import net.minecraft.util.profiler.Profiler;
import org.slf4j.LoggerFactory;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.keyframe.BoneAnimation;
import software.bernie.geckolib.loading.json.raw.Bone;
import software.bernie.geckolib.loading.json.raw.MinecraftGeometry;
import software.bernie.geckolib.loading.json.raw.ModelProperties;
import software.bernie.geckolib.loading.json.typeadapter.KeyFramesAdapter;
import software.bernie.geckolib.loading.object.BakedAnimations;
import software.bernie.geckolib.loading.object.BakedModelFactory;
import software.bernie.geckolib.loading.object.BoneStructure;
import top.elysianherd.magicaland.client.config.style.PonyStyleDefinition;
import top.elysianherd.magicaland.client.config.style.PonyStylePart;
import top.elysianherd.magicaland.client.config.style.PonyStyleRegistry;

/** 资源重载时烘焙一次。方块和动作轨道共享，骨骼姿势由各自的渲染器维护。 */
public final class ManeAssets {
    private static final ModelProperties UV = KeyFramesAdapter.GEO_GSON.fromJson(
            "{\"texture_width\":128,\"texture_height\":128}", ModelProperties.class);
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static ManeAssets current;

    private final Map<PonyStyleDefinition, GeoBone> shapes = new HashMap<>();
    private final Map<String, List<BoneAnimation>> tracks = new HashMap<>();
    private final Map<String, Merged> animations = new HashMap<>();
    private record Merged(Animation source, Animation result) {}

    private ManeAssets() {}

    static ManeAssets current() {
        if (current == null) current = load(null);
        return current;
    }

    public static final class Loader extends SinglePreparationResourceReloader<ManeAssets>
            implements IdentifiableResourceReloadListener {
        @Override public Identifier getFabricId() { return Identifier.of("magicaland", "mane_styles"); }
        @Override protected ManeAssets prepare(ResourceManager manager, Profiler profiler) { return load(manager); }
        @Override protected void apply(ManeAssets assets, ResourceManager manager, Profiler profiler) { current = assets; }
    }

    static ManeAssets load(ResourceFactory resources) {
        ManeAssets assets = new ManeAssets();
        for (String id : PonyStyleRegistry.sets()) {
            try {
                assets.loadSet(resources, id);
            } catch (RuntimeException | IOException ex) {
                if (resources == null) throw new IllegalStateException("Invalid built-in style " + id, ex);
                LoggerFactory.getLogger(ManeAssets.class).warn("Using built-in style {} after resource error", id, ex);
                try {
                    assets.loadSet(null, id);
                } catch (RuntimeException | IOException cause) {
                    throw new IllegalStateException("Invalid built-in style " + id, cause);
                }
            }
        }
        return assets;
    }

    private static JsonObject read(ResourceFactory resources, String id, String file) throws IOException {
        String path = PonyStyleRegistry.path(id, file);
        var resource = resources == null ? null : resources.getResource(Identifier.of("magicaland", path)).orElse(null);
        try (InputStream input = resource == null ? ManeAssets.class.getResourceAsStream("/assets/magicaland/" + path)
                : resource.getInputStream()) {
            if (input == null) {
                if (file.equals("poses.json")) return new JsonObject();
                throw new IOException("Missing " + path);
            }
            byte[] data = input.readNBytes(MAX_BYTES + 1);
            if (data.length > MAX_BYTES) throw new IOException("Oversized " + path);
            return JsonParser.parseString(new String(data, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    private void loadSet(ResourceFactory resources, String id) throws IOException {
        JsonObject model = read(resources, id, "model.json");
        if (model.getAsJsonArray("bones").size() > 128) throw new IllegalArgumentException("Too many style bones");
        Bone[] definitions = KeyFramesAdapter.GEO_GSON.fromJson(model, MinecraftGeometry.class).bones();
        Map<String, BoneStructure> bones = new HashMap<>();
        Map<PonyStyleDefinition, GeoBone> roots = new HashMap<>();
        for (PonyStylePart part : ManeRig.PARTS) {
            var style = PonyStyleRegistry.byId(part, id);
            if (style == null) continue;
            String prefix = style.boneNamePrefix();
            int cubes = 0;
            for (Bone bone : definitions) {
                if (!bone.name().startsWith(prefix)) continue;
                cubes += bone.cubes().length;
                BoneStructure node = new BoneStructure(bone);
                if (bone.name().equals(prefix)) {
                    if (!part.boneSuffix.equals(bone.parent())) throw new IllegalArgumentException("Wrong mount " + prefix);
                } else {
                    var parent = bones.get(bone.parent());
                    if (parent == null || !bone.parent().startsWith(prefix))
                        throw new IllegalArgumentException("Wrong parent for " + bone.name());
                    parent.children().put(bone.name(), node);
                }
                if (bones.putIfAbsent(bone.name(), node) != null)
                    throw new IllegalArgumentException("Duplicate bone " + bone.name());
            }
            if (!bones.containsKey(prefix)) throw new IllegalArgumentException("Missing root " + prefix);
            if (cubes == 0 || cubes > 2048) throw new IllegalArgumentException("Invalid cube count for " + prefix);
            roots.put(style, BakedModelFactory.getForNamespace("magicaland").constructBone(bones.get(prefix), UV, null));
        }
        if (bones.size() != definitions.length)
            throw new IllegalArgumentException("Unexpected bone in style " + id);

        JsonObject poses = read(resources, id, "poses.json");
        JsonObject clips = new JsonObject();
        for (var pose : poses.entrySet()) {
            var changes = pose.getValue().getAsJsonObject();
            if (!bones.keySet().containsAll(changes.keySet()))
                throw new IllegalArgumentException("Pose targets another style or the body: " + pose.getKey());
            var clip = new JsonObject();
            clip.add("bones", changes);
            clips.add(pose.getKey(), clip);
        }
        var baked = KeyFramesAdapter.GEO_GSON.fromJson(clips, BakedAnimations.class);
        if (baked.animations().size() != clips.size()) throw new IllegalArgumentException("Invalid pose for " + id);
        shapes.putAll(roots);
        baked.animations().forEach((name, clip) -> tracks.computeIfAbsent(name, k -> new ArrayList<>())
                .addAll(Arrays.asList(clip.boneAnimations())));
    }

    GeoBone shape(PonyStylePart part, String id) {
        var style = PonyStyleRegistry.byId(part, id);
        if (style == null) style = PonyStyleRegistry.byId(part, PonyStyleRegistry.DEFAULT_ID);
        return shapes.get(style);
    }

    // 仅已挂载的骨骼会进入动画队列。换款时同一动作可以继续在原来的时间点播放。
    Animation withPoses(Animation source) {
        if (source == null) return null;
        var extra = tracks.get(source.name());
        if (extra == null) return source;
        var cached = animations.get(source.name());
        if (cached != null && cached.source == source) return cached.result;
        var combined = new ArrayList<>(Arrays.asList(source.boneAnimations()));
        for (var track : extra) {
            if (combined.stream().noneMatch(b -> b.boneName().equals(track.boneName()))) combined.add(track);
        }
        var result = new Animation(source.name(), source.length(), source.loopType(),
                combined.toArray(BoneAnimation[]::new), source.keyFrames());
        animations.put(source.name(), new Merged(source, result));
        return result;
    }
}
