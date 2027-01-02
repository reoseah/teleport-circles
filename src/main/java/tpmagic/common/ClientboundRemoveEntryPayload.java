package tpmagic.common;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import tpmagic.TeleportMagic;

public record ClientboundRemoveEntryPayload(ModLevelAttachment.Entry entry) implements CustomPacketPayload {
    public static final Type<ClientboundRemoveEntryPayload> TYPE = new Type<>(TeleportMagic.id("remove_entry"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundRemoveEntryPayload> STREAM_CODEC = ModLevelAttachment.Entry.STREAM_CODEC
            .map(ClientboundRemoveEntryPayload::new, ClientboundRemoveEntryPayload::entry);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
