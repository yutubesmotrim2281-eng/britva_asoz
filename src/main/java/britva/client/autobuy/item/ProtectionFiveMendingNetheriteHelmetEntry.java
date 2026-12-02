package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class ProtectionFiveMendingNetheriteHelmetEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Шлем защита 5,починка";

   public ProtectionFiveMendingNetheriteHelmetEntry() {
      super(Items.NETHERITE_HELMET, DISPLAY_NAME, null, false, true);
   }
}
