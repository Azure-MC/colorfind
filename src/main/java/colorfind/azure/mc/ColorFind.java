package colorfind.azure.mc;

import colorfind.azure.mc.command.ColorFindCommand;
import net.fabricmc.api.ModInitializer;

public class ColorFind implements ModInitializer {
	public static final String MOD_ID = "colorfind";

	@Override
	public void onInitialize() {
		ColorFindCommand.register();
	}
}
