package top.elysianherd.magicaland.client.emote;

import top.elysianherd.magicaland.emote.EmoteDefinitions;

/** 每个玩家独立推进朝向。转身按落蹄分步，视线先跟上目标。 */
public final class EmoteMotion {
    public record Frame(String clip, double time, float look, float weight) {}
    private boolean initialized;
    private float yaw, previousYaw, look, previousLook, speed;
    private float stepStart, stepAngle, stepFrom, stepTo;
    private int direction, stepDirection;
    private double idle, previousIdle, releaseTick;
    private Frame release;

    public Frame release() { return release; }
    public double releaseTick() { return releaseTick; }

    void release(String action, double elapsed) {
        if (!EmoteDefinitions.sustained(action)) return;
        releaseTick = elapsed;
        release = frame(action, elapsed, 1);
    }

    float facing() { return initialized ? yaw : Float.NaN; }

    void update(String action, double age, float body, float head) {
        if (!Float.isFinite(body) || !Float.isFinite(head)) return;
        if (!initialized) {
            initialized = true;
            yaw = body;
            idle = Math.max(0, age - 16);
        }
        previousYaw = yaw;
        previousLook = look;
        previousIdle = idle;
        if ("curious".equals(action) && age >= 16) {
            step(head);
            look += .408f * (clamp(wrap(head - yaw), 33) - look);
        } else if ("surprise".equals(action) && age >= 62) {
            look += .423f * (clamp(wrap(head - yaw), 30) - look);
        }
    }

    private void step(float head) {
        float gap = wrap(head - yaw);
        float distance = Math.abs(gap);
        if (direction == 0) {
            if (distance < (speed > 0 ? 12 : 18)) {
                speed = 0;
                if (stepDirection != 0) previousIdle = idle = 0;
                stepDirection = 0;
                idle++;
                return;
            }
            direction = gap > 0 ? 1 : -1;
            if (direction != stepDirection) speed = 0;
            stepStart = yaw;
            stepAngle = distance > 30 && distance < 49 ? distance / 2 : Math.min(30, distance);
        }
        stepDirection = direction;
        stepFrom = (yaw - stepStart) * direction;
        float remaining = stepAngle - stepFrom;
        float cap = 4.2f * Math.min(1, stepAngle / 24);
        float target = Math.min(cap, (float) Math.sqrt(2 * 1.0875f * Math.max(remaining, direction * gap)));
        speed += clamp(target - speed, 1.0875f);
        stepTo = Math.min(stepAngle, stepFrom + speed);
        yaw = stepStart + direction * stepTo;
        if (stepTo >= stepAngle) direction = 0;
    }

    float bodyYaw(float partial, float fallback) {
        return initialized ? previousYaw + (yaw - previousYaw) * partial : fallback;
    }

    public Frame frame(String action, double age, float partial) {
        float gaze = previousLook + (look - previousLook) * partial;
        if ("curious".equals(action) && age >= 16) {
            if (stepDirection != 0) {
                double at = (stepFrom + (stepTo - stepFrom) * partial) / stepAngle;
                return new Frame(stepDirection < 0 ? "curious_left" : "curious_right",
                        Math.max(0, Math.min(15.9999, at * 16)), gaze, stepAngle / 30);
            }
            double wait = initialized ? previousIdle + (idle - previousIdle) * partial : age - 16;
            return new Frame("curious_loop", wait % 40, gaze, 1);
        }
        if ("surprise".equals(action) && age >= 62)
            return new Frame("surprise_loop", (age - 62) % 60, gaze, 1);
        if ("six_seven".equals(action) && age >= EmoteDefinitions.SIX_SEVEN_INTRO)
            return new Frame("six_seven_loop", (age - EmoteDefinitions.SIX_SEVEN_INTRO) % EmoteDefinitions.SIX_SEVEN_LOOP, 0, 1);
        if ("six_seven_out".equals(action) && release != null && "six_seven_loop".equals(release.clip())) {
            // 一轮快摆有三次往复。按退出时的下摆方向选先撑地的蹄子。
            double phase = release.time() * 3 % EmoteDefinitions.SIX_SEVEN_LOOP;
            double quarter = EmoteDefinitions.SIX_SEVEN_LOOP / 4.0;
            if (phase > quarter && phase <= 3 * quarter)
                return new Frame("six_seven_exit_right", age, 0, 1);
        }
        return new Frame(EmoteDefinitions.animation(action), age, 0, 1);
    }

    private static float wrap(float angle) {
        return (float) Math.IEEEremainder(angle, 360);
    }

    private static float clamp(float value, float limit) {
        return Math.max(-limit, Math.min(limit, value));
    }

    public static float smooth(double t) {
        float x = (float) Math.min(1, Math.max(0, t));
        return x * x * (3 - 2 * x);
    }
}
