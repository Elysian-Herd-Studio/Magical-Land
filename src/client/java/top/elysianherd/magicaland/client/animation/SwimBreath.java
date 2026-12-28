package top.elysianherd.magicaland.client.animation;

import java.util.Map;

import static top.elysianherd.magicaland.client.emote.EmoteMotion.smooth;

/** 缺氧反应叠在当前泳姿上。空气恢复时，视线跟回玩家此刻的方向。 */
final class SwimBreath {
    private static final float RAD = (float) (Math.PI / 180);
    private float stress, previous, wild, previousWild, relief, lastLook, look;
    private int anxious, panic, empty, recovery = 100;
    private boolean submerged;
    private static final int RECOIL_TICKS = 11;
    private int pending, recoil = RECOIL_TICKS, surfaced = 3;
    private float beforeDamage;

    // 伤害来源先于血量同步。吸收掉的溺水伤害不触发抽动。
    void damage(boolean drowning, float health) {
        pending = drowning && submerged ? 4 : 0;
        beforeDamage = health;
    }

    void observeHealth(float health) {
        if (pending == 0) return;
        pending--;
        if (health > 0 && health < beforeDamage) {
            pending = 0;
            recoil = 0;
            surfaced = -1;
        }
    }

    void tick(boolean under, float air) {
        if (recoiling()) {
            recoil++;
            if (!under || surfaced >= 0) surfaced++;
        }
        if (!under) pending = 0;
        lastLook = look;
        previous = stress;
        previousWild = wild;
        if (!under && submerged) {
            relief = stress;
            recovery = 0;
        } else if (under) recovery = 100;
        else recovery++;
        submerged = under;
        anxious = under && air <= .5f ? anxious + 1 : 0;
        panic = under && air <= .2f ? panic + 1 : 0;
        empty = under && air <= 0 ? empty + 1 : 0;
        float goal = empty > 0 ? 1 : panic > 0 ? .79f : anxious > 0 ? .29f : 0;
        stress += (goal - stress) * .23f;
        wild += ((empty > 0 ? 1 : 0) - wild) * (empty > 0 ? .24f : .15f);
        look = Math.max(lastLook * .63f, target(1, 0));
    }

    boolean recoiling() { return recoil < RECOIL_TICKS && surfaced < 3; }

    float recoilTime(float partial) { return recoil + partial; }

    float recoilWeight(float partial) {
        return 1 - smooth((surfaced + partial) / 3);
    }

    int bubbles(boolean reduced) {
        if (!submerged || surfaced >= 0) return 0;
        return switch (recoil) {
            case 1 -> reduced ? 4 : 9;
            case 2 -> reduced ? 2 : 6;
            case 3 -> reduced ? 1 : 3;
            case 4 -> reduced ? 1 : 2;
            default -> 0;
        };
    }

    private float scan(float partial, float lead) {
        float actual = target(partial, lead);
        return Math.max(actual, mix(lastLook, look, partial) * (lead == 0 ? 1 : .63f));
    }

    private float target(float partial, float lead) {
        if (anxious == 0) return 0;
        double age = panic > 0 ? (panic - 1 + partial) % 52 : (anxious - 1 + partial) % 106;
        double t = age + lead;
        float look = panic > 0 ? window(t, 6, 11, 19, 26) + .78f * window(t, 31, 35, 38, 44)
                : .73f * window(t, 11, 16, 23, 35);
        return look * (1 - mix(previousWild, wild, partial));
    }

    private static float window(double t, int a, int b, int c, int d) {
        return smooth((t - a) / (b - a)) - smooth((t - c) / (d - c));
    }

    static float bump(double t) {
        if (t <= 0 || t >= 1) return 0;
        double v = 4 * t * (1 - t);
        return (float) (v * v);
    }

    private float gasp(double t) {
        return relief * (bump(t / 12) - .54f * bump((t - 12) / 11) + .35f * bump((t - 23) / 10));
    }

    private float cough(double t) {
        return relief * (bump((t - 27) / 7.7) + .63f * bump((t - 35.4) / 6.4));
    }

    boolean blink(float partial) {
        float t = recovery + partial;
        return relief > .38f && (t > 2 && t < 9 || cough(t) > .26f);
    }

    float follow(float partial) {
        return 1 - Math.min(1, scan(partial, 0) + .72f * mix(previousWild, wild, partial)
                + Math.abs(gasp(recovery + partial)) + cough(recovery + partial));
    }

    float urgency() { return stress; }

    void apply(Map<String, float[]> pose, double age, float partial, boolean automatic) {
        if (stress < .0001f && wild < .0001f && recovery > 44) return;
        float fear = mix(previous, stress, partial), spread = mix(previousWild, wild, partial);
        float t = recovery + partial;
        float up = scan(partial, 0);
        double phase = (empty - 1 + partial) % 17;
        float gulp = .36f * spread * bump(phase / 11.5);
        float breath = gasp(t), cough = cough(t);
        float roll = 2.19f * up + spread * (5.1f + 2.9f * (float) Math.sin(age * .098)
                + .45f * (float) Math.sin(age * .77)) + 1.86f * fear * (float) Math.sin(age * .38);
        var body = pose.get("Body");
        var neck = pose.get("Neck");
        var head = pose.get("Head");
        if (body == null || neck == null || head == null) return;
        float pitch = -4.1f * scan(partial, -2) - 4.07f * gulp - 5.2f * gasp(t - 1.8) + 3.4f * cough(t - 1.1);
        float throat = -6.36f * scan(partial, -.8f) - 4.6f * gulp + 4 * gasp(t - 1.76) + 4.22f * cough(t - .4);
        float chin = -20.9f * up - 7.56f * gulp + 4.21f * spread * bump((phase - 3.84) / 11.5)
                - 17.1f * breath + 14 * cough;
        body[0] -= RAD * pitch;
        body[2] += RAD * roll;
        body[4] += 1.61f * gasp(t - .44) - .56f * cough(t - 1.4) + .19f * up;
        body[7] += .016f * breath - .021f * cough - .013f * gulp;
        neck[0] -= RAD * throat;
        neck[2] -= RAD * .28f * roll;
        neck[4] += .37f * up;
        head[4] += .32f * spread;
        neck[5] -= .3f * up;
        head[0] -= RAD * (chin - pitch - throat);
        head[2] += RAD * (-.59f * roll - 4.96f * up + 8.7f * spread + 4.71f * gulp);
        head[4] += .2f * up;
        for (int side = 1; side >= -1; side -= 2) {
            float fold = 20.7f * fear - 14 * scan(partial, -2.4f) + 9 * gulp - 9.4f * gasp(t - 2) + 10 * cough(t - 2);
            var ear = pose.get(side == 1 ? "LeftEar" : "RightEar");
            if (ear != null) {
                ear[0] += RAD * .82f * fold;
                ear[1] += RAD * .41f * side * fold;
                ear[2] += RAD * .85f * side * fold;
            }
            var eye = pose.get(side == 1 ? "leye" : "reye");
            if (!automatic || eye == null) continue;
            float size = 1 - .28f * fear - .105f * spread - .095f * scan(partial, 2.2f);
            float pivot = side < 0 ? .2f * (1 - size) : 0;
            eye[3] += side * (.185f * fear + .9f * spread + .16f * up) - pivot
                    + .09f * spread * (float) Math.sin(age * .098 + 1.62 * side);
            eye[4] += .37f * scan(partial, 2.54f) - .154f * scan(partial, -3.1f) - pivot
                    + spread * (.41f * side + .18f * (float) Math.sin(age * .098 + .77 * side));
            eye[6] *= size;
            eye[7] *= size;
        }
    }

    private static float mix(float a, float b, float f) { return a + (b - a) * f; }
}
