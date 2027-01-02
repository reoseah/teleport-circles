package teleportcircle;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import teleportcircle.client.TeleportCircleRenderingHandler;
import teleportcircle.client.TeleportParticle;
import teleportcircle.common.*;

public class TeleportCircleClient {
    public static void initialize() {
        ParticleProviderRegistry.getInstance().register(ModParticleTypes.AMBIENCE, TeleportParticle.Provider::new);

        var renderingHandler = new TeleportCircleRenderingHandler();
        LevelExtractionEvents.END_EXTRACTION.register(renderingHandler);
        LevelRenderEvents.COLLECT_SUBMITS.register(renderingHandler);

        ClientPlayNetworking.registerGlobalReceiver(ClientboundInitialEntriesPayload.TYPE, (payload, context) -> {
            context.player().level().setAttached(TeleportDataAttachment.TYPE, new TeleportDataAttachment(payload.entries()));
        });
        ClientPlayNetworking.registerGlobalReceiver(ClientboundAddEntryPayload.TYPE, (payload, context) -> {
            context.player().level().getAttachedOrCreate(TeleportDataAttachment.TYPE).add(payload.entry());
        });
        ClientPlayNetworking.registerGlobalReceiver(ClientboundRemoveEntryPayload.TYPE, (payload, context) -> {
            context.player().level().getAttachedOrCreate(TeleportDataAttachment.TYPE).remove(payload.entry());
        });
    }
}
