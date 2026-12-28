package top.elysianherd.magicaland.client.animation;

import net.minecraft.util.math.MathHelper;

/** 起飞前半段保持离地时的朝向，再逐渐交给空中转向。 */
final class FlightHeading {
    private FlightHeading() {}

    static float turn(float yaw, float target, boolean moving, int liftAge, boolean running, boolean winged) {
        double t = liftAge < 0 ? 1 : MathHelper.clamp((liftAge - (running ? 5.5 : 6.5)) / 6, 0, 1);
        float error = (float) Math.IEEEremainder(target - yaw, 360);
        float rate = winged ? (moving ? .57f : .34f) : (moving ? .48f : .26f);
        float limit = winged ? (moving ? 19 : 9) : 15;
        return yaw + (float) (t * t * (3 - 2 * t)) * MathHelper.clamp(error * rate, -limit, limit);
    }
}
