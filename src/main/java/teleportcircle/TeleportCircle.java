package teleportcircle;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import teleportcircle.common.ChalkTeleportCircleBlock;
import teleportcircle.common.ChalkTeleportCircleBlockEntity;
import teleportcircle.common.CircleLevelData;
import teleportcircle.common.ModParticleTypes;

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
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("chalk_circle"), ChalkTeleportCircleBlockEntity.TYPE);
        Registry.register(BuiltInRegistries.ITEM, id("chalk_circle_supplies"), ChalkTeleportCircleBlock.ITEM);
        Registry.register(BuiltInRegistries.ITEM, id("arcane_ashes"), new Item(new Item.Properties().setId(resource(Registries.ITEM, "arcane_ashes"))));
        Registry.register(BuiltInRegistries.ITEM, id("chalk"), new Item(new Item.Properties().setId(resource(Registries.ITEM, "chalk"))));
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, id("ambience"), ModParticleTypes.AMBIENCE);

        CircleLevelData.TYPE.getClass();

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(output -> {
                    output.accept(ChalkTeleportCircleBlock.ITEM);
                });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
                .register(output -> {
                    output.accept(BuiltInRegistries.ITEM.getValue(id("arcane_ashes")));
                    output.accept(BuiltInRegistries.ITEM.getValue(id("chalk")));
                });
    }
}
