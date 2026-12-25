package top.elysianherd.magicaland.client.render;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.item.ItemStack;
import software.bernie.geckolib.cache.object.GeoBone;
import top.elysianherd.magicaland.client.animation.ShieldClips;
import java.util.HashMap;
import java.util.Map;

import static java.lang.Math.*;
import static top.elysianherd.magicaland.client.render.ShieldStride.*;

final class ShieldPose implements ShieldLegs.Sink {
    private final Map<String, Joint> joints = new HashMap<>(48);
    private final boolean wings;
    final boolean left;
    final double weight, gaze;
    final boolean blink;
    private final double t, hitTime, rise, pitch, support;

    static double weight(double time) {
        return ramp(time, .27, .49) - ramp(time, 3.04, 3.44);
    }

    private static double pulse(double t, double a, double b, double c) {
        return ramp(t, a, b) * (1 - ramp(t, b, c));
    }

    private static double counter(double t) {
        return pulse(t, 1.445, 1.565, 1.88) - .138 * pulse(t, 1.69, 1.9, 2.165);
    }

    private double plant(double t) {
        return wings ? ramp(t, .346, .762) - ramp(t, 2.52, 3.094)
                : ramp(t, .337, .833) - ramp(t, 2.51, 3.18);
    }

    private double brace(double t) {
        return plant(t) + (wings ? .054 * pulse(t, .605, .778, .995) - .05 * pulse(t, 2.94, 3.131, 3.345)
                : .034 * pulse(t, .598, .815, 1.046) - .029 * pulse(t, 2.97, 3.176, 3.466));
    }

    ShieldMotion.Frame shield(AbstractClientPlayerEntity player, ItemStack stack) {
        double open = ramp(t, .349, .644) - ramp(t, 2.51, 3.153);
        double sweep = pulse(t, .322, .438, .653) + .82 * pulse(t, 2.48, 2.914, 3.145);
        double settle = pulse(t, .548, .677, .896) - .28 * pulse(t, .745, .906, 1.097);
        double impact = pulse(hitTime, 1.42, 1.502, 1.71) - .32 * pulse(hitTime, 1.58, 1.733, 1.98);
        return new ShieldMotion.Frame(player, stack, left, wings, open, sweep, settle, impact, rise, pitch);
    }

    ShieldPose(boolean wings, boolean left, double t, double h, double breath, double turnLook,
               double eye, double viewPitch, Step a, Step b, double partial, double support, ShieldJump jump) {
        this.support = jump == ShieldJump.STILL ? support : 1;
        this.wings = wings;
        this.left = left;
        this.t = t;
        hitTime = h;
        weight = weight(t);
        gaze = eye * weight;
        blink = h >= 1.432 && h < 1.59 || t >= 3.06 && t < 3.148;
        double sign = left ? 1 : -1;
        double move = ramp(t, .85, 1.04) - ramp(t, 2.48, 2.61);
        double phase = lerp(a.phase(), b.phase(), partial);
        double pace = 2 * PI * phase;
        double rate = lerp(a.rate(), b.rate(), partial) * move;
        double strength = lerp(a.strength(), b.strength(), partial) * move;
        double run = strength * (1 - jump.window(0, .095, .688, .905));
        double spring = jump.window(0, .013, .745, 1.073);
        double plant = jump.plant(), pressure = jump.pressure(), take = jump.window(.012, .15, .345, .645);
        double g = brace(t), hit = counter(h), hb = counter(h - .046), flinch = pulse(h, 1.417, 1.508, 1.778);
        double sink = wings ? pulse(t, .325, .435, .606) : pulse(t, .279, .384, .544);
        double land = wings ? pulse(t, .542, .711, .928) : pulse(t, .575, .814, 1.04);
        double release = pulse(t, 2.489, 2.776, 3.084);
        double tilt = clamp(rate * .006, 1.2);
        var layer = new Layer(phase, run, jump.seconds(), spring);
        layer.sample("Body");
        double turn = (wings ? 20 : 59) * g - (wings ? 1 : 5) * strength - (wings ? 1.5 : 2.8) * take
                + run * 1.16 * sin(pace + .066 * PI) + (wings ? 1.65 : -2.16) * hit + tilt;
        double roll = layer.walk(2) * (wings ? .92 : .86) - take * (wings ? .63 : 1.36) + .85 * pressure;
        double shift = layer.walk(3) * 1.64 + (wings ? .084 : .15) * pressure;
        double nod = (layer.walk(0) - .35 * run) * 1.37 + layer.jump(0) * (wings ? .71 : .67)
                - .51 * run + 1.43 * plant - .92 * jump.kick();
        double heave = (layer.walk(4) + .55 * run) * .93 - .08 * run + (layer.jump(4) + .16 * spring) * .72
                - .34 * plant - .30 * pressure;
        rise = .12 * heave;
        pitch = .48 * nod;
        double rest = (1 - run) * (1 - spring);
        double[] body = {
                (wings ? 3.6 * g - 4.65 * hit + 1.1 * land : 3.45 * g - 3.98 * hit + 1.13 * land) + nod,
                turn, roll,
                shift * cos(toRadians(turn)) + .13 * plant + (wings ? -.25 * sink + .23 * hit : .14 * sink + .28 * hit),
                heave + breath * lerp(.035, wings ? .142 : .136, rest),
                -shift * sin(toRadians(turn)) + layer.walk(5) * 1.24 + layer.jump(5) * .68,
                layer.scale(6), layer.scale(7), layer.scale(8)
        };
        if (wings) {
            body[4] += -.75 * plant(t) - .34 * sink - .18 * land + .195 * release
                    - .124 * pulse(t, 2.96, 3.12, 3.37) - .85 * hit;
            body[5] += .98 * hit - .28 * land;
        } else {
            body[4] += -1.02 * plant(t) - .48 * sink + .16 * pulse(t, .42, .568, .75) - .29 * land
                    + .26 * release - .145 * pulse(t, 2.96, 3.18, 3.41) - .47 * hit - .49 * counter(h - .052);
            body[5] += 1.36 * hit - .31 * land - .54 * g;
        }
        set("Body", body[0], turn, roll, body[3], body[4], body[5], body[6], body[7], body[8]);
        set("BodyParts", 0, 0, 0, 0, 0, 0, ShieldLegs.SCALE_X, ShieldLegs.SCALE_Y, ShieldLegs.SCALE_Z);
        for (String k : RESET) set(k, 0, 0, 0, 0, 0, 0);
        double step = max(move, spring * plant(t));
        if (step < 1) ShieldLegs.apply(this, wings, t, hit, 0, body, null, jump);
        if (step > 0) {
            var feet = targets(wings, a, b, partial, phase, strength, jump);
            legMix = step;
            ShieldLegs.apply(this, wings, t, hit, strength, body, feet, jump);
            legMix = 1;
        }

        double tip = counter(h - .079), ear = counter(h - .126), look = brace(t - .034);
        double focus = pulse(t, .28, .405, .66), lift = pulse(t, 2.68, 3.02, 3.38);
        double aim = -turn + sign * turnLook, neck = wings ? .3 : .335;
        layer.sample("Neck");
        set("Neck", -g + 1.8 * sink - 5.6 * hb + 2.1 * lift + .87 * layer.walk(0)
                        + .8 * layer.jump(0) - .21 * nod + 2 * plant,
                aim * neck, (wings ? -5.5 : -7) * g - 2.2 * hit + layer.walk(2) - .18 * roll,
                (wings ? -.25 * g - .17 * hit : -.39 * g - .26 * hit) - .019 * max(0, -sign * turnLook),
                .03 + (wings ? -.24 * hb : .31 * g + .08 * hb) - .15 * heave + .07 * sin(2 * pace) * run + .125 * take,
                .16 * g + (wings ? .33 : .43) * hb + .22 * pressure - .25 * take);
        layer.sample("Head");
        set("Head", 1 + (wings ? 3 : 2.6) * look + .94 * breath * rest + 3 * focus + 8 * flinch
                        - 4.1 * tip - 2.4 * lift + .96 * (layer.walk(0) - run) + .88 * layer.jump(0)
                        - .1 * nod - .4 * pressure + clamp(viewPitch * .55, 19),
                aim * (1 - neck) + (wings ? 1.8 : 9) * (g - look) + 1.35 * tip
                        + 1.5 * run * sin(pace + .32 * PI) * ramp(strength, .4, .9) * (1 - ramp(abs(rate), 10, 50)),
                (wings ? 4 : 5.5) * g - tilt + 3.3 * flinch - 1.8 * tip + layer.walk(2) - .1 * roll,
                0, -.12 * tip, .15 * flinch);
        double pinned = brace(t - .064) + .22 * pulse(t, .56, .785, 1.035);
        double jolt = flinch + .52 * ear;
        layer.sample("LeftEar");
        set("LeftEar", -4 - 25 * pinned - 18 * jolt + 6 * focus + .75 * (layer.both(0) + 4.8 * run),
                -8 - 6 * g + .75 * layer.jump(1), 9 + 13 * pinned + 7 * ear + .75 * layer.jump(2), 0, 0, 0);
        layer.sample("RightEar");
        set("RightEar", -5 - 21 * brace(t - .086) - 15 * jolt + 5 * pulse(t, 2.87, 3.12, 3.3)
                        + .75 * (layer.both(0) + 4.8 * run),
                7 + 5 * g + .75 * layer.jump(1), -8 - 11 * pinned - 4 * ear + .75 * layer.jump(2), 0, 0, 0);
        double lash = -.28 * tilt + pulse(t, .37, .638, .969) - .39 * pulse(t, .744, 1, 1.342)
                - pulse(t, 2.631, 2.979, 3.435);
        layer.sample("Tail");
        double tail = 5 + lerp(.65, 1.45, rest) * breath + 6 * lash + 11 * counter(h - .094)
                + .88 * (layer.both(0) - 5.8 * run);
        set("Tail", tail, -2 - 7 * g - 18 * lash - 5 * ear + .88 * layer.both(1) - 1.2 * run * sin(pace),
                -1.2 * g + 4 * lash + .88 * layer.both(2), 0, .169, .054);
        set("Style07Tail01", lerp(.33, tail * .22, 1 - rest) + 3.4 * counter(h - .176),
                1 + 7 * lash + run * 3.2 * sin(pace - .34 * PI), 0, 0, 0, 0);
        set("Style07Tail02", tail * .13 * (1 - rest), 1 + 5.6 * lash + run * 2 * sin(pace - .54 * PI),
                -.33 * rest, 0, 0, 0);
        layer.sample("FrontMane");
        set("FrontMane", 3.8 - 2 * ear + 1.3 * lash + .78 * layer.both(0), .78 * layer.both(1),
                .78 * layer.both(2), .169, -.028 + .085 * ear, .046);
        layer.sample("BackMane");
        set("BackMane", -2 + 3 * ear + .78 * layer.both(0), -2 - 3.3 * lash + .78 * layer.both(1),
                .78 * layer.both(2), .0055, .0047, -.0166);
        if (wings) set("RClosedWing", 0, 0, 0, -.38 - .17 * flinch, 0, 0);
    }

    private static final class Layer {
        private final float[] walk = new float[9], jump = new float[9];
        private final double phase, run, time, spring;

        Layer(double phase, double run, double time, double spring) {
            this.phase = phase;
            this.run = run;
            this.time = time;
            this.spring = spring;
        }

        void sample(String name) {
            if (run > 0) ShieldClips.walk(name, phase, walk);
            if (spring > 0) ShieldClips.jump(name, time, jump);
        }

        double walk(int axis) { return run * walk[axis]; }
        double jump(int axis) { return spring * jump[axis]; }
        double both(int axis) { return walk(axis) + jump(axis); }
        double scale(int axis) { return 1 + (walk(axis) - run) * .88 + (jump(axis) - spring) * .83; }
    }

    private static final String[] RESET = {"Root", "BodyAccessory", "Legs", "ForeLegs", "HindLegs", "Back", "Butt"};
    private double legMix = 1;

    private void set(String name, double rx, double ry, double rz, double x, double y, double z) {
        set(name, rx, ry, rz, x, y, z, 1, 1, 1);
    }

    @Override
    public void set(String name, double rx, double ry, double rz, double x, double y, double z,
                    double sx, double sy, double sz) {
        if (!left) {
            // 两侧飞节上方的旋转中心相差半格，镜像时保留相同的世界落点。
            if (name.equals("LHindLeg") || name.equals("RHindLeg")) {
                double d = name.startsWith("L") ? -.5 : .5;
                double u = sin(toRadians(ry)) * cos(toRadians(rx));
                double v = sin(toRadians(rx));
                x += d * (u * cos(toRadians(rz)) + v * sin(toRadians(rz)));
                y -= d * (u * sin(toRadians(rz)) - v * cos(toRadians(rz)));
                z += d * (cos(toRadians(rx)) * cos(toRadians(ry)) - 1);
            }
            if (name.equals("LeftEar")) name = "RightEar";
            else if (name.equals("RightEar")) name = "LeftEar";
            else if (name.startsWith("L") && !name.equals("Legs")) name = "R" + name.substring(1);
            else if (name.startsWith("R") && !name.equals("Root")) name = "L" + name.substring(1);
            x = -x; ry = -ry; rz = -rz;
        }
        Joint joint = new Joint(-toRadians(rx), -toRadians(ry), toRadians(rz), x, y, z, sx, sy, sz);
        joints.put(name, legMix == 1 ? joint : joints.get(name).blend(joint, legMix));
    }

    private record Joint(double rx, double ry, double rz, double x, double y, double z,
                         double sx, double sy, double sz) {
        Joint blend(Joint b, double w) {
            return new Joint(lerp(rx, b.rx, w), lerp(ry, b.ry, w), lerp(rz, b.rz, w),
                    lerp(x, b.x, w), lerp(y, b.y, w), lerp(z, b.z, w),
                    lerp(sx, b.sx, w), lerp(sy, b.sy, w), lerp(sz, b.sz, w));
        }
    }

    private static boolean isLowerBody(String name) {
        return name.equals("Root") || name.endsWith("Legs") || name.endsWith("Leg")
                || name.endsWith("Calf") || name.endsWith("Hoof");
    }

    PonyHeldItemPose apply(GeoBone bone) {
        var joint = joints.get(bone.getName());
        if (joint == null) return null;
        double amount = weight;
        if (support < 1 && isLowerBody(bone.getName())) amount *= support;
        if (amount <= 0) return null;
        var saved = new PonyHeldItemPose(bone);
        if (amount < 1) {
            joint = new Joint(bone.getRotX(), bone.getRotY(), bone.getRotZ(), bone.getPosX(), bone.getPosY(),
                    bone.getPosZ(), bone.getScaleX(), bone.getScaleY(), bone.getScaleZ()).blend(joint, amount);
        }
        bone.updateRotation((float) joint.rx, (float) joint.ry, (float) joint.rz);
        bone.updatePosition((float) joint.x, (float) joint.y, (float) joint.z);
        bone.updateScale((float) joint.sx, (float) joint.sy, (float) joint.sz);
        return saved;
    }
}
