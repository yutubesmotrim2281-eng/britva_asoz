package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class EndermanSpawnEggEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Яйцо призыва эндермена";

   public EndermanSpawnEggEntry() {
      super(Items.ENDERMAN_SPAWN_EGG, DISPLAY_NAME, null, true, false);
   }
}
