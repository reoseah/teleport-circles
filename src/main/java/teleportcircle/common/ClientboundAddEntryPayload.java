package teleportcircle.common;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import teleportcircle.TeleportCircle;

public record ClientboundAddEntryPayload(TeleportDataAttachment.Entry entry) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ClientboundAddEntryPayload> TYPE = new CustomPacketPayload.Type<>(TeleportCircle.id("add_entry"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundAddEntryPayload> STREAM_CODEC = TeleportDataAttachment.Entry.STREAM_CODEC
            .map(ClientboundAddEntryPayload::new, ClientboundAddEntryPayload::entry);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
