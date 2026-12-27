package colorfind.azure.mc.game;

import colorfind.azure.mc.config.ColorFindConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class StarterKit {
    private static final int TARGET_BREAD_COUNT = 8;

    private StarterKit() {}
    
    public static void applyToAll(MinecraftServer server) {
        if (!ColorFindConfig.starterKit) {
            return;
        }

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Inventory inv = player.getInventory();

            if (ColorFindConfig.clearInventory) {
                inv.clearContent();
                inv.add(new ItemStack(Items.STONE_PICKAXE));
                inv.add(new ItemStack(Items.STONE_AXE));
                inv.add(new ItemStack(Items.BREAD, TARGET_BREAD_COUNT));
                continue;
            }

            giveIfMissing(inv, Items.STONE_PICKAXE);
            giveIfMissing(inv, Items.STONE_AXE);
            topUpBread(inv, TARGET_BREAD_COUNT);
        }
    }

    private static void giveIfMissing(Inventory inv, Item item) {
        if (!inv.contains(stack -> stack.is(item))) {
            inv.add(new ItemStack(item));
        }
    }

    private static void topUpBread(Inventory inv, int targetCount) {
        int currentBread = countItem(inv, Items.BREAD);
        if (currentBread < targetCount) {
            inv.add(new ItemStack(Items.BREAD, targetCount - currentBread));
        }
    }

    private static int countItem(Inventory inv, Item item) {
        int total = 0;
        int size = inv.getContainerSize();
        for (int i = 0; i < size; i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }
}