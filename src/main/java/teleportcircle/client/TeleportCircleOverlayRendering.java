package teleportcircle.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelTerrainRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelTranslucentRenderContext;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import teleportcircle.TeleportCircle;

import java.util.List;
import java.util.Optional;

// https://docs.fabricmc.net/develop/rendering/world
public class TeleportCircleOverlayRendering {
    private static final RenderPipeline FILLED_THROUGH_WALLS = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(TeleportCircle.id("pipeline/debug_filled_box_through_walls"))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withFragmentShader("core/position_color")
            .withCull(false)
            .withVertexShader("core/position_color")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE, BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA)))
            .withDepthStencilState(Optional.empty())
            .build();

    public static final StagedVertexBuffer STAGED_BUFFER = new StagedVertexBuffer(() -> "Teleport Circle Overlay", RenderType.SMALL_BUFFER_SIZE);

    private static TeleportCircleOverlayRenderState overlayState;
    private static StagedVertexBuffer.Draw draw;

    public record TeleportCircleOverlayRenderState(List<BlockPos> positions) {
    }

    public static void extractState(LevelExtractionContext context) {
        // FIXME implement, compute positions in range
        overlayState = new TeleportCircleOverlayRenderState(List.of(new BlockPos(0, 100, 0)));
    }

    public static void prepare(LevelTerrainRenderContext context) {
        var renderPipeline = FILLED_THROUGH_WALLS;
        var vertexFormat = renderPipeline.getVertexFormatBinding(0);

        var topology = renderPipeline.getPrimitiveTopology();
        var draw = STAGED_BUFFER.appendDraw(
                vertexFormat,
                topology,
                topology == PrimitiveTopology.QUADS ? RenderSystem.getProjectionType().vertexSorting() : null
        );

        renderOverlay(context, draw);
        STAGED_BUFFER.upload();
        TeleportCircleOverlayRendering.draw = draw;
    }

    private static void renderOverlay(LevelTerrainRenderContext context, StagedVertexBuffer.Draw draw) {
        var matrix = new Matrix4f();
        var camera = context.levelState().cameraRenderState.pos;

        matrix.translate((float) -camera.x, (float) -camera.y, (float) -camera.z);

        var builder = STAGED_BUFFER.getVertexBuilder(draw);

        for (var pos : overlayState.positions) {
            renderFilledBox(matrix, builder, pos.getX() - 0.875F, pos.getY(), pos.getZ() - 0.875F, pos.getX() + 1.875F, pos.getY() + 0.75F, pos.getZ() + 1.875F, 0F, 0.34F, 1F, 0.5F);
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

    public static void draw(LevelTranslucentRenderContext context) {
        if (context.oitStage() != null) {
            return;
        }

        if (draw == null) {
            return;
        }

        var info = STAGED_BUFFER.getExecuteInfo(draw);

        if (info == null) {
            return;
        }

        var renderPass = context.renderPass();
        renderPass.pushDebugGroup(() -> "Fabric Docs Example Pipeline Rendering");

        var dynamicTransforms = RenderSystem.getDynamicUniforms()
                .writeTransform(RenderSystem.getModelViewMatrixCopy(), new Vector4f(1f, 1f, 1f, 1f), new Vector3f(), new Matrix4f());

        renderPass.setPipeline(RenderSystem.getCompiledPipeline(FILLED_THROUGH_WALLS, renderPass.activeSubpass()));

        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", dynamicTransforms);

        renderPass.setVertexBuffer(0, info.vertexBuffer().slice());
        renderPass.setIndexBuffer(info.indexBuffer(), info.indexType());

        renderPass.drawIndexed(info.indexCount(), 1, info.firstIndex(), info.baseVertex(), 0);
        renderPass.popDebugGroup();
    }

    public static void close() {
        STAGED_BUFFER.close();
    }
}
