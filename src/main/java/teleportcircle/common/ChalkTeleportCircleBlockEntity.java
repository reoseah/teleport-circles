package teleportcircle.common;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.Set;

public class ChalkTeleportCircleBlockEntity extends BlockEntity {
    public static final BlockEntityType<ChalkTeleportCircleBlockEntity> TYPE = new BlockEntityType<>(ChalkTeleportCircleBlockEntity::new, Set.of(ChalkTeleportCircleBlock.INSTANCE));

    protected @Nullable Component customName;

    public ChalkTeleportCircleBlockEntity(BlockPos pos, BlockState state) {
        super(TYPE, pos, state);
    }

    public Component getCustomName() {
        return this.customName;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.customName = input.read("custom_name", ComponentSerialization.CODEC).orElse(null);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.storeNullable("custom_name", ComponentSerialization.CODEC, this.customName);
    }
}
