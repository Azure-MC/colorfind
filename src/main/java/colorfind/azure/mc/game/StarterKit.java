package colorfind.azure.mc.game;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class StarterKit {
    private StarterKit() {}

    /** Give starter kit to all player */
    public static void applyToAll(MinecraftServer server) {
        if (server == null) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            apply(player);
        }
    }

    /** Clear inventory & give 3 stone tools dan 8 bread*/
    public static void apply(ServerPlayer player) {
        player.getInventory().clearContent();
        player.getInventory().add(nwew ItemStack(Items.STONE_PICKAXE));
        player.getInventory().add(new ItemStack(Items.STONE_AXE));
        player.getInventory().add(new ItemStack(Items.BREAD, 8));

        // Reset hunger & saturation
        player.getFoodData().setFoodLevel(20);
        player.getFoodData().setSaturation(5.0f);

        player.inventoryMenu.broadcastChanges();
    }
}