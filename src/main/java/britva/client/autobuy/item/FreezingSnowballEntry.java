package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class FreezingSnowballEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Снежок заморозка";

   public FreezingSnowballEntry() {
      super(Items.SNOWBALL, DISPLAY_NAME, null, true, false);
   }
}
