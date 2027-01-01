package teleportcircle.common;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import teleportcircle.TeleportCircle;

import java.util.List;

public record TeleportDataClientboundPayload(
        List<TeleportDataAttachment.Entry> entries) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TeleportDataClientboundPayload> TYPE = new CustomPacketPayload.Type<>(TeleportCircle.id("level_data"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TeleportDataClientboundPayload> STREAM_CODEC = StreamCodec.composite(
            TeleportDataAttachment.Entry.STREAM_CODEC.apply(ByteBufCodecs.list()),
            TeleportDataClientboundPayload::entries,
            TeleportDataClientboundPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
