package tpmagic.common;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import tpmagic.TeleportMagic;

public record ClientboundAddEntryPayload(ModLevelAttachment.Entry entry) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ClientboundAddEntryPayload> TYPE = new CustomPacketPayload.Type<>(TeleportMagic.id("add_entry"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundAddEntryPayload> STREAM_CODEC = ModLevelAttachment.Entry.STREAM_CODEC
            .map(ClientboundAddEntryPayload::new, ClientboundAddEntryPayload::entry);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
