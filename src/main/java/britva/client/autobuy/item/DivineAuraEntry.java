package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class DivineAuraEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Божья аура";

   public DivineAuraEntry() {
      super(Items.PHANTOM_MEMBRANE, DISPLAY_NAME, null, true, false);
   }
}
