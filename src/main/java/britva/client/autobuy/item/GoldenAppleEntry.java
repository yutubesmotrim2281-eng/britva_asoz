package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class GoldenAppleEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Золотое яблоко";

   public GoldenAppleEntry() {
      super(Items.GOLDEN_APPLE, DISPLAY_NAME, null, true, false);
   }
}
