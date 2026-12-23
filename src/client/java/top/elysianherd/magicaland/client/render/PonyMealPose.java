package top.elysianherd.magicaland.client.render;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import net.minecraft.world.item.UseAnim;

import static top.elysianherd.magicaland.client.render.PonyCarryMotion.smooth;

/** 吃喝的骨骼和物品共享同一个使用进度。 */
final class PonyMealPose {
    private static final float DEG = (float) (Math.PI / 180);
    private final PonyCarryMotion.Meal meal;
    private final float side;
    private final boolean drinking, wing;
    private float consumed;
    float bite, tilt, shake, ease;
    float neckPitch, headPitch, yaw, roll, headY, neckZ;
    Matrix4f item;
    Vector3f tip;

    PonyMealPose(PonyCarryMotion.Meal meal, boolean left, boolean wing) {
        this.meal = meal;
        this.side = left ? -1 : 1;
        this.wing = wing;
        drinking = meal.action() == UseAnim.DRINK;
        if (drinking) {
            float t = .42f + 1.73f * meal.ticks() / meal.duration() + (meal.completed() ? meal.finish() : 0);
            tilt = smooth(t, .42f, .98f) - smooth(t, 1.93f, wing ? 2.22f : 2.48f);
            shake = pulse(t, .97f, 1.14f, 1.77f, 1.96f) * (float) Math.sin((t - 1.04f) * 2 * Math.PI * 2.45);
            neckPitch = 8.6f * tilt + 1.15f * shake;
            headPitch = 18.1f * tilt + 1.85f * shake;
            yaw = -1.05f * shake * side;
        } else {
            chew();
        }
        ease = 1 - smooth(meal.finish(), .04f, drinking || !meal.completed() ? .31f : .52f);
        neckPitch *= DEG * ease;
        headPitch *= DEG * ease;
        yaw *= DEG * ease;
        roll *= DEG * ease;
        headY *= ease;
        neckZ *= ease;
    }

    private void chew() {
        float ticks = meal.ticks();
        int first = meal.firstBite();
        int count = Math.max(0, (meal.duration() - first + 4) / 4);
        float sway = 0;
        // 每四刻咬一次，主要动嘴边的食物，头颈只跟一点。
        int index = (int) Math.floor((ticks - first + 2) / 4);
        float phase = ticks - first - index * 4;
        if (index >= 0 && index < count) {
            float strength = index == count - 1 ? 1.07f : index % 2 == 0 ? .94f : .65f;
            bite = strength * pulse(phase, -1.65f, 0, .32f, 1.94f);
            if (wing && first == 1 && index == 0) bite *= .35f;
            sway = (index % 2 == 0 ? 1 : -1) * bite;
        }
        float nibbled = index + smooth(phase, -.15f, 1.55f);
        consumed = count == 0 ? 0 : Math.max(0, Math.min(1, nibbled / count));
        float ready = smooth(ticks, 1, Math.min(6, first + 2));
        float gulp = meal.completed() ? pulse(meal.finish(), 0, .15f, .21f, .43f) : 0;
        float release = meal.completed() ? 1 - smooth(meal.finish(), 0, .14f) : 1;
        float settle = meal.completed() ? pulse(meal.finish(), .24f, .37f, .37f, .51f) : 0;
        neckPitch = (-1.05f * ready - .72f * bite) * release + 3.2f * gulp;
        headPitch = (.68f * ready - 2.55f * bite) * release + 5.25f * gulp - 1.25f * settle;
        yaw = -.88f * sway * side;
        roll = -.65f * sway * side;
        headY = -.10f * bite + .18f * gulp;
        neckZ = -.095f * bite;
    }

    void locate(Matrix4f head, Matrix4f pocket, boolean remainder) {
        if (drinking) bottle(head, pocket);
        else food(head, pocket, remainder);
    }

    private void food(Matrix4f head, Matrix4f pocket, boolean remainder) {
        float size = 1 - .42f * consumed;
        float shrink = size * (1 - smooth(meal.ticks(), meal.duration() - 1.75f, meal.duration()));
        Vector3f center = new Vector3f(0, 22.12f - 1.15f * size + .22f * bite,
                -11.04f - 1.09f * size + .29f * bite + .23f * consumed);
        if (!wing) center.add(0, .21f * consumed, .27f * consumed);
        head.transformPosition(center);
        float reach = meal.reach();
        if (wing) {
            float back = 1 - bite;
            center.add(side * (.20f + .28f * back), .02f - .28f * back, .18f - .33f * back);
            float lift = (float) Math.sin(Math.PI * reach);
            center.lerp(new Vector3f(side * 8.66f, 18.98f, -9.02f), 1 - reach)
                    .add(side * .85f * lift, -.38f * lift, -2.42f * lift);
            float drop = meal.completed() ? pulse(meal.finish(), 0, .09f, .09f, .235f) : 0;
            tip = new Vector3f(center).add(side * (.88f * size - .91f - .12f * bite + 1.34f * drop),
                    -1.11f * size - .27f - 1.1f * drop, -.14f - .32f * reach - 1.36f * drop - .28f * consumed);
        }
        if (remainder && meal.completed()) {
            item = pocket;
            return;
        }
        Quaternionf rotation = head.getUnnormalizedRotation(new Quaternionf())
                .rotateY(side * (-53 - 3 * bite) * DEG).rotateZ(side * (-10 + 5 * bite) * DEG);
        item = new Matrix4f().translationRotateScale(center, rotation, new Vector3f(.43f * Math.max(.05f, shrink)));
        returnToPocket(pocket);
    }

    private void returnToPocket(Matrix4f pocket) {
        float amount = wing ? meal.open() : 1 - smooth(meal.finish(), 0, .27f);
        if (amount >= 1) return;
        item = PonyCarryPose.blend(pocket, item, amount);
        if (wing) item.translateLocal(side * .69f * (float) Math.sin(Math.PI * amount), 0, 0);
    }

    private void bottle(Matrix4f head, Matrix4f pocket) {
        float reach = wing ? meal.reach() : 1;
        Vector3f lip = head.transformPosition(new Vector3f(0, 22.03f, -11.1f));
        float lift = (float) Math.sin(Math.PI * reach);
        lip.lerp(new Vector3f(8.62f * side, 21.81f, -8.75f), 1 - reach)
                .add(.61f * side * lift, .20f * lift, -2.25f * lift);
        Quaternionf rotation = head.getUnnormalizedRotation(new Quaternionf())
                .rotateX((16 * reach + 87 * tilt + 3.4f * shake) * DEG);
        if (wing) {
            tip = rotation.transform(new Vector3f(0, -3.53f, 0)).add(lip)
                    .add(side * (.24f + .055f * reach - .32f * tilt + 1.9f * tilt * (1 - tilt)),
                            -1.13f + .38f * tilt, -.26f - .31f * reach - .57f * tilt);
        }
        Vector3f center = rotation.transform(new Vector3f(0, -3, 0)).add(lip);
        rotation.rotateY(side * (-90 + (38 - 45 * tilt) * reach) * DEG);
        item = new Matrix4f().translationRotateScale(center, rotation, new Vector3f(.42f));
        returnToPocket(pocket);
    }

    private static float pulse(float t, float a, float b, float c, float d) {
        return smooth(t, a, b) - smooth(t, c, d);
    }
}
