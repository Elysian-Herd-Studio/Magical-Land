package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.client.emote.EmoteClient;

@Mixin(KeyboardInput.class)
public abstract class EmoteInputMixin extends Input {
    @Inject(method = "tick", at = @At("TAIL"))
    private void magicaland$finishEmote(boolean slowDown, float factor, CallbackInfo ci) {
        if (!EmoteClient.captureMovement(jumping, pressingForward || pressingBack || pressingLeft || pressingRight
                || movementForward != 0 || movementSideways != 0)) return;
        pressingForward = pressingBack = pressingLeft = pressingRight = false;
        movementForward = movementSideways = 0;
    }
}
