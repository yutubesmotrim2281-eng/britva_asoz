package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class InevitableSkinEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Неизбежный скин";

   public InevitableSkinEntry() {
      super(Items.PAPER, DISPLAY_NAME, null, true, true);
   }
}
