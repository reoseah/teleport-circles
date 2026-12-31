package teleportcircle.common;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import teleportcircle.TeleportCircle;

import java.util.*;

public class CircleLevelData {
    public static final MapCodec<CircleLevelData> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(
                    Entry.CODEC.codec().listOf().fieldOf("entries").forGetter(data -> data.entries)
            )
            .apply(instance, CircleLevelData::new)
    );
    public static final AttachmentType<CircleLevelData> TYPE = AttachmentRegistry.create(
            TeleportCircle.id("level_data"),
            builder -> builder
                    .initializer(CircleLevelData::new)
                    .persistent(CODEC.codec())
    );

    private final List<Entry> entries; // TODO: this might not be needed
    private final Map<UUID, Entry> idToEntry = new HashMap<>();
    private final Map<BlockPos, Entry> posToEntry = new HashMap<>();

    public CircleLevelData() {
        this.entries = new ArrayList<>();
    }

    public CircleLevelData(List<Entry> entries) {
        this.entries = new ArrayList<>(entries);
        for (var entry : entries) {
            this.idToEntry.put(entry.id, entry);
            this.posToEntry.put(entry.pos, entry);
        }
    }

    public void add(BlockPos pos) {
        if (this.posToEntry.containsKey(pos)) {
            return;
        }
        var uuid = UUID.randomUUID();
        var entry = new Entry(uuid, pos.immutable());
        this.entries.add(entry);
        this.idToEntry.put(uuid, entry);
        this.posToEntry.put(pos, entry);
    }

    public void remove(BlockPos pos) {
        var entry = this.posToEntry.remove(pos);
        if (entry == null) {
            return;
        }
        this.entries.remove(entry);
        this.idToEntry.remove(entry.id);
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
