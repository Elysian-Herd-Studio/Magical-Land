package top.elysianherd.magicaland.client.animation;

public final class PonyIdleEars extends PonyIdleSchedule {
    public PonyIdleEars() {
        super(100, 20, 18, 50, 24, 48, 0, PonyIdleEars::variant);
    }

    public static boolean allowed(String mainAction, boolean healthyIdle, boolean remotePermission) {
        return "idle".equals(mainAction) && healthyIdle && remotePermission;
    }

    private static int variant(long roll) {
        if (Math.floorMod(roll, 100) < 45)
            return PonyIdleEarAnimations.VARIANTS + Math.floorMod(mix(roll), 2);
        int sideRoll = Math.floorMod(mix(roll + 1), 100);
        int side = sideRoll < 45 ? 0 : sideRoll < 90 ? 1 : 2;
        int doubleFlick = Math.floorMod(mix(roll + 2), 100) < 20 ? 1 : 0;
        int gain = Math.floorMod(mix(roll + 3), 3);
        int speed = Math.floorMod(mix(roll + 4), 2);
        return side * 12 + doubleFlick * 6 + gain * 2 + speed;
    }
}
