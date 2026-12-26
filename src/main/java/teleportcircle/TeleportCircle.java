package teleportcircle;

import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TeleportCircle {
	public static final String MOD_ID = "teleportcircle";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static void initialize() {

	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
