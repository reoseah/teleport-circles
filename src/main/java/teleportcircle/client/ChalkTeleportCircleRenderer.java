package teleportcircle.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import teleportcircle.ChalkTeleportCircleBlockEntity;

public class ChalkTeleportCircleRenderer implements BlockEntityRenderer<ChalkTeleportCircleBlockEntity, ChalkTeleportCircleRenderer.ChalkTeleportCircleRenderState> {
    public ChalkTeleportCircleRenderer(BlockEntityRendererProvider.Context context) {

    }

    @Override
    public ChalkTeleportCircleRenderState createRenderState() {
        return new ChalkTeleportCircleRenderState();
    }

    public static class ChalkTeleportCircleRenderState extends BlockEntityRenderState {
        public @Nullable Component name;
    }

    @Override
    public void extractRenderState(ChalkTeleportCircleBlockEntity blockEntity, ChalkTeleportCircleRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(blockEntity, state, breakProgress);
        state.name = blockEntity.getCustomName();
    }

    @Override
    public void submit(ChalkTeleportCircleRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        if (state.name != null) {
            submitNodeCollector.submitNameTag(poseStack, Vec3.ZERO, 0, state.name, true, state.lightCoords, camera);
        }
        poseStack.popPose();
    }
}
