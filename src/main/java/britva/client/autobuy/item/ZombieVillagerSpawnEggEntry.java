package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class ZombieVillagerSpawnEggEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Яйцо призыва зомби-крестьянина";

   public ZombieVillagerSpawnEggEntry() {
      super(Items.ZOMBIE_VILLAGER_SPAWN_EGG, DISPLAY_NAME, null, true, false);
   }
}
