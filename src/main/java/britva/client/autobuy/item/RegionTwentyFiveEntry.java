package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class RegionTwentyFiveEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Регион 25x25";

   public RegionTwentyFiveEntry() {
      super(Items.CHAIN_COMMAND_BLOCK, DISPLAY_NAME, null, false, false);
   }
}
