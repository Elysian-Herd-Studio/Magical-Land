package top.elysianherd.magicaland.gaze;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import java.util.UUID;

public record GazeMessage(UUID owner, ResourceLocation dimension, int entityId, UUID target) implements CustomPacketPayload {
    public static final Type<GazeMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("magicaland", "gaze_v1"));
    public static final StreamCodec<FriendlyByteBuf, GazeMessage> CODEC =
            StreamCodec.ofMember(GazeMessage::write, GazeMessage::read);

    @Override public Type<GazeMessage> type() { return TYPE; }

    public GazeMessage {
        if (owner == null || dimension == null || dimension.toString().length() > 128
                || (target == null ? entityId != -1 : entityId < 0)) {
            throw new IllegalArgumentException("无效注视目标消息");
        }
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(owner);
        buffer.writeUtf(dimension.toString(), 128);
        buffer.writeBoolean(target != null);
        if (target != null) {
            buffer.writeVarInt(entityId);
            buffer.writeUUID(target);
        }
    }

    public static GazeMessage read(FriendlyByteBuf buffer) {
        UUID owner = buffer.readUUID();
        ResourceLocation dimension = ResourceLocation.parse(buffer.readUtf(128));
        boolean present = buffer.readBoolean();
        int entityId = present ? buffer.readVarInt() : -1;
        UUID target = present ? buffer.readUUID() : null;
        if (buffer.readableBytes() != 0) throw new IllegalArgumentException("注视消息包含多余数据");
        return new GazeMessage(owner, dimension, entityId, target);
    }
}
