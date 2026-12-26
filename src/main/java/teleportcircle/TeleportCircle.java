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

    public static void initialize() {
        Registry.register(BuiltInRegistries.BLOCK, id("teleport_circle"), TeleportCircleBlock.INSTANCE);
        Registry.register(BuiltInRegistries.ITEM, id("teleport_circle_supplies"), TeleportCircleBlock.ITEM);

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(output -> {
                    output.accept(TeleportCircleBlock.ITEM);
                });
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
