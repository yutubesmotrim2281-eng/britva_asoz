package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class ShulkerBoxEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Шалкер";

   public ShulkerBoxEntry() {
      super(Items.SHULKER_BOX, DISPLAY_NAME, null, false, false);
   }
}
