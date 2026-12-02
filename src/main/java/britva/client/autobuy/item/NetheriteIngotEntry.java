package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class NetheriteIngotEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Незеритовый слиток";

   public NetheriteIngotEntry() {
      super(Items.NETHERITE_INGOT, DISPLAY_NAME, null, true, false);
   }
}
