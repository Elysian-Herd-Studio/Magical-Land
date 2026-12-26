package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.model.RaftModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RaftModel.class)
public interface RaftModelAccessor {
    @Accessor("leftPaddle")
    ModelPart magicaland$leftPaddle();

    @Accessor("rightPaddle")
    ModelPart magicaland$rightPaddle();
}
