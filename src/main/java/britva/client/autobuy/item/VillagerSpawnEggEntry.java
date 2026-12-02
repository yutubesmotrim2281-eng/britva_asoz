package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class VillagerSpawnEggEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Яйцо призыва крестьянина";

   public VillagerSpawnEggEntry() {
      super(Items.VILLAGER_SPAWN_EGG, DISPLAY_NAME, null, true, false);
   }
}
