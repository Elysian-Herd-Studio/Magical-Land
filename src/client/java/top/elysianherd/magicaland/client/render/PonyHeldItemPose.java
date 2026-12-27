package top.elysianherd.magicaland.client.render;

import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.GeoBone;

final class PonyHeldItemPose implements AutoCloseable {
    private final GeoBone bone;
    private final float rx, ry, rz, px, py, pz, sx, sy, sz;
    private MatrixStack stack;
    private final boolean rotationChanged, positionChanged, scaleChanged;

    static PonyHeldItemPose place(MatrixStack stack, GeoBone bone, Matrix4f body, Matrix4f local) {
        var saved = new PonyHeldItemPose(bone);
        saved.stack = stack;
        stack.push();
        stack.peek().getPositionMatrix().set(body);
        PonyCarryPose.multiply(stack, local);
        bone.updateRotation(0, 0, 0);
        bone.updatePosition(0, 0, 0);
        bone.updateScale(1, 1, 1);
        return saved;
    }

    PonyHeldItemPose(GeoBone bone) {
        this.bone = bone;
        rx = bone.getRotX(); ry = bone.getRotY(); rz = bone.getRotZ();
        px = bone.getPosX(); py = bone.getPosY(); pz = bone.getPosZ();
        sx = bone.getScaleX(); sy = bone.getScaleY(); sz = bone.getScaleZ();
        rotationChanged = bone.hasRotationChanged(); positionChanged = bone.hasPositionChanged(); scaleChanged = bone.hasScaleChanged();
    }
    @Override public void close() {
        if (stack != null) {
            stack.pop();
        }
        bone.updateScale(sx, sy, sz);
        bone.updateRotation(rx, ry, rz); bone.updatePosition(px, py, pz); bone.resetStateChanges();
        if (rotationChanged) bone.markRotationAsChanged();
        if (positionChanged) bone.markPositionAsChanged();
        if (scaleChanged) bone.markScaleAsChanged();
    }

    static final class HeadMotion {
        private final PonyCarryCue cue = new PonyCarryCue();
        private float pitch, yaw;

        void update(double tick, PonyHeldItems.Frame frame) {
            var tool = frame.mainGrip() == PonyHeldItems.Grip.MOUTH || frame.stowedTool() ? frame.main()
                    : frame.offGrip() == PonyHeldItems.Grip.MOUTH ? frame.off() : null;
            float nod = cue.sample(tick, tool == null || tool.isEmpty() ? null : tool.getItem());
            var trident = PonyTridentVisuals.sample(frame.player(), tick);
            if (trident.windup() > 0 || trident.release() > 0 || trident.settle() > 0) {
                pitch = trident.headPitchRadians();
                yaw = trident.headYawRadians();
                return;
            }

            pitch = nod;
            yaw = 0;
            float progress = frame.mouthSwing();
            if (progress > 0 && progress < 1) {
                pitch += (float) Math.sin(progress * Math.PI) * (float) Math.toRadians(3);
                yaw = (float) Math.sin(progress * Math.PI * 2) * (float) Math.toRadians(frame.mainLeft() ? -6 : 6);
            }
        }

        PonyHeldItemPose apply(GeoBone bone) {
            if ((pitch == 0 && yaw == 0) || !"Head".equals(bone.getName())) return null;
            var saved = new PonyHeldItemPose(bone);
            bone.updateRotation(saved.rx + pitch, saved.ry + yaw, saved.rz);
            return saved;
        }

        void reset() {
            cue.reset();
            pitch = yaw = 0;
        }
    }
}
