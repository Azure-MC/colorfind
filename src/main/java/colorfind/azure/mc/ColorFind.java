package colorfind.azure.mc;

import colorfind.azure.mc.command.ColorFindCommand;
import colorfind.azure.mc.game.GameManager;
import colorfind.azure.mc.game.InventoryTracker;
import colorfind.azure.mc.game.color.ColorCatalog;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public class ColorFind implements ModInitializer {
	public static final String MOD_ID = "colorfind";

	@Override
	public void onInitialize() {
		ColorCatalog.reload();
		ColorFindCommand.register();
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			GameManager.onServerTick(server);
			InventoryTracker.tick(server);
		});
	}
}
