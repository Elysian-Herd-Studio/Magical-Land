package top.elysianherd.magicaland.client.animation;

import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.keyframe.BoneAnimation;

import java.util.Arrays;

/** 同一只小马的双耳共用血量和恢复进度。 */
public final class PonyHealthEars {
    private static final float LEFT = (float) Math.toRadians(132.5);
    private static final float RIGHT = (float) Math.toRadians(-142.5);
    private static Animation hitSource, hitBody;
    private final Ear left = new Ear(1), right = new Ear(-1);
    private double last = Double.NaN, changed, released;
    private float from, target;
    private boolean reserved;

    // 受击耳姿由 hurtTime 驱动，保留原动画的其他骨骼和事件。
    public static synchronized Animation hitBody(Animation source) {
        if (source == null) return null;
        if (source != hitSource) {
            BoneAnimation[] body = Arrays.stream(source.boneAnimations())
                    .filter(b -> !"LeftEar".equals(b.boneName()) && !"RightEar".equals(b.boneName()))
                    .toArray(BoneAnimation[]::new);
            hitBody = new Animation(source.name(), source.length(), source.loopType(), body, source.keyFrames());
            hitSource = source;
        }
        return hitBody;
    }

    public static boolean authored(String action) {
        return action != null && switch (action) {
            case "weary_walk", "slow_walk_earsdown", "slowed_walk_earsdown",
                    "sneaking", "sneak", "sneak_back", "sneak_left", "sneak_right",
                    "pp_walk", "break" -> true;
            default -> false;
        };
    }

    public void reset() {
        last = left.last = right.last = Double.NaN;
    }

    public void apply(GeoBone bone, float health, float maxHealth, boolean override, boolean hurt,
                      double ticks, double resetTime) {
        Ear ear = switch (bone.getName()) {
            case "LeftEar" -> left;
            case "RightEar" -> right;
            default -> null;
        };
        if (ear == null) return;
        sample(health, maxHealth, override, ticks, resetTime).apply(bone);
        if (Double.isFinite(last)) ear.apply(bone, hurt, ticks);
    }

    Fold sample(float health, float maxHealth, boolean override, double ticks, double resetTime) {
        if (!Float.isFinite(health) || !Float.isFinite(maxHealth) || maxHealth <= 0 || !Double.isFinite(ticks)) {
            reset();
            return Fold.NONE;
        }
        float missing = 1 - Math.max(0, Math.min(1, health / maxHealth));
        if (!Double.isFinite(last) || ticks < last || ticks - last > 5) {
            from = target = missing;
            changed = ticks;
            released = Double.NEGATIVE_INFINITY;
        } else if (reserved && !override) {
            released = ticks;
            from = target = missing;
        }
        last = ticks;
        reserved = override;
        if (override) return Fold.NONE;
        if (target != missing) {
            from = amount(ticks);
            target = missing;
            changed = ticks;
        }
        float drop = amount(ticks);
        float recovery = resetTime > 0 ? (float) Math.min(1, (ticks - released) / resetTime) : 1;
        return drop > 0 ? new Fold(drop, recovery) : Fold.NONE;
    }

    private float amount(double ticks) {
        float t = (float) Math.min(1, (ticks - changed) / 4);
        return from + (target - from) * t * t * (3 - 2 * t);
    }

    private static final class Ear {
        private final float hitY, hitZ;
        private double last = Double.NaN, start;
        private boolean wasHurt;
        private float x, y, z, fromX, fromY, fromZ;

        Ear(int side) {
            hitY = (float) Math.toRadians(8 * side);
            hitZ = (float) Math.toRadians(-12 * side);
        }

        void apply(GeoBone bone, boolean hurt, double ticks) {
            if (!Double.isFinite(last) || ticks < last || ticks - last > 5) {
                start = Double.NEGATIVE_INFINITY;
            } else if (hurt != wasHurt) {
                // 从上一帧实际显示的角度出发，连击也能在回落途中接上。
                fromX = x;
                fromY = y;
                fromZ = z;
                start = ticks;
            }
            wasHurt = hurt;
            last = ticks;
            x = hurt ? 0 : bone.getRotX();
            y = hurt ? hitY : bone.getRotY();
            z = hurt ? hitZ : bone.getRotZ();
            float t = (float) ((ticks - start) / (hurt ? 2 : 5));
            if (t < 1) {
                t = t * t * (3 - 2 * t);
                x = fromX + (x - fromX) * t;
                y = fromY + (y - fromY) * t;
                z = fromZ + (z - fromZ) * t;
            }
            if (hurt || t < 1) bone.updateRotation(x, y, z);
        }
    }

    record Fold(float drop, float recovery) {
        public static final Fold NONE = new Fold(0, 1);

        public void apply(GeoBone ear) {
            if (drop <= 0 || recovery <= 0) return;
            float limit = switch (ear.getName()) {
                case "LeftEar" -> LEFT;
                case "RightEar" -> RIGHT;
                default -> 0;
            };
            if (limit == 0) return;
            float z = ear.getRotZ();
            // 旧动作由 Gecko 线性复位，待机抽耳则随剩余血量减幅。
            if (recovery < 1) {
                ear.setRotZ(z + limit * drop * recovery);
            } else {
                ear.updateRotation(ear.getRotX() * (1 - drop), ear.getRotY() * (1 - drop),
                        z + (limit - z) * drop);
            }
        }
    }
}
