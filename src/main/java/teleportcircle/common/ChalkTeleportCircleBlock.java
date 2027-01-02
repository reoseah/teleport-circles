package teleportcircle.common;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import teleportcircle.TeleportCircle;

public class ChalkTeleportCircleBlock extends Block {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = Block.column(16, 0, 2);

    public static final Block INSTANCE = new ChalkTeleportCircleBlock(
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .noOcclusion()
                    .noCollision()
                    .sound(BlockSoundSets.SOUL_SAND)
                    .lightLevel(_ -> 5)
                    .strength(3)
                    .pushReaction(PushReaction.POPPED)
                    .setId(ResourceKey.create(Registries.BLOCK, TeleportCircle.id("chalk_circle")))
    );

    public static final BlockItem ITEM = new BlockItem(
            INSTANCE,
            new Item.Properties()
                    .useItemDescriptionPrefix()
                    .stacksTo(16)
                    .setId(ResourceKey.create(Registries.ITEM, TeleportCircle.id("chalk_circle_supplies")))
    );

    public ChalkTeleportCircleBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        for (int i = 0; i < 2; i++) {
            float angle = random.nextFloat() * 2 * Mth.PI;
            float dx = Mth.cos(angle);
            float dz = Mth.sin(angle);
            level.addParticle(
                    ModParticleTypes.AMBIENCE,
                    pos.getX() + 0.5F + dx * 1.4375F,
                    pos.getY() + random.nextFloat() * 0.1F + random.nextFloat() * random.nextFloat(),
                    pos.getZ() + 0.5F + dz * 1.4375F,
                    0,
                    0,
                    0
            );
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);

        if (state.getBlock() != oldState.getBlock() && level instanceof ServerLevel serverLevel) {
            var entry = serverLevel.getAttachedOrCreate(TeleportDataAttachment.TYPE).add(pos);

            var payload = new ClientboundAddEntryPayload(entry);
            for (var player : serverLevel.players()) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }

    @Override
    public void destroy(LevelAccessor level, BlockPos pos, BlockState state) {
        super.destroy(level, pos, state);

        if (level instanceof ServerLevel serverLevel) {
            var entry = serverLevel.getAttachedOrCreate(TeleportDataAttachment.TYPE).remove(pos);
            if (entry == null) {
                return;
            }

            var payload = new ClientboundRemoveEntryPayload(entry);
            for (var player : serverLevel.players()) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack destroyedWith) {
        super.playerDestroy(level, player, pos, state, blockEntity, destroyedWith);

        if (level instanceof ServerLevel serverLevel) {
            var entry = serverLevel.getAttachedOrCreate(TeleportDataAttachment.TYPE).remove(pos);

            if (entry == null) {
                return;
            }

            var payload = new ClientboundRemoveEntryPayload(entry);
            for (var levelPlayer : serverLevel.players()) {
                ServerPlayNetworking.send(levelPlayer, payload);
            }
        }
    }
}
