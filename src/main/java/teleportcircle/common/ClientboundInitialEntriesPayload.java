package teleportcircle.common;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import teleportcircle.TeleportCircle;

import java.util.List;

public record ClientboundInitialEntriesPayload(
        List<TeleportDataAttachment.Entry> entries) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ClientboundInitialEntriesPayload> TYPE = new CustomPacketPayload.Type<>(TeleportCircle.id("initial_entries"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundInitialEntriesPayload> STREAM_CODEC = StreamCodec.composite(
            TeleportDataAttachment.Entry.STREAM_CODEC.apply(ByteBufCodecs.list()),
            ClientboundInitialEntriesPayload::entries,
            ClientboundInitialEntriesPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
