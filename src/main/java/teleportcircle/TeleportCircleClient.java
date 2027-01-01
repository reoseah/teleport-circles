package teleportcircle;

import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.WritableRegistry;
import teleportcircle.client.ChalkTeleportCircleBERenderer;
import teleportcircle.client.TeleportCircleRenderingHandler;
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
        ParticleProviderRegistry.getInstance().register(ModParticleTypes.AMBIENCE, TeleportParticle.Provider::new);

        var renderingHandler = new TeleportCircleRenderingHandler();
        LevelExtractionEvents.END_EXTRACTION.register(renderingHandler);
        LevelRenderEvents.COLLECT_SUBMITS.register(renderingHandler);
    }
}
