package teleportcircle.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import net.fabricmc.fabric.api.client.rendering.v1.SubmitRenderPhases;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4fc;
import teleportcircle.TeleportCircle;
import teleportcircle.common.TeleportDataAttachment;

import java.util.ArrayList;
import java.util.List;

public class TeleportCircleRenderingHandler implements LevelExtractionEvents.EndExtraction, LevelRenderEvents.CollectSubmits {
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
    public static final Identifier GLOW_TEXTURE = TeleportCircle.id("textures/entity/teleport_circle_glow.png");

    public static RenderType glow(Identifier texture) {
        return RenderType.create(
                "teleportcircle_glow",
                RenderSetup.builder(stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(TELEPORT_CIRCLE_GLOW, stage)))
                        .withTexture("Sampler0", texture)
                        .sortOnUpload()
                        .createRenderSetup()
        );
    }

    private boolean canTeleport;
    private List<BlockPos> positions = new ArrayList<>();

    @Override
    public void endExtraction(LevelExtractionContext context) {
        var level = context.level();
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;

        this.canTeleport = false;
        this.positions.clear();

        for (var entry : level.getAttachedOrCreate(TeleportDataAttachment.TYPE).entriesByUuid.values()) {
            var pos = Vec3.atCenterOf(entry.pos());
            if (player.position().distanceToSqr(pos) < 256 * 256) {
                this.positions.add(entry.pos().immutable());
                if (player.position().distanceToSqr(pos) < 4) {
                    this.canTeleport = true;
                }
            }
        }
    }

    @Override
    public void collectSubmits(LevelSubmitContext context) {
        var poseStack = context.poseStack();
        var submitNodeCollector = context.submitNodeCollector();
        var cameraRenderState = context.levelState().cameraRenderState;

        poseStack.pushPose();
        poseStack.translate(cameraRenderState.pos.scale(-1));
        for (var pos : this.positions) {
            poseStack.pushPose();
            poseStack.translate(pos.getX(), pos.getY(), pos.getZ());

            if (this.canTeleport) {
                submitNodeCollector.submitCustom(
                        SubmitRenderPhases.ALWAYS_ON_TOP,
                        new CustomFeatureRenderer.Submit(
                                poseStack.last().copy(),
                                glow(GLOW_TEXTURE),
                                (pose, buffer) -> {
                                    renderGlowBox(pose.pose(), buffer, -0.9375F, 0, -0.9375F, 1.9375F, 0.5F, 1.9375F, 0, 0.35F, 1F, 1F);
                                    renderGlowCylinder(pose.pose(), buffer, 0.5F, 0, 0.5F, 1, 23 / 16F, 0, 0.35F, 1F, 1F);
                                }
                        )
                );
            } else {
                submitNodeCollector.submitCustomGeometry(
                        poseStack,
                        glow(GLOW_TEXTURE),
                        (pose, buffer) -> {
                            renderGlowBox(pose.pose(), buffer, -0.9375F, 0, -0.9375F, 1.9375F, 0.5F, 1.9375F, 0, 0.35F, 1F, 1F);
                            renderGlowCylinder(pose.pose(), buffer, 0.5F, 0, 0.5F, 1, 23 / 16F, 0, 0.35F, 1F, 1F);
                        }
                );
            }

            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private static void renderFilledBox(Matrix4fc matrix, VertexConsumer buffer, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, float red, float green, float blue, float alpha) {
        // Front Face
        buffer.addVertex(matrix, minX, minY, maxZ).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, maxX, minY, maxZ).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, maxX, maxY, maxZ).setColor(red, green, blue, 0);
        buffer.addVertex(matrix, minX, maxY, maxZ).setColor(red, green, blue, 0);

        // Back face
        buffer.addVertex(matrix, maxX, minY, minZ).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, minX, minY, minZ).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, minX, maxY, minZ).setColor(red, green, blue, 0);
        buffer.addVertex(matrix, maxX, maxY, minZ).setColor(red, green, blue, 0);

        // Left face
        buffer.addVertex(matrix, minX, minY, minZ).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, minX, minY, maxZ).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, minX, maxY, maxZ).setColor(red, green, blue, 0);
        buffer.addVertex(matrix, minX, maxY, minZ).setColor(red, green, blue, 0);

        // Right face
        buffer.addVertex(matrix, maxX, minY, maxZ).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, maxX, minY, minZ).setColor(red, green, blue, alpha);
        buffer.addVertex(matrix, maxX, maxY, minZ).setColor(red, green, blue, 0);
        buffer.addVertex(matrix, maxX, maxY, maxZ).setColor(red, green, blue, 0);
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
