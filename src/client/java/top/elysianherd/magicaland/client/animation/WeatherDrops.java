package top.elysianherd.magicaland.client.animation;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

final class WeatherDrops {
    private WeatherDrops() {}

    static void tick(AbstractClientPlayer player, String clip, int tick, int previousTick, AbstractClientPlayer source) {
        if (tick <= previousTick || tick < 0) return;
        var client = Minecraft.getInstance();
        if (client.level == null || client.player == null || client.options.particles().get() == ParticleStatus.MINIMAL
                || !visible(client, player)) return;
        // 进入追踪范围时不补放很久前的水花。
        for (int t = Math.max(previousTick + 1, tick - 2); t <= tick; t++) {
            switch (clip) {
                case "idle_rain" -> rain(player, t);
                case "idle_wipe" -> wipe(player, t);
                case "idle_shake" -> shake(player, t);
                case "shelter_enter" -> {
                    if (t == 5 || t == 12) spray(player, 7, 30, -4, .05, 2);
                    if (t == 6 || t == 13) spray(player, -7, 30, -4, .05, 2);
                }
                default -> {
                    if (clip.startsWith("splash_")) hit(player, clip, t, source);
                }
            }
        }
    }

    private static boolean visible(Minecraft client, AbstractClientPlayer p) {
        return p != null && p.level() == client.level && p.isAlive() && !p.isRemoved() && !p.isSpectator()
                && !p.isInvisible() && (p == client.player
                || !p.isInvisibleTo(client.player) && p.distanceToSqr(client.player) <= 32 * 32);
    }

    private static void rain(AbstractClientPlayer p, int t) {
        switch (t) {
            case 0 -> fall(p, 4.4, 33, -2.1, 3, .38);
            case 4 -> spray(p, 4.4, 33, -2.1, .03, 2);
            case 28 -> fall(p, 0, 26.8, -9.6, 7, .84);
            case 35 -> spray(p, 0, 26.8, -9.6, .06, 5);
            case 72, 76, 80, 83, 86 -> {
                int side = t == 76 || t == 83 ? 1 : -1;
                spray(p, side * (t < 80 ? 8 : 6), 27, -10.5, t < 80 ? .13 : .085, 3);
                spray(p, side * 8, 29, -3, .07, 1);
            }
            case 82 -> spray(p, 2.7, 15, 18, .055, 2);
            case 88 -> spray(p, -1, 10.5, 18.8, .05, 2);
            case 101 -> fall(p, 0, 25.6, -10.5, 6, .78);
            case 107 -> spray(p, 0, 25.6, -10.5, .05, 4);
        }
    }

    private static void wipe(AbstractClientPlayer p, int t) {
        switch (t) {
            case 0 -> drop(point(p, 2.9, 29, -10), Vec3.ZERO, 4);
            case 5 -> drop(point(p, -3.6, 28, -10.7), Vec3.ZERO, 4);
            case 39, 56 -> spray(p, 5.1, 16, -12.2, .05, 3);
            case 45 -> drop(point(p, 2.9, 21, -14.8), Vec3.ZERO, 4);
            case 73 -> spray(p, 4.9, 11.4, -15.6, .06, 4);
            case 75 -> drop(point(p, 2.9, 25.7, -12.4), Vec3.ZERO, 4);
        }
    }

    private static void shake(AbstractClientPlayer p, int t) {
        switch (t) {
            case 17, 22, 27, 31, 35, 39 -> {
                int side = t == 17 || t == 27 || t == 35 ? 1 : -1;
                double speed = t < 30 ? .145 : .09;
                spray(p, side * (t < 30 ? 7 : 5), 27, -12.6, speed, 3);
                spray(p, side * 8, 30, -4, speed * .75, 1);
            }
            case 20, 25, 29, 34, 38, 41 -> {
                int side = t == 20 || t == 29 || t == 38 ? 1 : -1;
                spray(p, side * 4.4, 17, -1, .09, 1);
                spray(p, side * 2, 14.7, 19, .08, 1);
            }
            case 51 -> spray(p, -3, 9.5, 21, .055, 3);
            case 54 -> spray(p, 8, 30, -4, .045, 2);
            case 61 -> spray(p, -5.5, 32.7, -.75, .045, 2);
        }
    }

    private static void hit(AbstractClientPlayer p, String clip, int t, AbstractClientPlayer source) {
        if (t < 18 || (t > 20 && t != 27 && t != 37)) return;
        int side = clip.endsWith("_mirror") ? 1 : -1;
        boolean rear = clip.startsWith("splash_rear") || clip.startsWith("splash_back");
        boolean light = clip.startsWith("splash_light");
        double x = side * (rear ? 2 : clip.startsWith("splash_front") ? 2.6 : 4.3);
        double y = rear ? 18.5 : 26.4, z = rear ? 7 : -9;
        if (t == 27) {
            spray(p, x, y, z, .05, light ? 2 : 5);
        } else if (t == 37) {
            if (!rear && !light) spray(p, 5 * side, 30, -4, .04, 2);
        } else if (visible(Minecraft.getInstance(), source) && source.distanceToSqr(p) < 25) {
            Vec3 start = point(source, 1.5 + 2 * (t - 18), 28, -8);
            Vec3 end = point(p, x, y, z);
            var random = ThreadLocalRandom.current();
            int drops = count(light ? 1 : 2);
            for (int i = 0; i < drops; i++) {
                Vec3 target = end.add(random.nextDouble(-.11, .11), random.nextDouble(-.1, .1),
                        random.nextDouble(-.09, .09));
                fly(start, target, 26 - t);
            }
        }
    }

    private static void fall(AbstractClientPlayer p, double x, double y, double z, int ticks, double height) {
        Vec3 target = point(p, x, y, z);
        fly(target.add(0, height, 0), target, ticks);
    }

    // 原版 SPLASH 每刻先减 0.04，再移动，最后把速度乘以 0.98。
    private static void fly(Vec3 start, Vec3 target, int ticks) {
        double travel = (1 - Math.pow(.98, ticks)) / .02;
        double lift = .04 * (ticks - .98 * travel) / .02;
        drop(start, target.subtract(start).add(0, lift, 0).scale(1 / travel), ticks);
    }

    private static void spray(AbstractClientPlayer player, double x, double y, double z, double speed, int n) {
        Vec3 start = point(player, x, y, z);
        Vec3 side = local(player, Math.signum(x), 0, 0);
        var random = ThreadLocalRandom.current();
        int drops = count(n);
        for (int i = 0; i < drops; i++) {
            double a = random.nextDouble(Math.PI * 2);
            Vec3 velocity = side.scale(speed * random.nextDouble(.65, 1.25))
                    .add(Math.cos(a) * .05, random.nextDouble(.05, .13), Math.sin(a) * .05);
            drop(start, velocity, random.nextInt(5, 9));
        }
    }

    private static int count(int n) {
        return Minecraft.getInstance().options.particles().get() == ParticleStatus.DECREASED ? (n + 1) / 2 : n;
    }

    private static Vec3 point(AbstractClientPlayer p, double x, double y, double z) {
        return p.position().add(local(p, x, y, z).scale(1.0 / 16));
    }

    private static Vec3 local(AbstractClientPlayer p, double x, double y, double z) {
        float yaw = PonyDirectionalGait.bodyYaw(p, 1, p.yBodyRot);
        return new Vec3(x, y, -z).yRot((float) Math.toRadians(-yaw));
    }

    private static void drop(Vec3 point, Vec3 velocity, int ticks) {
        var particle = Minecraft.getInstance().particleEngine.createParticle(
                ParticleTypes.SPLASH, point.x, point.y, point.z, 0, 0, 0);
        if (particle == null) return;
        particle.setParticleSpeed(velocity.x, velocity.y, velocity.z);
        particle.setLifetime(ticks);
        particle.scale(.8f);
    }
}
