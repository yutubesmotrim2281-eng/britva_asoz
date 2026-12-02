package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class BundleEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Мешок";

   public BundleEntry() {
      super(Items.BUNDLE, DISPLAY_NAME, null, false, false);
   }
}
