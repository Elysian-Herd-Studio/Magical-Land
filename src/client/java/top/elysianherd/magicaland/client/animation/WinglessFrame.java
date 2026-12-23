package top.elysianherd.magicaland.client.animation;

public sealed interface WinglessFrame permits AetherMotion.Frame, HoistMotion.Frame {
    String clip();
    double time();
    int start();
    float blend();
    float yaw();
    double x();
    double y();
    double z();
    boolean blink();
    boolean landing();
    double hindContact();
    double frontContact();
    float headFollow(boolean moving);
    default boolean hoisted() { return this instanceof HoistMotion.Frame; }
    default float horn() { return 0; }
    default float aura() { return 0; }
}
