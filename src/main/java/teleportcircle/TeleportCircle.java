package teleportcircle;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import teleportcircle.common.*;

public class TeleportCircle {
    public static final String MOD_ID = "teleportcircle";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static <T> ResourceKey<T> resource(ResourceKey<Registry<T>> registry, String path) {
        return ResourceKey.create(registry, id(path));
    }

    public static void initialize() {
        Registry.register(BuiltInRegistries.BLOCK, id("chalk_circle"), ChalkTeleportCircleBlock.INSTANCE);
        Registry.register(BuiltInRegistries.ITEM, id("chalk_circle_supplies"), ChalkTeleportCircleBlock.ITEM);
        Registry.register(BuiltInRegistries.ITEM, id("arcane_ashes"), new Item(new Item.Properties().setId(resource(Registries.ITEM, "arcane_ashes"))));
        Registry.register(BuiltInRegistries.ITEM, id("chalk"), new Item(new Item.Properties().setId(resource(Registries.ITEM, "chalk"))));
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, id("ambience"), ModParticleTypes.AMBIENCE);

        PayloadTypeRegistry.clientboundPlay().register(ClientboundInitialEntriesPayload.TYPE, ClientboundInitialEntriesPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ClientboundAddEntryPayload.TYPE, ClientboundAddEntryPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ClientboundRemoveEntryPayload.TYPE, ClientboundRemoveEntryPayload.STREAM_CODEC);

        TeleportDataAttachment.TYPE.getClass();

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(output -> {
                    output.accept(ChalkTeleportCircleBlock.ITEM);
                });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
                .register(output -> {
                    output.accept(BuiltInRegistries.ITEM.getValue(id("arcane_ashes")));
                    output.accept(BuiltInRegistries.ITEM.getValue(id("chalk")));
                });

        ServerPlayConnectionEvents.JOIN.register((listener, sender, _) -> {
            var entries = listener.player.level().getAttachedOrCreate(TeleportDataAttachment.TYPE).entries();
            sender.sendPacket(new ClientboundInitialEntriesPayload(entries));
        });
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) -> {
            var entries = destination.getAttachedOrCreate(TeleportDataAttachment.TYPE).entries();
            ServerPlayNetworking.send(player, new ClientboundInitialEntriesPayload(entries));
        });
    }
}
