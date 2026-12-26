package colorfind.azure.mc;

import colorfind.azure.mc.command.ColorFindCommand;
import colorfind.azure.mc.game.GameManager;
import colorfind.azure.mc.game.InventoryTracker;
import colorfind.azure.mc.game.color.ColorCatalog;
import colorfind.azure.mc.game.ui.TotalWinsSidebar;
import colorfind.azure.mc.game.ui.TotalWinsStore;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public class ColorFind implements ModInitializer {
	public static final String MOD_ID = "colorfind";

	@Override
	public void onInitialize() {
		ColorCatalog.reload();
		ColorFindCommand.register();

		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			TotalWinsStore.load();
			TotalWinsSidebar.refresh(server);
		});

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			TotalWinsStore.recordPlayerName(handler.player.getUUID(), handler.player.getName().getString());
			TotalWinsSidebar.refresh(server);
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			GameManager.onServerTick(server);
			InventoryTracker.tick(server);
		});
	}
}
