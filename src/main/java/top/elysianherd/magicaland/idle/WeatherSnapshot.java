package top.elysianherd.magicaland.idle;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record WeatherSnapshot(UUID owner, ResourceLocation dimension, String action, int elapsed,
                              int source, int angle, int strength) implements CustomPacketPayload {
    public static final Type<WeatherSnapshot> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("magicaland", "weather_v1"));
    public static final StreamCodec<ByteBuf, WeatherSnapshot> CODEC = StreamCodec.of((buf, packet) -> {
        UUIDUtil.STREAM_CODEC.encode(buf, packet.owner);
        ResourceLocation.STREAM_CODEC.encode(buf, packet.dimension);
        ByteBufCodecs.stringUtf8(16).encode(buf, packet.action);
        buf.writeByte(packet.elapsed).writeInt(packet.source).writeShort(packet.angle).writeByte(packet.strength);
    }, buf -> new WeatherSnapshot(UUIDUtil.STREAM_CODEC.decode(buf), ResourceLocation.STREAM_CODEC.decode(buf),
            ByteBufCodecs.stringUtf8(16).decode(buf), buf.readUnsignedByte(), buf.readInt(), buf.readShort(), buf.readUnsignedByte()));

    public static WeatherSnapshot from(UUID id, ResourceLocation dim, WeatherSchedule state) {
        return new WeatherSnapshot(id, dim, state.action() == null ? "" : state.action().name(),
                state.elapsed(), state.source(), state.angle(), state.strength());
    }

    @Override public Type<WeatherSnapshot> type() { return TYPE; }
}
