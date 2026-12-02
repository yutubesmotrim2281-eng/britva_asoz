package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class WhiteTntEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Таер вайт";

   public WhiteTntEntry() {
      super(Items.TNT, DISPLAY_NAME, null, true, false);
   }
}
