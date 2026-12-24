package colorfind.azure.mc.game;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

public final class InventoryTracker {
    private InventoryTracker() {}

    /** Polls each player's inventory slots for count increases and forwards newly acquired items to GameManager. */
    public static void tick(MinecraftServer server) {
        if (server == null || !GameManager.isPlaying()) {
            return;
        }

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Inventory inv = player.getInventory();
            int size = inv.getContainerSize();
            int[] currentCounts = new int[size];

            for (int i = 0; i < size; i++) {
                ItemStack stack = inv.getItem(i);
                currentCounts[i] = stack.isEmpty() ? 0 : stack.getCount();
            }

            UUID uuid = player.getUUID();
            int[] prevCounts = GameManager.getLastCounts(uuid);

            if (prevCounts != null && prevCounts.length == size) {
                for (int i = 0; i < size; i++) {
                    if (currentCounts[i] > prevCounts[i]) {
                        ItemStack stack = inv.getItem(i);
                        if (!stack.isEmpty()) {
                            GameManager.onItemAcquired(server, player, stack);
                            if (!GameManager.isPlaying()) {
                                GameManager.setLastCounts(uuid, currentCounts);
                                return;
                            }
                        }
                    }
                }
            }

            GameManager.setLastCounts(uuid, currentCounts);
        }
    }
}