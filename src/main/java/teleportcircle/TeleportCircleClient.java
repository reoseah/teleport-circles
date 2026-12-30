package teleportcircle;

import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.WritableRegistry;
import teleportcircle.client.ChalkTeleportCircleBERenderer;
import teleportcircle.client.TeleportParticle;
import teleportcircle.common.ChalkTeleportCircleBlockEntity;
import teleportcircle.common.ModParticleTypes;

public class TeleportCircleClient {
    public static void initialize() {
        BlockEntityRenderers.register(
                (WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
                ChalkTeleportCircleBlockEntity.TYPE,
                ChalkTeleportCircleBERenderer::new
        );

//        LevelExtractionEvents.END_EXTRACTION.register(TeleportCircleOverlayRendering::extractState);
//        LevelRenderEvents.BEFORE_RENDER_PASS.register(TeleportCircleOverlayRendering::prepare);
//        LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register(TeleportCircleOverlayRendering::draw);
//        LevelRenderEvents.AFTER_RENDER_PASS.register(_ -> TeleportCircleOverlayRendering.STAGED_BUFFER.endFrame());

        ParticleProviderRegistry.getInstance().register(ModParticleTypes.AMBIENCE, TeleportParticle.Provider::new);
    }
}
