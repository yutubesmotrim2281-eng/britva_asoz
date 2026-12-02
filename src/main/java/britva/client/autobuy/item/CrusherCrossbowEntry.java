package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class CrusherCrossbowEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Арбалет Крушителя";

   public CrusherCrossbowEntry() {
      super(Items.CROSSBOW, DISPLAY_NAME, null, false, true);
   }
}
