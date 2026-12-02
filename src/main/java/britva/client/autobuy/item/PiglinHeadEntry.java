package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class PiglinHeadEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Голова пиглина";

   public PiglinHeadEntry() {
      super(Items.PIGLIN_HEAD, DISPLAY_NAME, null, true, false);
   }
}
