package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.RaftEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RaftEntityModel.class)
public interface RaftModelAccessor {
    @Accessor("leftPaddle")
    ModelPart magicaland$leftPaddle();

    @Accessor("rightPaddle")
    ModelPart magicaland$rightPaddle();
}
