package top.elysianherd.magicaland.client.render;

import com.mojang.blaze3d.vertex.PoseStack;

/** 保留旧 API；没有来源实体时使用静止柔焰。 */
public final class MagicOrb {
    private MagicOrb() {}
    public static void render(PoseStack matrices,int color,double ticks,int seed) {
        MagicFlame.stationary(matrices, color, ticks, seed);
    }
}
