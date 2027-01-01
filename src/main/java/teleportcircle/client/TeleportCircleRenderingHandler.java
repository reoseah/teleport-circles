package teleportcircle.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4fc;
import teleportcircle.common.ChalkTeleportCircleBlockEntity;

import java.util.ArrayList;
import java.util.List;

public class TeleportCircleRenderingHandler implements LevelExtractionEvents.EndExtraction, LevelRenderEvents.CollectSubmits {
    private boolean isStandingOverCircle;
    private List<BlockPos> positions;

    @Override
    public void endExtraction(LevelExtractionContext context) {
        var level = context.level();
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;

        this.isStandingOverCircle = false;
        for (var pos : BlockPos.withinClippedManhattan(player.getOnPos(), 2, 2, 2)) {
            if (level.getBlockEntity(pos) instanceof ChalkTeleportCircleBlockEntity) {
                this.isStandingOverCircle = true;
                break;
            }
        }

        var positions = new ArrayList<BlockPos>();
        for (var pos : BlockPos.withinClippedManhattan(player.getOnPos(), 64, 64, 64)) {
            if (level.getBlockEntity(pos) instanceof ChalkTeleportCircleBlockEntity) {
                positions.add(pos.immutable());
            }
        }
        this.positions = positions;
    }

    @Override
    public void collectSubmits(LevelSubmitContext context) {
        var poseStack = context.poseStack();
        var submitNodeCollector = context.submitNodeCollector();
        var cameraRenderState = context.levelState().cameraRenderState;

        if (this.isStandingOverCircle) {
            poseStack.pushPose();
            poseStack.translate(cameraRenderState.pos.scale(-1));
            for (var pos : this.positions) {
                poseStack.pushPose();
                poseStack.translate(pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F);

                submitNodeCollector.submitNameTag(poseStack, Vec3.ZERO, 0, Component.literal("Hello World"), false, 0xFF, cameraRenderState);

                poseStack.popPose();
            }
            poseStack.popPose();
        }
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
}
