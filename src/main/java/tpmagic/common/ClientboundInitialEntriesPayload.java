package tpmagic.common;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import tpmagic.TeleportMagic;

import java.util.List;

public record ClientboundInitialEntriesPayload(
        List<ModLevelAttachment.Entry> entries) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ClientboundInitialEntriesPayload> TYPE = new CustomPacketPayload.Type<>(TeleportMagic.id("initial_entries"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundInitialEntriesPayload> STREAM_CODEC = StreamCodec.composite(
            ModLevelAttachment.Entry.STREAM_CODEC.apply(ByteBufCodecs.list()),
            ClientboundInitialEntriesPayload::entries,
            ClientboundInitialEntriesPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
