package teleportcircle.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import net.fabricmc.fabric.api.client.rendering.v1.SubmitRenderPhases;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;
import teleportcircle.TeleportCircle;
import teleportcircle.common.ChalkTeleportCircleBlockEntity;

public class ChalkTeleportCircleBERenderer implements BlockEntityRenderer<ChalkTeleportCircleBlockEntity, ChalkTeleportCircleBERenderer.ChalkTeleportCircleRenderState> {
    public static final EntityRenderPipelineVariant TELEPORT_CIRCLE_GLOW = EntityRenderPipelineVariant.VALUES.add(
            new EntityRenderPipelineVariant(
                    "teleportcircle_glow",
                    new ColorTargetState(BlendFunction.LIGHTNING),
                    new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false),
                    EntityRenderPipelineVariant.Lighting.NONE,
                    true,
                    false,
                    true,
                    false,
                    false,
                    true,
                    false,
                    false,
                    true
            )
    );

    public static RenderType glow(Identifier texture) {
        return RenderType.create(
                "teleportcircle_glow",
                RenderSetup.builder(stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(TELEPORT_CIRCLE_GLOW, stage)))
                        .withTexture("Sampler0", texture)
                        .sortOnUpload()
                        .createRenderSetup()
        );
    }

    public ChalkTeleportCircleBERenderer(BlockEntityRendererProvider.Context context) {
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

        submitNodeCollector.submitCustomGeometry(
                poseStack,
                glow(TeleportCircle.id("textures/entity/teleport_circle_glow.png")),
                (pose, buffer) -> {
                    renderGlowBox(pose.pose(), buffer, -0.9375F, 0, -0.9375F, 1.9375F, 0.5F, 1.9375F, 0, 0.35F, 1F, 1F);
                    renderGlowCylinder(pose.pose(), buffer, 0.5F, 0, 0.5F, 1, 23 / 16F, 0, 0.35F, 1F, 1F);
                }
        );
//        submitNodeCollector.submitCustom(
//                SubmitRenderPhases.ALWAYS_ON_TOP,
//                new CustomFeatureRenderer.Submit(
//                        poseStack.last().copy(),
//                        glow(TeleportCircle.id("textures/entity/teleport_circle_glow.png")),
//                        (pose, buffer) -> {
//                            renderGlowBox(pose.pose(), buffer, -0.9375F, 0, -0.9375F, 1.9375F, 0.5F, 1.9375F, 0, 0.35F, 1F, 1F);
//                            renderGlowCylinder(pose.pose(), buffer, 0.5F, 0, 0.5F, 1, 23 / 16F, 0, 0.35F, 1F, 1F);
//                        }
//                )
//        );
    }

    private static void renderGlowBox(Matrix4fc matrix, VertexConsumer buffer, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, float red, float green, float blue, float alpha) {
        final float u2 = (48 - 2) / 64F;
        // front face
        buffer.addVertex(matrix, minX, minY, maxZ).setNormal(0, 0, 1).setUv(0, 0.75F).setUv1(0, 0).setUv2(0, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, maxX, minY, maxZ).setNormal(0, 0, 1).setUv(u2, 0.75F).setUv1(0, 0).setUv2(0, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, maxX, maxY, maxZ).setNormal(0, 0, 1).setUv(u2, 0.5F).setUv1(0, 0).setUv2(0, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, minX, maxY, maxZ).setNormal(0, 0, 1).setUv(0, 0.5F).setUv1(0, 0).setUv2(0, 0).setColor(red, green, blue, alpha);
        // back face
        buffer.addVertex(matrix, maxX, minY, minZ).setNormal(0, 0, -1).setUv(0, 0.75F).setUv1(0, 0).setUv2(0, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, minX, minY, minZ).setNormal(0, 0, -1).setUv(u2, 0.75F).setUv1(0, 0).setUv2(0, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, minX, maxY, minZ).setNormal(0, 0, -1).setUv(u2, 0.5F).setUv1(0, 0).setUv2(0, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, maxX, maxY, minZ).setNormal(0, 0, -1).setUv(0, 0.5F).setUv1(0, 0).setUv2(0, 0).setColor(red, green, blue, alpha);
        // left face
        buffer.addVertex(matrix, minX, minY, minZ).setNormal(-1, 0, 0).setUv(0, 0.75F).setUv1(0, 0).setUv2(0, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, minX, minY, maxZ).setNormal(-1, 0, 0).setUv(u2, 0.75F).setUv1(0, 0).setUv2(0, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, minX, maxY, maxZ).setNormal(-1, 0, 0).setUv(u2, 0.5F).setUv1(0, 0).setUv2(0, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, minX, maxY, minZ).setNormal(-1, 0, 0).setUv(0, 0.5F).setUv1(0, 0).setUv2(0, 0).setColor(red, green, blue, alpha);
        // right face
        buffer.addVertex(matrix, maxX, minY, maxZ).setNormal(1, 0, 0).setUv(0, 0.75F).setUv1(0, 0).setUv2(0, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, maxX, minY, minZ).setNormal(1, 0, 0).setUv(u2, 0.75F).setUv1(0, 0).setUv2(0, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, maxX, maxY, minZ).setNormal(1, 0, 0).setUv(u2, 0.5F).setUv1(0, 0).setUv2(0, 0).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, maxX, maxY, maxZ).setNormal(1, 0, 0).setUv(0, 0.5F).setUv1(0, 0).setUv2(0, 0).setColor(red, green, blue, alpha);
    }

    private static void renderGlowCylinder(
            Matrix4fc matrix,
            VertexConsumer buffer,
            float centerX,
            float bottomY,
            float centerZ,
            float height,
            float apothem,
            float red,
            float green,
            float blue,
            float alpha
    ) {
        final int SIDES = 16;

        float radius = (float) (apothem / Math.cos(Math.PI / SIDES));

        float topY = bottomY + height;

        for (int i = 0; i < SIDES; i++) {
//            if (i % 4 == 3) {
//                continue;
//            }

            float angle = 2.0F * Mth.PI * i / SIDES + Mth.PI / SIDES;
            float nextAngle = 2.0F * Mth.PI * (i + 1) / SIDES + Mth.PI / SIDES;

            float x1 = centerX + radius * Mth.cos(angle);
            float z1 = centerZ + radius * Mth.sin(angle);
            float x2 = centerX + radius * Mth.cos(nextAngle);
            float z2 = centerZ + radius * Mth.sin(nextAngle);

            float normalAngle = 2.0F * Mth.PI * (i + 0.5F) / SIDES + Mth.PI / SIDES;
            float nx = Mth.cos(normalAngle);
            float nz = Mth.sin(normalAngle);

            final float u1 = i * 8F / 64;
            final float u2 = (i + 1) * 8F / 64;

            buffer.addVertex(matrix, x1, bottomY, z1)
                    .setNormal(nx, 0, nz)
                    .setUv(u1, 0.5F)
                    .setUv1(0, 0).setUv2(0, 0)
                    .setColor(red, green, blue, alpha);

            buffer.addVertex(matrix, x2, bottomY, z2)
                    .setNormal(nx, 0, nz)
                    .setUv(u2, 0.5F)
                    .setUv1(0, 0).setUv2(0, 0)
                    .setColor(red, green, blue, alpha);

            buffer.addVertex(matrix, x2, topY, z2)
                    .setNormal(nx, 0, nz)
                    .setUv(u2, 0)
                    .setUv1(0, 0).setUv2(0, 0)
                    .setColor(red, green, blue, alpha);

            buffer.addVertex(matrix, x1, topY, z1)
                    .setNormal(nx, 0, nz)
                    .setUv(u1, 0)
                    .setUv1(0, 0).setUv2(0, 0)
                    .setColor(red, green, blue, alpha);
        }
    }
}
