package top.elysianherd.magicaland.client.animation;

import top.elysianherd.magicaland.animation.FoodReaction;

/** 事件用游戏刻计时，动画采样用秒。 */
final class ReactionMotion {
    private static final int NONE = -10000;
    private static final int RECOVERY_TICKS = 20;
    static final double SWAY_CYCLE = 2.7;
    private static final float[] STRENGTH = {1.09f, .83f, .96f, .74f, 1.06f, .86f, 1.03f};
    private int meal = NONE, cleared = NONE, hiccup = NONE, count;
    private int magic = NONE, handled = NONE;
    private boolean fish;
    private int legacyEnd = Integer.MAX_VALUE;
    private LocalMeal local;

    private int hit = NONE, takeoff = NONE, landed = NONE, resumed = NONE;
    private boolean launched, airborne, heavy;
    private String direction;
    private double facing;

    // 未安装新版模组的服务端只向食用者同步原版效果。
    private static final class LocalMeal {
        int pending = NONE;
        boolean puffer, serverHiccups;
        int poison, nausea, hunger, rotten;
        int oldPoison, oldNausea, oldHunger;
        float previousHealth;
    }

    void swallow(boolean puffer, int tick, float health, int poison, int nausea, int hunger) {
        if (local == null) local = new LocalMeal();
        legacyEnd = Integer.MAX_VALUE;
        local.pending = tick;
        local.puffer = puffer;
        local.oldPoison = poison;
        local.oldNausea = nausea;
        local.oldHunger = hunger;
        local.previousHealth = health;
        if (puffer) local.serverHiccups = false;
    }

    boolean watchingEffects() { return local != null; }

    // 进食后只跟踪这次新增的时长，其他来源刷新同级效果时结束跟踪。
    private static int remaining(int current, int tracked, int before, boolean eating) {
        return current <= tracked || eating && current > before ? current : 0;
    }

    void effects(int tick, float health, int poison, int nausea, int fishHunger, int rottenHunger) {
        var f = local;
        if (f == null) return;
        boolean pending = tick - f.pending <= 5;
        boolean puffer = pending && f.puffer;
        f.poison = remaining(poison, f.poison, f.oldPoison, puffer);
        f.nausea = remaining(nausea, f.nausea, f.oldNausea, puffer);
        f.hunger = remaining(fishHunger, f.hunger, f.oldHunger, puffer);
        f.rotten = remaining(rottenHunger, f.rotten, f.oldHunger, pending && !f.puffer);
        if (f.poison > 0 || f.nausea > 0 || f.hunger > 0) startMeal(true, tick);
        else if (f.rotten > 0) startMeal(false, tick);
        else clearMeal(tick);
        if (f.poison > 0 && !f.serverHiccups && tick - magic <= 2 && health < f.previousHealth && health > 0)
            hiccup(tick);
        f.previousHealth = health;
        if (!pending && (cleared != NONE || meal == NONE)) local = null;
    }

    void receive(FoodReaction event, int tick) {
        if (event == FoodReaction.HICCUP) {
            if (local != null) local.serverHiccups = true;
            if (tick != hiccup) hiccup(tick);
            return;
        }
        local = null;
        legacyEnd = Integer.MAX_VALUE;
        if (event == FoodReaction.CLEAR) clearMeal(tick);
        else startMeal(event == FoodReaction.PUFFER, tick);
    }

    void legacy(FoodReaction event, int tick, boolean self) {
        if (self && local != null && event != FoodReaction.HICCUP) {
            if (event == FoodReaction.PUFFER) local.serverHiccups = true;
            return;
        }
        receive(event, tick);
        // 旧服缺少腐肉的结束通知，旁观者只能按原版时长估算。
        if (event == FoodReaction.ROTTEN || event == FoodReaction.PUFFER)
            legacyEnd = tick + (fish ? 1200 : 600);
    }

    private void startMeal(boolean puffer, int tick) {
        if (meal != NONE && cleared == NONE && fish == puffer) return;
        meal = tick;
        fish = puffer;
        cleared = NONE;
        if (tick - hiccup > 11) count = 0;
    }

    private void clearMeal(int tick) {
        if (meal != NONE && cleared == NONE) {
            if (tick < hitEnd() || tick - meal < 3) meal = NONE;
            else cleared = tick;
        }
        if (local == null) magic = NONE;
    }

    boolean poison(int tick) {
        if (!(fish && meal != NONE && cleared == NONE)
                && !(local != null && local.puffer && tick - local.pending <= 5)) return false;
        magic = handled = tick;
        return true;
    }

    private void hiccup(int tick) {
        hiccup = handled = tick;
        magic = NONE;
        count++;
    }

    void interrupt() {
        magic = handled = hit = NONE;
    }

    void impact(int tick, float yaw, double x, double z, boolean ground) {
        if (cleared != NONE) meal = NONE;
        hit = handled = tick;
        facing = Math.toRadians(yaw);
        direction = side(x, z);
        launched = ground;
        airborne = heavy = false;
        takeoff = landed = NONE;
    }

    private String side(double x, double z) {
        double left = x * Math.cos(facing) + z * Math.sin(facing);
        double front = z * Math.cos(facing) - x * Math.sin(facing);
        return Math.abs(front) >= Math.abs(left) ? (front >= 0 ? "front" : "back") : (left > 0 ? "left" : "right");
    }

    void velocity(int tick, double x, double z) {
        if (tick - hit > 3) return;
        double speed = Math.hypot(x, z);
        if (speed > .18) direction = side(-x, -z);
        heavy |= speed >= .85;
    }

    void update(int tick, boolean ground, double dy) {
        if (tick >= legacyEnd) clearMeal(tick);
        if (!launched || tick - hit > 34) return;
        if (!airborne && tick - hit <= 3 && !ground && dy > .01) {
            airborne = true;
            takeoff = tick;
        }
        if (airborne && landed == NONE && ground) landed = tick;
        if (!ground && (landed != NONE || tick - hit > 13 || tick - hit > 3 && !airborne)) {
            hit = NONE;
            resumed = tick;
        }
    }

    boolean knockedBack(int tick) {
        return launched && tick - hit <= 13 && landed == NONE && airborne;
    }

    float knockbackYaw(int tick) {
        return knockedBack(tick) ? (float) Math.toDegrees(facing) : Float.NaN;
    }

    boolean handlesDamage(int tick) {
        return tick - handled <= 11;
    }

    boolean active(int tick) {
        return tick < hitEnd() || tick - hiccup < 11 || mealActive(tick);
    }

    private int hitEnd() { return hit + (airborne ? 34 : 12); }

    private boolean mealActive(double tick) {
        return meal != NONE && (cleared == NONE || tick - cleared < RECOVERY_TICKS);
    }

    boolean flash(double tick) {
        return tick - hit < 3 || tick - hiccup < 3;
    }

    boolean finished(int tick) {
        return !active(tick) && !handlesDamage(tick) && local == null;
    }

    Sample sample(double tick) {
        double dt = (tick - hiccup) / 20;
        int beat = dt < .54 ? (count - 1) % STRENGTH.length + 1 : 0;
        double age = tick - hit;
        if (tick < hitEnd()) {
            double land = heavy ? .55 : .5;
            double t = age / 20;
            if (landed != NONE) {
                double contact = (landed - hit) / 20d;
                double start = Math.min(land, contact);
                t = start + (tick - landed) / 20 + (land - start) * ramp(tick - landed, 0, 3);
            } else if (airborne) t = Math.min(t, land);
            float weight = ramp(age, 0, 1.25) * (1 - (airborne ? ramp(age, 26, 34) : ramp(age, 6, 12)));
            return new Sample((heavy ? "hit_heavy_" : "hit_") + direction, t, land, airborne, weight, 0, dt, beat,
                    airborne ? ramp(tick - takeoff, 0, 1) : 0, -1);
        }
        if (!mealActive(tick) && beat == 0) return null;
        double elapsed = tick - meal;
        double t = .55 + elapsed / 20;
        float weight = ramp(elapsed, 0, 3) * ramp(tick - Math.max(hitEnd(), resumed), 0, 5);
        // 两套动作共享中段，咽下和打嗝只由事件触发。
        if (t >= 4.5) t = 1.8 + (t - 4.5) % SWAY_CYCLE;
        float mix = ramp(t, 3.9, 4.5);
        double recovery = cleared == NONE || meal == NONE ? -1 : (tick - cleared) / RECOVERY_TICKS;
        if (recovery >= 0) weight *= 1 - ramp(recovery, 0, .4);
        if (meal == NONE) weight = 0;
        return new Sample(fish || meal == NONE ? "food_puffer" : "food_rotten", t, 0, false, weight, mix, dt, beat, 1, recovery);
    }

    record Sample(String clip, double time, double land, boolean lift, float weight,
                  float crossFade, double hiccup, int beat, float bodyWeight, double recovery) {
        boolean hit() { return land > 0; }
        float strength() { return beat == 0 ? 0 : STRENGTH[beat - 1]; }
        float shakeWeight() { return hold(recovery, 0, .22, .74, 1); }

        ClientReactions.Frame eyes() {
            if (hit()) {
                double ache = hold(time, .015, .175, land + .22, land + .874);
                double reach = pulse(time, land - .235, land - .076, land + .091);
                double side = clip.endsWith("left") ? 1 : clip.endsWith("right") ? -1 : 0;
                float x = (float) (.053 * ache - .062 * side * reach);
                float y = (float) (-.212 * ache + .061 * pulse(time, land + .251, land + .366, land + .625));
                boolean shut = time < (land > .5 ? .321 : .248) || lift && time >= land - .016 && time < land + .195;
                String face = shut ? "scrunched" : lift && time >= land + .195 && time < land + .247 ? "closed" : "normal";
                return new ClientReactions.Frame(face, .079f + x, y, 1, -.079f + x, y, 1);
            }
            boolean fish = clip.equals("food_puffer");
            String face = "normal";
            if (recovery >= .05) {
                if (recovery < .1 || recovery >= .76 && recovery < .85) face = "half";
                else if (recovery < .76) face = "closed";
            } else if (!fish && weight > .05f) {
                face = time < 1.37 ? "half" : time < 1.56 ? "scrunched" : time < 1.69 ? "closed"
                        : time < 3.42 ? "sad_down" : time < 3.56 || time >= 4.38 ? "closed" : "sad";
            } else if (hiccup < .069 && (beat == 2 || beat == 5 || beat == 7)) face = "closed";
            var left = pupil(1, fish);
            var right = pupil(-1, fish);
            return new ClientReactions.Frame(face, left.x, left.y, left.size, right.x, right.y, right.size);
        }

        private Pupil pupil(int d, boolean fish) {
            var from = pupil(d, fish, time);
            if (crossFade == 0) return from;
            var to = pupil(d, fish, time - SWAY_CYCLE);
            return new Pupil(from.x + (to.x - from.x) * crossFade, from.y + (to.y - from.y) * crossFade,
                    from.size + (to.size - from.size) * crossFade);
        }

        private Pupil pupil(int d, boolean fish, double time) {
            double pop = strength() * pulse(hiccup, 0, .073, .218);
            double tip = strength() * pulse(hiccup, 0, .056, .179);
            double turn = Math.PI * 2 * (time - .66) / 1.84 + .23 * Math.sin(3.49 * time - .92);
            double woozy = weight * hold(time, .41, .984, 4.64, 5.16);
            double sway = weight * hold(time, .511, 1.21, 4.54, 5.076) * Math.sin((time - .61) * 2.31 - .32);
            double split = fish ? weight * ramp(time, .53 + d * .028, .847 + d * .047) : 0;
            double size = 1 - .322 * split - .052 * tip - .045 * woozy;
            double x = d * (1.085 * split + .094 * (1 - split)) + .057 * sway
                    + .089 * split * Math.sin(2.21 * time + d * 1.52);
            double y = -.132 * woozy + .112 * woozy * (1 - .25 * pop) * Math.sin(turn)
                    + split * (.376 * d + .084 * Math.sin(2.9 * time + d)) + .104 * tip;
            double offset = d < 0 ? .2 * (1 - size) : 0;
            return new Pupil((float) (x - offset), (float) (y - offset), (float) size);
        }
    }

    private record Pupil(float x, float y, float size) {}

    static float ramp(double t, double a, double b) {
        return PonyDirectionalGait.smooth((float) ((t - a) / (b - a)));
    }

    private static double pulse(double t, double a, double b, double c) {
        return ramp(t, a, b) * (1 - ramp(t, b, c));
    }

    private static float hold(double t, double a, double b, double c, double d) {
        return ramp(t, a, b) * (1 - ramp(t, c, d));
    }
}
