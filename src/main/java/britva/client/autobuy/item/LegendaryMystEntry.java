package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class LegendaryMystEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Легендарный мист";

   public LegendaryMystEntry() {
      super(Items.SOUL_CAMPFIRE, DISPLAY_NAME, null, false, false);
   }
}
