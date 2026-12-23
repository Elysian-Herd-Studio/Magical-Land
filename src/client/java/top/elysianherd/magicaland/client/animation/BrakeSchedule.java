package top.elysianherd.magicaland.client.animation;

import top.elysianherd.magicaland.animation.SprintBrake;

import static top.elysianherd.magicaland.animation.SprintBrake.*;

final class BrakeSchedule {
    private int running;
    private long bounceReady, pantReady;

    void run() { running = Math.min(400, running + 1); }
    void interrupt() { running = 0; }
    boolean running() { return running > 0; }

    SprintBrake release(int tick, boolean tired, int roll) {
        int duration = running;
        running = 0;
        if (duration == 0) return null;
        if (duration < 40) return SETTLE;
        int bounce = duration < 400 ? (tired ? 5 : 25) : (tired ? 2 : 10);
        int pant = duration < 160 ? 0 : duration < 400 ? (tired ? 30 : 10) : (tired ? 70 : 50);
        if (roll < bounce && tick >= bounceReady) {
            bounceReady = tick + 15L * 20;
            return BOUNCE;
        }
        if (roll >= 100 - pant && tick >= pantReady) {
            pantReady = tick + 30L * 20;
            return PANT;
        }
        return SETTLE;
    }

    // 疾跑周期 7.5 刻，两种起势分别在 0.2639 秒和 0.0556 秒。
    static boolean leftFirst(double phase) {
        return Math.abs(Math.IEEEremainder(phase - 5.278, 7.5))
                < Math.abs(Math.IEEEremainder(phase - 1.112, 7.5));
    }
}
