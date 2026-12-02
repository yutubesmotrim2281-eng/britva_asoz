package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class CursedSoulEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Проклятая душа";

   public CursedSoulEntry() {
      super(Items.SOUL_LANTERN, DISPLAY_NAME, null, true, true);
   }
}
