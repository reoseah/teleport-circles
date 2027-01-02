package teleportcircle.common;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import teleportcircle.TeleportCircle;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TeleportDataAttachment {
    public static final MapCodec<TeleportDataAttachment> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(
                    Entry.CODEC.codec().listOf().fieldOf("entries").forGetter(attachment -> List.copyOf(attachment.entriesByUuid.values()))
            )
            .apply(instance, TeleportDataAttachment::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, TeleportDataAttachment> STREAM_CODEC = StreamCodec.composite(
            Entry.STREAM_CODEC.apply(ByteBufCodecs.list()), attachment -> List.copyOf(attachment.entriesByUuid.values()),
            TeleportDataAttachment::new
    );

    public static final AttachmentType<TeleportDataAttachment> TYPE = AttachmentRegistry.create(
            TeleportCircle.id("level_data"),
            builder -> builder.initializer(TeleportDataAttachment::new).persistent(CODEC.codec())
    );

    public final Map<UUID, Entry> entriesByUuid = new HashMap<>();
    private final Map<BlockPos, Entry> entriesByPos = new HashMap<>();

    public TeleportDataAttachment() {
    }

    public TeleportDataAttachment(List<Entry> entries) {
        for (var entry : entries) {
            this.entriesByUuid.put(entry.id, entry);
            this.entriesByPos.put(entry.pos, entry);
        }
    }

    public List<Entry> entries() {
        return List.copyOf(this.entriesByUuid.values());
    }

    public Entry add(BlockPos pos) {
        var uuid = UUID.randomUUID();
        var entry = new Entry(uuid, pos.immutable());
        this.entriesByUuid.put(uuid, entry);
        this.entriesByPos.put(pos, entry);
        return entry;
    }

    public void add(Entry entry) {
        this.entriesByUuid.put(entry.id, entry);
        this.entriesByPos.put(entry.pos, entry);
    }

    public Entry remove(BlockPos pos) {
        var entry = this.entriesByPos.remove(pos);
        if (entry == null) {
            return null;
        }
        this.entriesByUuid.remove(entry.id);
        return entry;
    }

    public void remove(Entry entry) {
        this.entriesByUuid.remove(entry.id);
        this.entriesByPos.remove(entry.pos);
    }

    public record Entry(UUID id, BlockPos pos) {
        public static final MapCodec<Entry> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
                .group(
                        UUIDUtil.CODEC.fieldOf("id").forGetter(Entry::id),
                        BlockPos.CODEC.fieldOf("pos").forGetter(Entry::pos)
                )
                .apply(instance, Entry::new)
        );
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC,
                Entry::id,
                BlockPos.STREAM_CODEC,
                Entry::pos,
                Entry::new
        );
    }
}
