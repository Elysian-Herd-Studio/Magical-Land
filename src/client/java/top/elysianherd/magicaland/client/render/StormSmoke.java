package top.elysianherd.magicaland.client.render;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import org.joml.Matrix4f;

final class StormSmoke {
    private StormSmoke() {}

    // 每个烟块从吐气时的嘴边出发，飘散后不跟随头部旋转。
    private record Puff(double delay, double x, double y, double z, double dx, double dy, double dz,
                        double size, double life, int gray) {}
    private static final Puff[] CLOUD = {
            new Puff(0, 2.046, 19.067, -12.368, 0, 0, 0, 2.36, .54, 26),
            new Puff(.009, 2.083, 18.943, -12.435, -.81, .04, -1.03, 1.78, .61, 55),
            new Puff(.012, 2.093, 18.908, -12.454, .49, 1.22, -.12, 1.96, .64, 64),
            new Puff(.014, 2.100, 18.888, -12.466, 1.02, .44, .72, 1.81, .55, 46),
            new Puff(.018, 2.112, 18.853, -12.485, -.55, -.94, .31, 1.93, .51, 36),
            new Puff(.031, 2.144, 18.817, -12.523, .58, -.51, -.95, 1.80, .57, 41),
            new Puff(.036, 2.158, 18.839, -12.530, -.65, .85, .93, 1.86, .67, 58),
            new Puff(.048, 2.195, 18.966, -12.529, -1.25, -.32, -.24, 1.46, .58, 45),
            new Puff(.051, 2.203, 19.010, -12.524, 1.08, -.40, 1.06, 1.49, .44, 31),
            new Puff(.072, 2.230, 19.400, -12.428, .29, .16, 1.91, 1.13, .36, 50),
            new Puff(.046, 2.189, 18.938, -12.531, -1.30, 1.12, -1.66, .89, .52, 79),
            new Puff(.061, 2.223, 19.184, -12.492, .37, 1.66, 1.07, .83, .60, 78),
            new Puff(.038, 2.165, 18.854, -12.531, -.25, 1.59, -.85, 1.27, .72, 60),
            new Puff(.055, 2.213, 19.076, -12.515, 1.42, .06, -1.49, 1.10, .45, 67),
            new Puff(.064, 2.227, 19.242, -12.477, .22, -1.21, 1.28, .92, .38, 47)
    };
    private static final int[][] FACES = {{0, 2, 3, 1}, {4, 5, 7, 6}, {0, 4, 6, 2},
            {1, 3, 7, 5}, {2, 6, 7, 3}, {0, 1, 5, 4}};
    private static final float[] SHADE = {.93f, .76f, .80f, 1, 1.17f, .61f};

    static void draw(Matrix4f model, VertexConsumerProvider buffers, double seconds) {
        if (seconds <= 2.9 || seconds >= 3.66) return;
        var out = buffers.getBuffer(RenderLayer.getTextBackground());
        double light = 1 + .52 * smooth((seconds - 3.13) / .30);
        for (Puff p : CLOUD) {
            double age = seconds - 2.9 - p.delay;
            if (age <= 0 || age >= p.life) continue;
            double u = age / p.life;
            double travel = 1 - Math.pow(Math.max(0, 1 - age / .36), 2.32);
            double spread = .06 + 1.08 * smooth(age / .145) + 1.25 * smooth((u - .32) / .62);
            double x = p.x - 5.47 * travel - 2.1 * u + p.dx * spread;
            double y = p.y - .30 * travel + 14.1 * age * age + 2.15 * u + p.dy * spread;
            double z = p.z - 6.65 * travel - 1.1 * u + p.dz * spread;
            double size = p.size * (.34 * smooth(age / .047) + .66 * smooth(age / .126)) * (1 - smooth((u - .41) / .59));
            cube(out, model, (float) -x / 16, (float) y / 16, (float) z / 16, (float) size / 32, p.gray * light);
        }
    }

    private static double smooth(double t) {
        double u = Math.max(0, Math.min(1, t));
        return u * u * (3 - 2 * u);
    }

    private static void cube(VertexConsumer out, Matrix4f model, float x, float y, float z, float r, double gray) {
        for (int i = 0; i < FACES.length; i++) {
            int tone = (int) (gray * SHADE[i]);
            for (int corner : FACES[i]) {
                out.vertex(model, x + ((corner & 1) == 0 ? -r : r), y + ((corner & 2) == 0 ? -r : r),
                        z + ((corner & 4) == 0 ? -r : r)).color(tone, tone, tone + 5, 255).light(0xF000F0).next();
            }
        }
    }
}
