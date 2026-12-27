package teleportcircle;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TeleportCircle {
    public static final String MOD_ID = "teleportcircle";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void initialize() {
        Registry.register(BuiltInRegistries.BLOCK, id("chalk_teleport_circle"), ChalkTeleportCircleBlock.INSTANCE);
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("chalk_teleport_circle"), ChalkTeleportCircleBlockEntity.TYPE);
        Registry.register(BuiltInRegistries.ITEM, id("chalk_teleport_circle_supplies"), ChalkTeleportCircleBlock.ITEM);

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(output -> {
                    output.accept(ChalkTeleportCircleBlock.ITEM);
                });
    }
}
