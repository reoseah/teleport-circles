package teleportcircle.client;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.WritableRegistry;
import teleportcircle.ChalkTeleportCircleBlockEntity;

public class TeleportCircleClient {
    public static void initialize() {
        BlockEntityRenderers.register(
                (WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
                ChalkTeleportCircleBlockEntity.TYPE,
                ChalkTeleportCircleRenderer::new
        );

        LevelExtractionEvents.END_EXTRACTION.register(TeleportCircleOverlayRendering::extractState);
        LevelRenderEvents.BEFORE_RENDER_PASS.register(TeleportCircleOverlayRendering::prepare);
        LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register(TeleportCircleOverlayRendering::draw);
        LevelRenderEvents.AFTER_RENDER_PASS.register(_ -> TeleportCircleOverlayRendering.STAGED_BUFFER.endFrame());
    }

}
