package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class BreezeSpawnEggEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Яйцо призыва вихря";

   public BreezeSpawnEggEntry() {
      super(Items.BREEZE_SPAWN_EGG, DISPLAY_NAME, null, true, false);
   }
}
