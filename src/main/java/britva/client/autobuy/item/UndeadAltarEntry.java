package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class UndeadAltarEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Алтарь Нежити";

   public UndeadAltarEntry() {
      super(Items.END_PORTAL_FRAME, DISPLAY_NAME, null, false, false);
   }
}
