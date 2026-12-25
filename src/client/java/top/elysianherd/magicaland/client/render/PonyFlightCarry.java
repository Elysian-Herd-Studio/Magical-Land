package top.elysianherd.magicaland.client.render;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.UseAnim;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;

import static top.elysianherd.magicaland.client.render.PonyCarryMotion.smooth;
import static top.elysianherd.magicaland.client.render.PonyCarryPose.bone;
import static top.elysianherd.magicaland.client.render.PonyCarryPose.rotation;

/** 前蹄、嘴和物品共用 Body 空间的接触点，飞行位移由玩家和身体动画提供。 */
final class PonyFlightCarry {
    private static final float DEG = (float) (Math.PI / 180);
    private static final float FLAT = .45f, BLOCK = 2.5f / 16, SCOPE = FLAT * 1.6f;
    final Matrix4f neck, head, item;
    final float scope;
    final boolean left;
    private final PonyFlightLegs legs;
    private final PonyCarryLeg releasing;
    private final boolean spareOccupied;

    PonyFlightCarry(PonyHeldItems.Frame frame, PonyCarryMotion.Meal meal, GeoBone n, GeoBone h,
                    float flightPitch, float wave, float nod, double tick, float v, float lift, boolean flat,
                    PonySprintCarry.Pose sprint) {
        var stack = frame.airItem();
        left = (frame.airHand() == InteractionHand.MAIN_HAND) == frame.mainLeft();
        spareOccupied = frame.supports(!left);
        if (stack.is(Items.SPYGLASS)) {
            releasing = null;
            scope = lift;
            float angle = 1.55f + .9f * (float) Math.sin(tick * .2);
            float flap = Math.max(-2.1f, Math.min(3.1f, 8 - flightPitch / DEG));
            float reach = frame.wings() ? 12 + .25f * flap : 18;
            float drop = frame.wings() ? -.13f : 0;
            float look = smooth(scope, .065f, 1);
            var targetNeck = new Vector3f(-reach * DEG, 0, 0);
            var targetHead = new Vector3f((reach - angle) * DEG, 0, 0);
            var raised = bone(new Matrix4f(), n, targetNeck, drop, 0);
            var eye = bone(raised, h, targetHead, 0, 0)
                    .transformPosition(new Vector3f(left ? -1.38f : 1.38f, 25.57f, -9.60f));
            neck = bone(new Matrix4f(), n, rotation(n).lerp(targetNeck, look), drop * look, 0);
            head = bone(neck, h, rotation(h).lerp(targetHead, look), 0, 0);
            legs = PonyFlightLegs.scope(frame.wings(), wave, left, scope, angle, SCOPE, eye);
            // NONE 使用原版手持镜筒，目镜在中心上方 5.5 像素。
            item = new Matrix4f().translation(legs.center()).rotateX(-scope * angle * DEG)
                    .translate(0, 0, -5.5f * SCOPE).rotateX(90 * DEG).scale(SCOPE);
            return;
        }

        scope = 0;
        boolean feeding = meal.hand() != null;
        boolean drink = meal.action() == UseAnim.DRINK;
        var eating = feeding ? new PonyMealPose(meal, left, false) : null;
        float catchAt = smooth(v, .43f, .75f) * (1 - smooth(v, .83f, 1.22f));
        float reach = smooth(v, .34f, .575f);
        float u = feeding ? meal.flightLift() : smooth(v, .37f, .735f) * (1 - smooth(v, .84f, 1.28f));
        float weight = sprint.weight(), dash = sprint.dash();
        float align = (feeding ? u : catchAt) * (1 - weight);
        u += (sprint.lift() - u) * weight;
        var nr = rotation(n).lerp(new Vector3f(8.06f * DEG, 0, 0), align);
        var hr = rotation(h).lerp(new Vector3f(-11.02f * DEG, 0, 0), align);
        // 交接时将嘴对准蹄间，咬稳后再跟随视线。
        if (sprint.nod() > 0) {
            float neckAngle = 4.56f * (1 - dash) - 16 * dash;
            float headAngle = -9.12f * (1 - dash) + .5f * dash;
            nr.lerp(new Vector3f(neckAngle * DEG, 0, 0), sprint.nod());
            hr.lerp(new Vector3f(headAngle * DEG, 0, 0), sprint.nod());
        }
        hr.x += 3 * dash * weight * DEG;
        float dip = frame.transfer().dip(), side = frame.transfer().left() ? 1 : -1;
        if (dip > 0) {
            nr.lerp(new Vector3f(-8, side * 9, 0).mul(DEG), dip);
            hr.lerp(new Vector3f(-3, side * 9, -side).mul(DEG), dip);
        }
        if (feeding) {
            nr.x += eating.neckPitch;
            hr.add(eating.headPitch, eating.yaw, eating.roll);
        }
        neck = bone(new Matrix4f(), n, nr, 0, feeding ? eating.neckZ : 0);
        head = bone(neck, h, hr, feeding ? eating.headY : 0, 0);
        if (nod != 0 && !feeding) head.translate(0, 22.5f, -4.5f).rotateX(-nod * DEG).translate(0, -22.5f, 4.5f);
        float tilt = drink ? eating.tilt * eating.ease : 0;
        float shake = drink ? eating.shake * eating.ease : 0;
        Vector3f lip = drink ? head.transformPosition(new Vector3f(0, 22.20f, -10.92f)) : null;
        float half = flat ? .225f : 1.25f;
        if (stack.isEmpty()) half += (.562f - half) * (1 - u); // 吃完后收回到原肩宽。
        legs = new PonyFlightLegs(frame.wings(), wave, u, half, 0,
                tilt + .044f * shake, reach, drink ? lip.x * smooth(u, .75f, 1) : 0, 1.12f * catchAt * (1 - weight), sprint);
        var transfer = frame.transfer();
        if (transfer.lock() > 0) {
            String arm = transfer.left() ? "L" : "R";
            var mouth = head.transformPosition(new Vector3f(0, 20.52f, -12.52f));
            releasing = new PonyCarryLeg(transfer.left(), legs.transform(arm + "ForeLeg"),
                    legs.transform(arm + "FrontCalf"), legs.transform(arm + "FrontHoof"), mouth,
                    transfer.raise(), transfer.dip(), transfer.lock(), transfer.release());
        } else releasing = null;
        if (stack.isEmpty()) {
            item = null;
            return;
        }
        if (weight == 1) {
            item = sprintItem(stack, flat, sprint, u);
            return;
        }
        Matrix4f heldItem;
        if (v < 1.28f) {
            Vector3f mouth = head.transformPosition(new Vector3f(0, 21.23f, flat ? -12.43f : -11.79f));
            var center = mouth.lerp(gripCenter(flat, u), hoofProgress(v));
            var held = flat ? sprite(stack, center, 10 * u, FLAT) : block(center);
            float sign = left ? -1 : 1;
            boolean wing = (flat && frame.wings()) || frame.wingBlock(flat);
            Matrix4f origin = !wing ? PonyCarryPose.mouthItem(head, sign, flat)
                    : flat ? PonyCarryPose.wingItem(stack, sign) : PonyCarryPose.wingBlock(frame.player(), sign);
            if (releasing != null && frame.transfer().weight() > 0)
                origin = PonyCarryPose.blend(origin, PonyCarryPose.hoofItem(releasing, sign, flat), frame.transfer().weight());
            float progress = wing ? wingProgress(v) : smooth(v, .34f, .59f);
            heldItem = wing ? PonyCarryPose.wingPass(origin, held, progress, sign) : PonyCarryPose.blend(origin, held, progress);
        } else if (!flat) {
            heldItem = block(new Vector3f(legs.center()).add(0, -1.42f, -.54f));
        } else {
            var center = new Vector3f(legs.center()).add(0, -1.95f + 3.89f * u, -.95f + .85f * u);
            if (drink) {
                float angle = u * (16 + 76 * tilt + 2.3f * shake);
                var rim = new Vector3f(0, (bottle(stack) ? 9 : 6) * FLAT - .12f, 0).rotateX(angle * DEG);
                center.lerp(lip.sub(rim), smooth(u, .80f, 1));
                heldItem = sprite(stack, center, angle, FLAT);
            } else {
                float bite = feeding ? eating.bite * eating.ease : 0;
                center.add(0, 1.105f * u - .21f * bite, .39f * u + .065f * bite);
                float size = 1 - (feeding ? smooth(meal.ticks(), meal.duration() - 1.74f, meal.duration())
                        * (1 - smooth(meal.finish(), .38f, .58f)) : 0);
                heldItem = size < .01f ? null : sprite(stack, center, 10 * u, FLAT * size);
            }
        }
        item = weight > 0 && heldItem != null
                ? PonyCarryPose.blend(heldItem, sprintItem(stack, flat, sprint, u), weight) : heldItem;
    }

    // 胸口仰起时，夹物的双蹄和物品一起绕肩下垂。送到嘴边或眼前时交还接触点求解。
    void hang(float pitch, float pass, PonyCarryMotion.Meal meal) {
        if (item == null || releasing != null) return;
        float hold = smooth(pass, .84f, 1.28f) * (1 - scope);
        if (meal.hand() != null) hold *= 1 - meal.flightLift();
        float angle = -Math.clamp(pitch * .62f, 0, 38 * DEG) * hold;
        if (angle == 0) return;
        var turn = new Matrix4f().translation(0, 13, -4).rotateX(angle).translate(0, -13, 4);
        legs.rotate(turn);
        item.mulLocal(turn);
    }

    static float wingProgress(float pass) { return smooth(pass, .34f, .61f); }
    static float hoofProgress(float pass) { return smooth(pass, .764f, .873f); }

    private Vector3f gripCenter(boolean flat, float u) {
        return new Vector3f(legs.center()).add(0, flat ? -1.95f + 4.995f * u : -1.42f + 3.67f * u,
                flat ? -.95f + 1.24f * u : -.54f + .26f * u);
    }

    private Matrix4f sprintItem(ItemStack stack, boolean flat, PonySprintCarry.Pose sprint, float u) {
        return sprintItem(stack, head, flat, gripCenter(flat, u), u, sprint.bite(), sprint.turn());
    }

    static Matrix4f bittenItem(ItemStack stack, Matrix4f head, boolean flat) {
        return sprintItem(stack, head, flat, new Vector3f(), 1, 1, 1);
    }

    private static Matrix4f sprintItem(ItemStack stack, Matrix4f head, boolean flat, Vector3f center, float u,
                                       float bite, float turn) {
        float scale = flat ? FLAT - .03f * turn : (2.5f + .95f * turn) / 16;
        var rotation = new Quaternionf().rotationX(flat ? 10 * u * DEG : 0);
        if (bite > 0) rotation.slerp(head.getUnnormalizedRotation(new Quaternionf()).normalize(), bite);
        var pose = new Matrix4f().rotation(rotation)
                .rotateY((flat ? 90 + 62 * turn : -7 * turn) * DEG)
                .rotateX((flat ? -3 : 3) * turn * DEG).scale(scale);
        if (bite > 0) {
            var lip = head.transformPosition(new Vector3f(0, 22.26f, -10.64f));
            var contact = flat ? new Vector3f(-2.76f, 3.88f, 0) : new Vector3f(0, .46f * 16, .36f * 16);
            center.lerp(lip.sub(pose.transformDirection(contact)), bite);
        }
        pose.setTranslation(center);
        return flat ? offsetSprite(stack, pose) : pose;
    }

    private static boolean bottle(ItemStack stack) {
        return stack.is(Items.GLASS_BOTTLE) || stack.is(Items.POTION) || stack.is(Items.HONEY_BOTTLE);
    }

    private static Matrix4f sprite(ItemStack stack, Vector3f center, float angle, float scale) {
        var pose = new Matrix4f().translation(center).rotateX(angle * DEG).rotateY(90 * DEG).scale(scale);
        return offsetSprite(stack, pose);
    }

    private static Matrix4f offsetSprite(ItemStack stack, Matrix4f pose) {
        if (bottle(stack)) pose.translate(-.5f, 3, 0);
        if (stack.is(Items.MILK_BUCKET) || stack.is(Items.BUCKET)) pose.translate(0, -1, 0);
        if (stack.is(Items.APPLE) || stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE))
            pose.translate(0, .5f, 0);
        return pose;
    }

    private static Matrix4f block(Vector3f center) {
        return new Matrix4f().translation(center).scale(BLOCK);
    }

    Matrix4f transform(String name, boolean firstPerson) {
        if (spareOccupied && name.startsWith(left ? "R" : "L")) return null;
        Matrix4f release = releasing == null ? null : releasing.transform(name, firstPerson);
        return release == null ? legs.transform(name) : release;
    }
}
